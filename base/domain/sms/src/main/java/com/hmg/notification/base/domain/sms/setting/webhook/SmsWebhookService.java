package com.hmg.notification.base.domain.sms.setting.webhook;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordStatusType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsWebhookEventType;
import com.hmg.notification.base.common.dto.sms.model.record.SmsRecordResult;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.SmsException;
import com.hmg.notification.base.common.factory.RestTemplateFactory;
import com.hmg.notification.base.domain.sms.record.model.dto.SmsRecordDetailDto;
import com.hmg.notification.base.domain.sms.setting.webhook.model.communication.SmsWebhookRequest;
import com.hmg.notification.base.domain.sms.setting.webhook.model.dto.SmsWebhookEndpointDetailDto;
import jakarta.persistence.PersistenceException;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.ListUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
public class SmsWebhookService {

  private final SmsWebhookEndpointRepository repository;

  private final RestTemplate restTemplate;

  SmsWebhookService(@NonNull final SmsWebhookEndpointRepository smsWebhookEndpointRepository,
      @NonNull final RestTemplateFactory restTemplateFactory) {
    this.repository = smsWebhookEndpointRepository;
    this.restTemplate = restTemplateFactory.create();
  }

  private static SmsWebhookEndpointDetailDto toDetailDto(final SmsWebhookEndpointEntity entity) {
    return SmsWebhookEndpointDetailDto.builder()
        .endpointId(entity.getId())
        .productId(entity.getProductId())
        .eventType(SmsWebhookEventType.valueOf(entity.getEventType()))
        .url(entity.getUrl())
        .enabled(entity.getEnabled())
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .updatedAt(entity.getUpdatedAt())
        .updatedBy(entity.getUpdatedBy())
        .build();
  }

  private SmsWebhookRequest toRequest(final SmsRecordResult record) {
    return SmsWebhookRequest.builder()
        .productId(record.productId().toString())
        .recordId(record.entryId().toString())
        .type(record.type().name())
        .senderNumber(record.senderNumber())
        .recipientNumber(record.recipientNumber())
        .status(record.status().name())
        .requestedAt(record.requestedAt())
        .submittedAt(record.submittedAt())
        .deliveredAt(record.deliveredAt())
        .failedAt(record.failedAt())
        .resultCode(record.resultCode())
        .failedReason(record.failedReason())
        .build();
  }

  @Transactional
  public SmsWebhookEndpointDetailDto register(final UUID productId, final SmsWebhookEventType eventType, final String url) {
    try {
      var entity = SmsWebhookEndpointEntity.builder()
          .productId(productId)
          .eventType(eventType.name())
          .enabled(true)
          .url(url)
          .build();

      validate(productId, eventType, url);

      entity = repository.save(entity);

      return toDetailDto(entity);
    } catch (PersistenceException e) {
      throw SmsException.of("Failed to register SMS webhook endpoint",
          ErrorType.SMS_SETTINGS_WEBHOOK_REGISTERING_ENDPOINT_ERROR, e);
    }
  }

  @Transactional(readOnly = true)
  public List<SmsWebhookEndpointDetailDto> getAll(final UUID productId) {
    final var entities = repository.findByProductId(productId);

    if (CollectionUtils.isEmpty(entities)) {
      return List.of();
    }

    return entities.stream().map(SmsWebhookService::toDetailDto).toList();
  }

  @Transactional(readOnly = true)
  public void sendFeedbackWebhook(final SmsRecordResult record) {
    final var endpoints = repository.findByProductIdAndEventTypeAndEnabled(record.productId(), SmsWebhookEventType.MESSAGE_DELIVERY_FEEDBACK.name(), true);
    final var requestBody = toRequest(record);

    for (final var endpoint : ListUtils.emptyIfNull(endpoints)) {
      try {
        restTemplate.postForEntity(endpoint.getUrl(), requestBody, Void.class);
      } catch (RestClientException e) {
        // NOTE: DLQ is not handled in this method. It's upper layer's responsibility.
        //                       Currently, we don't have DLQ. Endpoints failed on request must be returned when DLQ prepared.
        log.error("Failed on requesting sms webhook for record to endpoint; {} {}", record, endpoint, e);
      }
    }
  }

  @Transactional
  public void delete(final UUID productId, final Integer endpointId) {
    try {
      final var entity = repository.findByIdAndProductId(endpointId, productId);

      repository.delete(entity);
    } catch (PersistenceException e) {
      throw SmsException.of("Failed to delete SMS webhook endpoint",
          ErrorType.SMS_SETTINGS_WEBHOOK_DELETING_ENDPOINT_ERROR, e);
    }
  }

  @Transactional
  public void enable(final UUID productId, final Integer endpointId) {
    try {
      final var entity = repository.findByIdAndProductId(endpointId, productId);
      entity.setEnabled(true);
      repository.save(entity);
    } catch (PersistenceException e) {
      throw SmsException.of("Failed to enable SMS webhook endpoint",
          ErrorType.SMS_SETTINGS_WEBHOOK_ENABLE_ENDPOINT_ERROR, e);
    }
  }

  @Transactional
  public void disable(final UUID productId, final Integer endpointId) {
    try {
      final var entity = repository.findByIdAndProductId(endpointId, productId);
      entity.setEnabled(false);
      repository.save(entity);
    } catch (PersistenceException e) {
      throw SmsException.of("Failed to disable SMS webhook endpoint",
          ErrorType.SMS_SETTINGS_WEBHOOK_DISABLE_ENDPOINT_ERROR, e);
    }
  }

  public void validate(final UUID productId, final SmsWebhookEventType eventType, final String url) {
    if (!StringUtils.startsWith(url, "https://")) {
      throw SmsException.of(ErrorType.SMS_SETTINGS_WEBHOOK_ENDPOINT_MUST_INCLUDE_HTTPS.getMessage(), ErrorType.SMS_SETTINGS_WEBHOOK_ENDPOINT_MUST_INCLUDE_HTTPS);
    }

    /*
      Creating a sample payload based on eventType.
     */
    final var requestBody = toRequest(SmsRecordDetailDto.builder()
        .productId(productId)
        .entryId(UUID.randomUUID())
        .type(SmsType.SMS)
        .senderNumber("15771577")
        .recipientNumber("01012341234")
        .status(SmsRecordStatusType.DELIVERED)
        .requestedAt(ZonedDateTime.now())
        .submittedAt(ZonedDateTime.now())
        .deliveredAt(ZonedDateTime.now())
        .failedAt(ZonedDateTime.now())
        .build());

    try {
      ResponseEntity<Void> responseEntity = restTemplate.postForEntity(url, requestBody, Void.class);

      if (!responseEntity.getStatusCode().is2xxSuccessful()) {
        log.error("Failed on requesting sms webhook for record to endpoint; {}, status: {}", url, responseEntity.getStatusCode());
        throw SmsException.of(ErrorType.SMS_SETTINGS_WEBHOOK_INVALID_ENDPOINT_ERROR.getMessage(), ErrorType.SMS_SETTINGS_WEBHOOK_INVALID_ENDPOINT_ERROR);
      }
    } catch (Exception e) {
      log.error("Failed on requesting sms webhook for record to endpoint; {}", url, e);
      throw SmsException.of(ErrorType.SMS_SETTINGS_WEBHOOK_INVALID_ENDPOINT_ERROR.getMessage(), ErrorType.SMS_SETTINGS_WEBHOOK_INVALID_ENDPOINT_ERROR);
    }
  }
}
