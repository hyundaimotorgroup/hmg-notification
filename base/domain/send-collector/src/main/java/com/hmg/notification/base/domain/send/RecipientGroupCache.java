package com.hmg.notification.base.domain.send;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.type.CollectionType;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.RecipientGroupException;
import com.hmg.notification.base.common.error.SendMetadataException;
import com.hmg.notification.base.domain.send.excel.ExcelReceiver;
import com.hmg.notification.base.domain.send.excel.ExcelReceiverBatch;
import com.hmg.notification.base.domain.send.excel.ExcelReceiverType;
import com.hmg.notification.base.domain.send.excel.ReceiverPage;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Scheduler;
import reactor.core.scheduler.Schedulers;

@Slf4j
@Service
public class RecipientGroupCache {

  private final ReactiveRedisTemplate<String, String> redisTemplate;
  private final ObjectMapper objectMapper;
  private final CollectionType LIST_STRING_COLLECTION_TYPE;
  private static final Scheduler SCHEDULER =
      Schedulers.newBoundedElastic(10, 100, "boundedElastic-RecipientGroupCache");

  public RecipientGroupCache(ReactiveRedisTemplate<String, String> redisTemplate, ObjectMapper objectMapper) {
    this.redisTemplate = redisTemplate;
    this.objectMapper = objectMapper;
    this.LIST_STRING_COLLECTION_TYPE = objectMapper.getTypeFactory().constructCollectionType(List.class, String.class);
  }

  private static final int CHUNK_SIZE = 1000;
  private static final Duration TTL = Duration.ofHours(1);

  public Mono<Long> putRecipients(ExcelReceiverBatch receiverBatch, UUID groupId) {
    AtomicLong lastChunkIndex = new AtomicLong(0);
    return receiverBatch.receiverFlux()
        .buffer(CHUNK_SIZE)
        .index()
        .flatMap(tuple -> {
          long chunkIndex = tuple.getT1();
          var chunk = tuple.getT2();
          lastChunkIndex.accumulateAndGet(chunkIndex, Math::max);
          return Mono.fromCallable(() -> objectMapper.writeValueAsString(chunk))
              .publishOn(SCHEDULER)
              .flatMap(json -> {
                var key = receiverBatch.getChunkKey(groupId, chunkIndex);
                return redisTemplate.opsForValue().set(key, json, TTL)
                    .thenReturn(chunk.size());
              })
              .onErrorMap(e -> RecipientGroupException.of(
                  "Cannot set recipient chunk in cache." +
                      " groupId=" + groupId.toString() + " chunkIndex=" + chunkIndex + " chunk size=" + chunk.size(),
                  ErrorType.REDIS_ACCESS_ERROR, e));
        })
        .reduce(0L, Long::sum)
        .flatMap(totalCount -> {
          if (totalCount == 0) {
            return Mono.error(RecipientGroupException.of("Recipient group cannot be empty", ErrorType.BULK_RECIPIENT_EXCEL_NO_RECEIVERS_FOUND));
          }
          return Mono.fromCallable(() -> objectMapper.writeValueAsString(receiverBatch.parameterKeys().get()))
              .flatMap(json -> {
                var key = receiverBatch.getParameterKeysKey(groupId);
                return redisTemplate.opsForValue().set(key, json, TTL);
              })
              .flatMap(unused -> redisTemplate.opsForValue().set(receiverBatch.getLastChunkIndexKey(groupId), lastChunkIndex.toString(), TTL))
              .thenReturn(totalCount);
        });
  }

  public Mono<Long> putTotalCount(ExcelReceiverBatch receiverBatch, UUID groupId, long totalCount) {
    return redisTemplate.opsForValue()
        .set(receiverBatch.getCountKey(groupId), String.valueOf(totalCount), TTL)
        .thenReturn(totalCount);
  }

  public Mono<Long> getTotalCount(UUID groupId, String receiverTypeKey) {
    return redisTemplate.opsForValue()
        .get(ExcelReceiverBatch.getCountKey(groupId, receiverTypeKey))
        .switchIfEmpty(Mono.defer(
            () -> Mono.error(SendMetadataException.of("Not existing recipient group. receiverTypeKey=" + receiverTypeKey + " groupId=" + groupId,
                ErrorType.BULK_RECIPIENT_GROUP_NOT_FOUND_ERROR))))
        .map(Long::valueOf);
  }

  public Mono<Boolean> persistRecipientGroup(UUID groupId, String receiverTypeKey) {
    return Flux.merge(
            persistChunks(groupId, receiverTypeKey),
            persistTotalCount(groupId, receiverTypeKey),
            persistLastChunkIndex(groupId, receiverTypeKey))
        .then(Mono.just(true));
  }

