package com.hmg.notification.base.domain.kakaotalk.webhook;

import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.KakaotalkException;
import com.hmg.notification.base.common.factory.RestTemplateFactory;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkRecordStatusType;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkWebhookEventType;
import com.hmg.notification.base.common.dto.kakaotalk.model.record.KakaotalkRecordResult;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.KakaotalkRecordDetailDto;
import com.hmg.notification.base.domain.kakaotalk.webhook.model.communication.KakaotalkWebhookRequest;
import com.hmg.notification.base.domain.kakaotalk.webhook.model.dto.KakaotalkWebhookEndpointDetailDto;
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
public class KakaotalkWebhookService {

  private final KakaotalkWebhookEndpointRepository repository;

  private final RestTemplate restTemplate;

  KakaotalkWebhookService(@NonNull final KakaotalkWebhookEndpointRepository kakaotalkWebhookEndpointRepository,
      @NonNull final RestTemplateFactory restTemplateFactory) {
    this.repository = kakaotalkWebhookEndpointRepository;
    this.restTemplate = restTemplateFactory.create();
  }

  private static KakaotalkWebhookEndpointDetailDto toDetailDto(final KakaotalkWebhookEndpointEntity entity) {
    return KakaotalkWebhookEndpointDetailDto.builder()
        .endpointId(entity.getId())
        .productId(entity.getProductId())
        .eventType(KakaotalkWebhookEventType.valueOf(entity.getEventType()))
        .url(entity.getUrl())
        .enabled(entity.getEnabled())
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .updatedAt(entity.getUpdatedAt())
        .updatedBy(entity.getUpdatedBy())
        .build();
  }

  private KakaotalkWebhookRequest toRequest(final KakaotalkRecordResult record) {
    return KakaotalkWebhookRequest.builder()
        .productId(record.productId().toString())
        .recordId(record.entryId().toString())
        .templateId(record.templateId())
        .templateCode(record.templateCode())
        .status(record.status().toString())
        .channelId(record.channelId())
        .receiverNumber(record.receiverNumber())
        .requestedAt(record.requestedAt())
        .submittedAt(record.submittedAt())
        .deliveredAt(record.deliveredAt())
        .failedAt(record.failedAt())
        .failedReason(record.failedReason())
        .resultCode(record.cspResultCode())
        .build();
  }

  @Transactional
  public KakaotalkWebhookEndpointDetailDto register(final UUID productId, final KakaotalkWebhookEventType eventType, final String url) {
    try {
      var entity = KakaotalkWebhookEndpointEntity.builder()
          .productId(productId)
          .eventType(eventType.name())
          .enabled(true)
          .url(url)
          .build();

      validate(productId, eventType, url);

      entity = repository.save(entity);

      return toDetailDto(entity);
    } catch (PersistenceException e) {
      throw KakaotalkException.of("Failed to register kakaotalk webhook endpoint",
          ErrorType.KAKAOTALK_WEBHOOK_DELETING_ENDPOINT_ERROR, e);
    }
  }

  @Transactional(readOnly = true)
  public List<KakaotalkWebhookEndpointDetailDto> getAll(final UUID productId) {
    final var entities = repository.findByProductId(productId);

    if (CollectionUtils.isEmpty(entities)) {
      return List.of();
    }

    return entities.stream().map(KakaotalkWebhookService::toDetailDto).toList();
  }

  @Transactional(readOnly = true)
  public void sendFeedbackWebhook(final KakaotalkRecordResult record) {
    final var endpoints = repository.findByProductIdAndEventTypeAndEnabled(record.productId(), KakaotalkWebhookEventType.MESSAGE_DELIVERY_FEEDBACK.name(), true);
    final var requestBody = toRequest(record);

    for (final var endpoint : ListUtils.emptyIfNull(endpoints)) {
      try {
        restTemplate.postForEntity(endpoint.getUrl(), requestBody, Void.class);
      } catch (RestClientException e) {
        log.error("Failed on requesting kakaotalk webhook for record to endpoint; {} {}", record, endpoint, e);
      }
    }
  }

  @Transactional
  public void delete(final UUID productId, final Integer endpointId) {
    try {
      final var entity = repository.findByIdAndProductId(endpointId, productId);

      repository.delete(entity);
    } catch (PersistenceException e) {
      throw KakaotalkException.of("Failed to delete kakaotalk webhook endpoint",
          ErrorType.KAKAOTALK_WEBHOOK_DELETING_ENDPOINT_ERROR, e);
    }
  }

  @Transactional
  public void enable(final UUID productId, final Integer endpointId) {
    try {
      final var entity = repository.findByIdAndProductId(endpointId, productId);
      entity.setEnabled(true);
      repository.save(entity);
    } catch (PersistenceException e) {
      throw KakaotalkException.of("Failed to enable kakaotalk webhook endpoint",
          ErrorType.KAKAOTALK_WEBHOOK_ENABLE_ENDPOINT_ERROR, e);
    }
  }

  @Transactional
  public void disable(final UUID productId, final Integer endpointId) {
    try {
      final var entity = repository.findByIdAndProductId(endpointId, productId);
      entity.setEnabled(false);
      repository.save(entity);
    } catch (PersistenceException e) {
      throw KakaotalkException.of("Failed to disable kakaotalk webhook endpoint",
          ErrorType.KAKAOTALK_WEBHOOK_DISABLE_ENDPOINT_ERROR, e);
    }
  }

  public void validate(final UUID productId, final KakaotalkWebhookEventType eventType, final String url) {
    if (!StringUtils.startsWith(url, "https://")) {
      throw KakaotalkException.of(ErrorType.KAKAOTALK_WEBHOOK_ENDPOINT_MUST_INCLUDE_HTTPS.getMessage(), ErrorType.KAKAOTALK_WEBHOOK_ENDPOINT_MUST_INCLUDE_HTTPS);
    }

    /*
      Creating a sample payload based on eventType.
     */
    final var requestBody = toRequest(KakaotalkRecordDetailDto.builder()
        .productId(productId)
        .entryId(UUID.randomUUID())
        .templateId(UUID.randomUUID())
        .templateCode("COMPLETED_ORDER")
        .status(KakaotalkRecordStatusType.DELIVERED)
        .channelId("@HMG")
        .receiverNumber("01012341234")
        .requestedAt(ZonedDateTime.now())
        .submittedAt(ZonedDateTime.now())
        .deliveredAt(ZonedDateTime.now())
        .failedAt(ZonedDateTime.now())
        .cspResultCode("1000")
        .build());

    try {
      ResponseEntity<Void> responseEntity = restTemplate.postForEntity(url, requestBody, Void.class);

      if (!responseEntity.getStatusCode().is2xxSuccessful()) {
        log.error("Failed on requesting kakaotalk webhook for record to endpoint; {}, status: {}", url, responseEntity.getStatusCode());
        throw KakaotalkException.of(ErrorType.KAKAOTALK_WEBHOOK_INVALID_ENDPOINT_ERROR.getMessage(), ErrorType.KAKAOTALK_WEBHOOK_INVALID_ENDPOINT_ERROR);
      }
    } catch (Exception e) {
      log.error("Failed on requesting kakaotalk webhook for record to endpoint; {}", url, e);
      throw KakaotalkException.of(ErrorType.KAKAOTALK_WEBHOOK_INVALID_ENDPOINT_ERROR.getMessage(), ErrorType.KAKAOTALK_WEBHOOK_INVALID_ENDPOINT_ERROR);
    }
  }
}
