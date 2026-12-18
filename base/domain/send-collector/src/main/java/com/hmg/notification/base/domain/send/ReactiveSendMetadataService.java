package com.hmg.notification.base.domain.send;

import tools.jackson.databind.ObjectMapper;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.SendMetadataException;
import com.hmg.notification.base.common.ticket.metadata.RecordEntryMetadata;
import com.hmg.notification.base.common.ticket.metadata.RecordMetadata;
import java.time.ZonedDateTime;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Scheduler;
import reactor.core.scheduler.Schedulers;

@Slf4j
@Service
public class ReactiveSendMetadataService {

  private final ReactiveRedisTemplate<String, String> redisTemplate;
  private final ObjectMapper objectMapper;
  private static final Scheduler SCHEDULER =
      Schedulers.newBoundedElastic(10, 100, "boundedElastic-SendMetadataService");

  public ReactiveSendMetadataService(ReactiveRedisTemplate<String, String> redisTemplate, ObjectMapper objectMapper) {
    this.redisTemplate = redisTemplate;
    this.objectMapper = objectMapper;
  }

  public Mono<Boolean> copyTemplateCache(RecordEntryMetadata recordEntryMetadata) {
    var templateOriginalKey = recordEntryMetadata.getTemplateOriginalKey();
    var templateSnapshotKey = recordEntryMetadata.getTemplateSnapshotKey();
    log.debug("Copy template cache. from={} to={}", templateOriginalKey, templateSnapshotKey);
    return redisTemplate.copy(templateOriginalKey, templateSnapshotKey, true)
        .filter(Boolean.TRUE::equals)
        .switchIfEmpty(Mono.defer(() -> Mono.error(SendMetadataException.of("Not existing template. recordEntryMetadata=" + recordEntryMetadata,
            ErrorType.TEMPLATE_CACHE_NOT_FOUND_ERROR))))
        .onErrorMap(e -> SendMetadataException.of("Cannot copy template in cache. recordEntryMetadata=" + recordEntryMetadata,
            ErrorType.REDIS_ACCESS_ERROR, e))
        .then(Mono.just(true));
  }

  public Mono<Boolean> putPublishedAt(RecordEntryMetadata recordEntryMetadata) {
    var publishedAtKey = recordEntryMetadata.getPublishedAtKey();
    var now = ZonedDateTime.now().toString();
    log.debug("Put publishedAt. key={} value={}",
        publishedAtKey,
        now);
    return redisTemplate.opsForValue().set(publishedAtKey, now)
        .publishOn(SCHEDULER)
        .onErrorMap(e -> SendMetadataException.of("Cannot set publishedAt key in cache. recordEntryMetadata=" + recordEntryMetadata,
            ErrorType.REDIS_ACCESS_ERROR, e))
        .then(Mono.just(true));
  }

  public Mono<Boolean> putClosedAt(RecordEntryMetadata recordEntryMetadata) {
    var requestClosedAtKey = recordEntryMetadata.getRequestClosedAtKey();
    var submitClosedAtKey = recordEntryMetadata.getSubmitClosedAtKey();
    var requestClosedAt = recordEntryMetadata.requestClosedAt().toString();
    var submitClosedAt = recordEntryMetadata.submitClosedAt().toString();
    log.debug("Put requestClosedAt, submitClosedAt. requestClosedAtKey={} requestClosedAt={} submitClosedAtKey={} submitClosedAt={}",
        requestClosedAtKey, requestClosedAt, submitClosedAtKey, submitClosedAt);
    return redisTemplate.opsForValue().multiSet(Map.of(
            requestClosedAtKey, requestClosedAt,
            submitClosedAtKey, submitClosedAt
        ))
        .publishOn(SCHEDULER)
        .onErrorMap(e -> SendMetadataException.of("Cannot set closedAt key in cache. recordEntryMetadata=" + recordEntryMetadata,
            ErrorType.REDIS_ACCESS_ERROR, e));
  }

  public Mono<Boolean> putScheduledAt(RecordEntryMetadata recordEntryMetadata) {
    if (recordEntryMetadata.scheduledAt() == null) {
      return Mono.empty();
    }

    var scheduledAtKey = recordEntryMetadata.getScheduledAtKey();
    var scheduledAt = recordEntryMetadata.scheduledAt().toString();
    log.debug("Put scheduledAt, scheduledAtKey={} scheduledAt={}", scheduledAtKey, scheduledAt);
    return redisTemplate.opsForValue().multiSet(Map.of(
            scheduledAtKey, scheduledAt
        ))
        .publishOn(SCHEDULER)
        .onErrorMap(e -> SendMetadataException.of("Cannot set scheduledAt key in cache. recordEntryMetadata=" + recordEntryMetadata,
            ErrorType.REDIS_ACCESS_ERROR, e));
  }