  private Mono<Boolean> persistChunks(UUID groupId, String receiverTypeKey) {
    return getCandidateChunkKeys(groupId, receiverTypeKey)
        .switchIfEmpty(Mono.error(
            RecipientGroupException.of("Recipient group not found. groupId=" + groupId + " receiverTypeKey=" + receiverTypeKey,
                ErrorType.BULK_RECIPIENT_GROUP_NOT_FOUND_ERROR)
        ))
        .flatMap(chunkKey -> redisTemplate.persist(chunkKey)
            .flatMap(result -> {
              if (!Boolean.TRUE.equals(result)) {
                log.debug("Persist recipient group chunk failed. chunkKey={}", chunkKey);
                return Mono.error(
                    RecipientGroupException.of("Persist recipient group chunk failed. chunkKey=" + chunkKey,
                        ErrorType.BULK_RECIPIENT_GROUP_EXPIRED));
              } else {
                return Mono.just(true);
              }
            }))
        .all(Boolean.TRUE::equals);
  }

  private Flux<String> getCandidateChunkKeys(UUID groupId, String receiverTypeKey) {
    var lastChunkIndexKey = ExcelReceiverBatch.getLastChunkIndexKey(groupId, receiverTypeKey);
    return redisTemplate.opsForValue()
        .get(lastChunkIndexKey)
        .map(Long::valueOf)
        .flatMapMany(lastChunkIndex -> Flux.range(0, (int) (lastChunkIndex + 1)))
        .map(chunkIndex -> ExcelReceiverBatch.getChunkKey(groupId, receiverTypeKey, chunkIndex));
  }

  private String getCandidateChunkKey(UUID groupId, String receiverTypeKey, int page, int size) {
    int chunkIndex = (page * size) / CHUNK_SIZE;
    return ExcelReceiverBatch.getChunkKey(groupId, receiverTypeKey, chunkIndex);
  }

  private String getCandidateChunkKey(UUID groupId, String receiverTypeKey, int offset) {
    int chunkIndex = offset / CHUNK_SIZE;
    return ExcelReceiverBatch.getChunkKey(groupId, receiverTypeKey, chunkIndex);
  }

  private Mono<Boolean> persistTotalCount(UUID groupId, String receiverTypeKey) {
    var totalCountKey = ExcelReceiverBatch.getCountKey(groupId, receiverTypeKey);
    return redisTemplate.persist(totalCountKey)
        .flatMap(result -> {
          if (!Boolean.TRUE.equals(result)) {
            log.debug("Persist recipient group total count failed. groupId={}", groupId);
            return Mono.error(
                RecipientGroupException.of("Persist recipient group total count failed. groupId=" + groupId,
                    ErrorType.BULK_RECIPIENT_GROUP_EXPIRED));
          } else {
            return Mono.just(true);
          }
        });
  }

  private Mono<Boolean> persistLastChunkIndex(UUID groupId, String receiverTypeKey) {
    var lastChunkIndexKey = ExcelReceiverBatch.getLastChunkIndexKey(groupId, receiverTypeKey);
    return redisTemplate.persist(lastChunkIndexKey)
        .flatMap(result -> {
          if (!Boolean.TRUE.equals(result)) {
            log.debug("Persist recipient group last chunk index failed. groupId={}", groupId);
            return Mono.error(
                RecipientGroupException.of("Persist recipient group last chunk index failed. groupId=" + groupId,
                    ErrorType.BULK_RECIPIENT_GROUP_EXPIRED));
          } else {
            return Mono.just(true);
          }
        });
  }

  public Mono<Boolean> cleanUp(UUID groupId, String receiverTypeKey) {
    var deleteTargetKeys = Flux.merge(getCandidateChunkKeys(groupId, receiverTypeKey),
        Mono.just(ExcelReceiverBatch.getCountKey(groupId, receiverTypeKey)),
        Mono.just(ExcelReceiverBatch.getLastChunkIndexKey(groupId, receiverTypeKey)),
        Mono.just(ExcelReceiverBatch.getParameterKeysKey(groupId, receiverTypeKey)));
    return redisTemplate.unlink(deleteTargetKeys)
        .doOnError(throwable -> log.warn("Failed to clean up recipient group. groupId={}, receiverTypeKey={}", groupId, receiverTypeKey, throwable))
        .thenReturn(true);
  }

