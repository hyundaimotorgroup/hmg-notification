package com.hmg.notification.base.domain.notifier;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.SendMetadataException;
import com.hmg.notification.base.common.ticket.metadata.RecordEntryMetadata;
import com.hmg.notification.base.common.ticket.metadata.RecordMetadata;
import com.hmg.notification.base.common.ticket.metadata.RecordSnapshotMetadata;
import java.time.ZonedDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class SendMetadataService {

  protected final RedisTemplate<String, String> redisTemplate;
  protected final ObjectMapper objectMapper;

  protected static final SendMetadataException SEND_REQUEST_NOT_FOUND_EXCEPTION =
      SendMetadataException.of("Send request not found; ", ErrorType.BULK_REQUEST_NOT_FOUND_ERROR);

  protected static final SendMetadataException SUBMIT_CLOSED_AT_FORMAT_EXCEPTION =
      SendMetadataException.of("Cannot parse submitClosedAt; ", ErrorType.BULK_SUBMIT_CLOSED_AT_FORMAT_ERROR);

  protected static final SendMetadataException SEND_TEMPLATE_SNAPSHOT_NOT_FOUND_EXCEPTION =
      SendMetadataException.of("Cannot find template snapshot; ", ErrorType.TEMPLATE_SNAPSHOT_NOT_FOUND_ERROR);

  protected static final SendMetadataException SEND_TEMPLATE_SNAPSHOT_DESERIALIZATION_ERROR =
      SendMetadataException.of("Cannot deserialize template snapshot; ", ErrorType.TEMPLATE_SNAPSHOT_DESERIALIZATION_ERROR);

  public SendMetadataService(RedisTemplate<String, String> redisTemplate, ObjectMapper objectMapper) {
    this.redisTemplate = redisTemplate;
    this.objectMapper = objectMapper;
  }

  @Cacheable(
      key = "#recordEntryMetadata.getTemplateSnapshotKey()",
      value = "templateSnapshot",
      cacheManager = "cacheManager")
  public <TEMPLATE> TEMPLATE getTemplateSnapshot(RecordEntryMetadata recordEntryMetadata, Class<TEMPLATE> templateClass) {
    var templateSnapshotKey = recordEntryMetadata.getTemplateSnapshotKey();
    var templateSnapshotValue = redisTemplate.opsForValue().get(templateSnapshotKey);
    if (templateSnapshotValue == null) {
      throw SEND_TEMPLATE_SNAPSHOT_NOT_FOUND_EXCEPTION;
    }
    try {
      return objectMapper.readValue(templateSnapshotValue, templateClass);
    } catch (JacksonException e) {
      log.error("Cannot deserialize template snapshot. templateSnapshotValue={}", templateSnapshotValue, e);
      throw SEND_TEMPLATE_SNAPSHOT_DESERIALIZATION_ERROR;
    }
  }
  
  public ZonedDateTime getSubmitClosedAt(RecordEntryMetadata recordEntryMetadata) {
    var submitClosedAtKey = recordEntryMetadata.getSubmitClosedAtKey();
    var submitClosedAtValue = redisTemplate.opsForValue().get(submitClosedAtKey);
    if (submitClosedAtValue == null) {
      log.debug("Cannot get submitClosedAt. submitClosedAtKey={}", submitClosedAtKey);
      throw SEND_REQUEST_NOT_FOUND_EXCEPTION;
    }
    try {
      return ZonedDateTime.parse(submitClosedAtValue);
    } catch (DateTimeParseException e) {
      log.error("Cannot parse submitClosedAt. submitClosedAtKey={}, submitClosedAtValue={}", submitClosedAtKey, submitClosedAtValue);
      throw SUBMIT_CLOSED_AT_FORMAT_EXCEPTION;
    }
  }

  @Cacheable(
      key = "#recordEntryMetadata.getScheduledAtKey()",
      value = "scheduledAt",
      cacheManager = "cacheManager")
  public ZonedDateTime getScheduledAt(RecordEntryMetadata recordEntryMetadata) {
    var scheduledAtKey = recordEntryMetadata.getScheduledAtKey();
    var scheduledAtValue = redisTemplate.opsForValue().get(scheduledAtKey);

    if (scheduledAtValue == null) {
      return null;
    }

    try {
      return ZonedDateTime.parse(scheduledAtValue);
    } catch (DateTimeParseException e) {
      log.error("Cannot parse scheduledAt. scheduledAtKey={}, scheduledAtValue={}", scheduledAtKey, scheduledAtValue);
      throw SUBMIT_CLOSED_AT_FORMAT_EXCEPTION;
    }
  }

  public void putRequestClosedAt(RecordEntryMetadata recordEntryMetadata, ZonedDateTime requestClosedAt) {
    var requestClosedAtKey = recordEntryMetadata.getRequestClosedAtKey();
    log.debug("Putting requestClosedAt. key={}, value={}", requestClosedAtKey, requestClosedAt);
    redisTemplate.opsForValue().set(requestClosedAtKey, requestClosedAt.toString());
  }

  public void putSubmitClosedAt(RecordEntryMetadata recordEntryMetadata, ZonedDateTime submitClosedAt) {
    var submitClosedAtKey = recordEntryMetadata.getSubmitClosedAtKey();
    log.debug("Putting submitClosedAt. key={}, value={}", submitClosedAtKey, submitClosedAt);
    redisTemplate.opsForValue().set(submitClosedAtKey, submitClosedAt.toString());
  }

  @Cacheable(
      key = "#recordEntryMetadata.getDryRunKey()",
      value = "dryRun",
      cacheManager = "cacheManager")
  public Boolean getDryRun(RecordEntryMetadata recordEntryMetadata) {
    var mockingKey = recordEntryMetadata.getDryRunKey();
    var mockingValue = redisTemplate.opsForValue().get(mockingKey);
    return Boolean.valueOf(mockingValue);
  }

  public void deleteRecordMetadata(List<? extends RecordMetadata> recordMetadataList) {
    log.debug("Deleting record metadata. count={}", recordMetadataList.size());
    var deleted = recordMetadataList.stream()
        .collect(Collectors.groupingBy(RecordMetadata::slot))
        .entrySet().stream()
        .map(entry -> {
          log.debug("Deleting record metadata. slot key={}, key count={}", entry.getKey(), entry.getValue().size());
          return redisTemplate.delete(entry.getValue().stream().map(RecordMetadata::getKey).toList());
        })
        .filter(Objects::nonNull)
        .reduce(0L, Long::sum);
    log.debug("Deleted record metadata. deleted={}", deleted);
  }

  public void putRecordSnapshotMetadata(RecordSnapshotMetadata<?> recordSnapshotMetadata) {
    var entityKey = recordSnapshotMetadata.getEntityKey();
    var retryCountKey = recordSnapshotMetadata.getRetryCountKey();
    log.debug("Putting record snapshot metadata. entityKey={}", entityKey);
    try {
      var entityJson = objectMapper.writeValueAsString(recordSnapshotMetadata.entity());
      redisTemplate.opsForValue().set(entityKey, entityJson);
    } catch (JacksonException e) {
      log.error("Failed to convert record entity in JSON; entityKey={}", entityKey, e);
    }
  }
}