  public Mono<Boolean> putDryRun(RecordEntryMetadata recordEntryMetadata) {
    var dryRunKey = recordEntryMetadata.getDryRunKey();
    var dryRun = recordEntryMetadata.dryRun();
    if (dryRun != null && dryRun) {
      log.debug("Put dryRunKey={} dryRun={}", dryRunKey, dryRun);
      return redisTemplate.opsForValue().multiSet(Map.of(
              dryRunKey, dryRun.toString()
          ))
          .publishOn(SCHEDULER)
          .onErrorMap(e -> SendMetadataException.of("Cannot set dryRun key in cache. recordEntryMetadata=" + recordEntryMetadata,
              ErrorType.REDIS_ACCESS_ERROR, e));

    } else {
      return Mono.just(true);
    }
  }

  public Mono<Boolean> cleanUp(RecordEntryMetadata recordEntryMetadata) {
    var templateSnapshotKey = recordEntryMetadata.getTemplateSnapshotKey();
    var publishedAtKey = recordEntryMetadata.getPublishedAtKey();
    var requestClosedAtKey = recordEntryMetadata.getRequestClosedAtKey();
    var submitClosedAtKey = recordEntryMetadata.getSubmitClosedAtKey();
    log.debug("Cleanup record entry metadata. keys={}, {}, {}, {}", templateSnapshotKey, publishedAtKey, requestClosedAtKey, submitClosedAtKey);
    return redisTemplate.delete(
            templateSnapshotKey,
            publishedAtKey,
            requestClosedAtKey,
            submitClosedAtKey
        )
        .publishOn(SCHEDULER)
        .onErrorMap(e -> SendMetadataException.of("Cannot clean up keys in cache. recordEntryMetadata=" + recordEntryMetadata,
            ErrorType.REDIS_ACCESS_ERROR, e))
        .then(Mono.just(true));
  }

  public Mono<Boolean> putRecordMetadata(RecordMetadata recordMetadata) {
    var recordMetadataKey = recordMetadata.getKey();
    log.trace("Put record metadata. key={}", recordMetadataKey);
    return Mono.fromCallable(() -> this.objectMapper.writeValueAsString(recordMetadata))
        .publishOn(SCHEDULER)
        .flatMap(recordMetaDataJson -> redisTemplate.opsForValue().set(recordMetadataKey, recordMetaDataJson))
        .onErrorMap(e -> SendMetadataException.of("Cannot set record metadata in cache. recordMetadata=" + recordMetadata,
            ErrorType.REDIS_ACCESS_ERROR, e))
        .then(Mono.just(true));
  }

  public Mono<Long> putRecordMetadata(Flux<RecordMetadata> recordMetadataFlux) {
    return recordMetadataFlux
        .flatMap(this::putRecordMetadata)
        .count();
  }

  public Mono<Boolean> verifyRecordEntry(RecordEntryMetadata recordEntryMetadata) {
    return Flux.merge(
        redisTemplate.opsForValue().get(recordEntryMetadata.getRequestClosedAtKey())
            .switchIfEmpty(Mono.error(
                SendMetadataException.of("Send request not exists(requestClosedAt). recordEntryMetadata=" + recordEntryMetadata, ErrorType.BULK_REQUEST_NOT_FOUND_ERROR)))
            .flatMap(requestClosedAtStr -> {
              var closedAt = ZonedDateTime.parse(requestClosedAtStr);
              if (ZonedDateTime.now().isAfter(closedAt)) {
                return Mono.error(
                    SendMetadataException.of("Send request closed. recordEntryMetadata=" + recordEntryMetadata, ErrorType.BULK_REQUEST_CLOSED_ERROR));
              }
              return Mono.just(true);
            })
            .onErrorMap(e -> SendMetadataException.of("Cannot verify record entry. recordEntryMetadata=" + recordEntryMetadata,
                ErrorType.REDIS_ACCESS_ERROR, e)),
        redisTemplate.opsForValue().get(recordEntryMetadata.getResendKey())
            .flatMap(resendStr -> {
              var resend = Boolean.parseBoolean(resendStr);
              if (resend) {
                return Mono.error(
                    SendMetadataException.of("Send request is resending. recordEntryMetadata=" + recordEntryMetadata, ErrorType.BULK_REQUEST_RESENDING_ERROR));
              }
              return Mono.just(true);
            })
            .switchIfEmpty(Mono.just(true))
            .onErrorMap(e -> SendMetadataException.of("Cannot verify record entry. recordEntryMetadata=" + recordEntryMetadata,
                ErrorType.REDIS_ACCESS_ERROR, e))
    ).reduce(Boolean::logicalAnd);
  }

  public Mono<Long> countTicket(String key, Long value) {
    return redisTemplate.opsForValue()
        .increment(key, value)
        .then(Mono.just(value));
  }
}