  public Mono<Boolean> lockGroup(UUID groupId, String receiverTypeKey, UUID productId, UUID applicationId, UUID recordEntryId) {
    var lockKey = ExcelReceiverBatch.getLockKey(groupId, receiverTypeKey);
    return Mono.fromCallable(() -> objectMapper.writeValueAsString(new ExcelReceiverBatch.Lock(productId, applicationId, recordEntryId)))
        .flatMap(lockValue -> redisTemplate.opsForValue()
            .setIfAbsent(lockKey, lockValue, TTL)
            .flatMap(result -> {
              if (!Boolean.TRUE.equals(result)) {
                log.debug("Recipient group has already occupied. lockKey={}", lockKey);
                return Mono.error(
                    RecipientGroupException.of("Recipient group has already occupied. lockKey=" + lockKey,
                        ErrorType.BULK_RECIPIENT_GROUP_ALREADY_LOCKED));
              } else {
                return Mono.just(true);
              }
            }));
  }

  public Mono<Boolean> unlockGroup(UUID groupId, String receiverTypeKey) {
    var lockKey = ExcelReceiverBatch.getLockKey(groupId, receiverTypeKey);
    return redisTemplate.unlink(lockKey)
        .doOnError(throwable -> log.warn("Failed to unlock recipient group. lockKey={}", lockKey, throwable))
        .thenReturn(true);
  }

  public Mono<Boolean> isLockAccessible(UUID groupId, String receiverTypeKey, UUID productId, UUID applicationId, UUID recordEntryId) {
    var lockKey = ExcelReceiverBatch.getLockKey(groupId, receiverTypeKey);
    return redisTemplate.opsForValue()
        .get(lockKey)
        .flatMap(lockValue -> Mono.fromCallable(() -> objectMapper.readValue(lockValue, ExcelReceiverBatch.Lock.class)))
        .map(lock -> {
          var tryingLock = new ExcelReceiverBatch.Lock(productId, applicationId, recordEntryId);
          return tryingLock.equals(lock);
        });
  }

  public Flux<ExcelReceiver> getRecipients(UUID groupId, String receiverTypeKey) {
    var receiverType = ExcelReceiverType.getReceiverType(receiverTypeKey);
    CollectionType collectionType = objectMapper.getTypeFactory().constructCollectionType(List.class, receiverType.getTargetClass());
    return getCandidateChunkKeys(groupId, receiverTypeKey)
        .flatMapSequential(chunkKey -> redisTemplate.opsForValue().get(chunkKey))
        .flatMap(chunk -> Mono.fromCallable(() -> objectMapper.<List<ExcelReceiver>>readValue(chunk, collectionType))
            .flatMapMany(Flux::fromIterable)
        );
  }

  public Mono<ReceiverPage> getRecipientsByPage(UUID groupId, String receiverTypeKey, int page, int size) {
    var receiverType = ExcelReceiverType.getReceiverType(receiverTypeKey);
    String chunkKey = getCandidateChunkKey(groupId, receiverTypeKey, page, size);
    int skipCount = (page * size) % CHUNK_SIZE;
    CollectionType collectionType = objectMapper.getTypeFactory().constructCollectionType(List.class, receiverType.getTargetClass());
    var receiverFlux = redisTemplate.opsForValue().get(chunkKey)
        .flatMapMany(chunk -> Mono.fromCallable(() -> objectMapper.<List<ExcelReceiver>>readValue(chunk, collectionType))
            .flatMapMany(Flux::fromIterable))
        .skip(skipCount)
        .take(size);
    return getTotalCount(groupId, receiverTypeKey)
        .map(totalCount -> new ReceiverPage(receiverFlux, page, size, totalCount));
  }

  public Mono<ReceiverPage> getRecipientsByOffset(UUID groupId, String receiverTypeKey, int size, int offset) {
    var receiverType = ExcelReceiverType.getReceiverType(receiverTypeKey);
    String chunkKey = getCandidateChunkKey(groupId, receiverTypeKey, offset);
    int page = offset / size;
    int skipCount = (page * size) % CHUNK_SIZE;
    CollectionType collectionType = objectMapper.getTypeFactory().constructCollectionType(List.class, receiverType.getTargetClass());
    var receiverFlux = redisTemplate.opsForValue().get(chunkKey)
        .flatMapMany(chunk -> Mono.fromCallable(() -> objectMapper.<List<ExcelReceiver>>readValue(chunk, collectionType))
            .flatMapMany(Flux::fromIterable))
        .skip(skipCount)
        .take(size);
    return getTotalCount(groupId, receiverTypeKey)
        .map(totalCount -> new ReceiverPage(receiverFlux, page, size, totalCount));
  }

  public Mono<List<String>> getParameterKeys(UUID groupId, String receiverTypeKey) {
    CollectionType collectionType = LIST_STRING_COLLECTION_TYPE;
    return redisTemplate.opsForValue()
        .get(ExcelReceiverBatch.getParameterKeysKey(groupId, receiverTypeKey))
        .flatMap(parameterKeys -> Mono.fromCallable(() -> objectMapper.readValue(parameterKeys, collectionType)));
  }
}
