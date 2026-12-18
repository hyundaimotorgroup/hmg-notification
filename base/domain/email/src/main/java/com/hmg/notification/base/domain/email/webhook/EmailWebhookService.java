package com.hmg.notification.base.domain.email.webhook;

import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordStatusType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailWebhookEventType;
import com.hmg.notification.base.common.dto.email.model.record.EmailRecordResult;
import com.hmg.notification.base.common.error.EmailException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.factory.RestTemplateFactory;
import com.hmg.notification.base.domain.email.record.model.dto.EmailRecordDetailDto;
import com.hmg.notification.base.domain.email.webhook.model.communication.EmailWebhookRequest;
import com.hmg.notification.base.domain.email.webhook.model.dto.EmailWebhookEndpointDetailDto;
import jakarta.persistence.PersistenceException;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
public class EmailWebhookService {

  private final EmailWebhookEndpointRepository repository;

  private final RestTemplate restTemplate;

  EmailWebhookService(
      @NonNull final EmailWebhookEndpointRepository emailWebhookEndpointRepository,
      @NonNull final RestTemplateFactory restTemplateFactory) {
    this.repository = emailWebhookEndpointRepository;
    this.restTemplate = restTemplateFactory.create();
  }

  private static EmailWebhookEndpointDetailDto toDetailDto(
      final EmailWebhookEndpointEntity entity) {
    return EmailWebhookEndpointDetailDto.builder()
        .endpointId(entity.getId())
        .productId(entity.getProductId())
        .eventType(EmailWebhookEventType.valueOf(entity.getEventType()))
        .url(entity.getUrl())
        .enabled(entity.getEnabled())
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .updatedAt(entity.getUpdatedAt())
        .updatedBy(entity.getUpdatedBy())
        .build();
  }

  private EmailWebhookRequest toRequest(final EmailRecordResult record) {
    return EmailWebhookRequest.builder()
        .productId(record.productId().toString())
        .recordId(record.entryId().toString())
        .senderName(record.fromName())
        .senderEmail(record.fromEmail())
        .receiverName(record.toName())
        .receiverEmail(record.toEmail())
        .status(record.status().name())
        .resultCode(record.resultCode())
        .primaryFailureType(record.primaryDeliveryFailedType())
        .secondaryFailureType(record.secondaryDeliveryFailedType())
        .requestedAt(record.requestedAt())
        .submittedAt(record.submittedAt())
        .deliveredAt(record.deliveredAt())
        .failedAt(record.failedAt())
        .failedReason(record.failedReason())
        .build();
  }

  @Transactional
  public EmailWebhookEndpointDetailDto register(final UUID productId, final EmailWebhookEventType eventType, final String url) {
    try {
      var entity = EmailWebhookEndpointEntity.builder()
          .productId(productId)
          .eventType(eventType.name())
          .enabled(true)
          .url(url)
          .build();

      validate(productId, eventType, url);

      entity = repository.save(entity);

      return toDetailDto(entity);
    } catch (PersistenceException e) {
      throw EmailException.of("Failed to register email webhook endpoint",
          ErrorType.EMAIL_WEBHOOK_REGISTERING_ENDPOINT_ERROR, e);
    }
  }

  @Transactional(readOnly = true)
  public List<EmailWebhookEndpointDetailDto> getAll(UUID productId) {
    final var entities = repository.findByProductId(productId);

    if (CollectionUtils.isEmpty(entities)) {
      return List.of();
    }

    return entities.stream().map(EmailWebhookService::toDetailDto).toList();
  }

  @Transactional(readOnly = true)
  public void sendFeedbackWebhook(final EmailRecordResult record) {
    final var endpoints = repository.findByProductIdAndEventTypeAndEnabled(record.productId(), EmailWebhookEventType.MESSAGE_DELIVERY_FEEDBACK.name(), true);
    final var requestBody = toRequest(record);

    for (final var endpoint : endpoints) {
      try {
        restTemplate.postForEntity(endpoint.getUrl(), requestBody, Void.class);
      } catch (RestClientException e) {
        // NOTE: DLQ is not handled in this method. It's upper layer's responsibility.
        //                       Currently, we don't have DLQ. Endpoints failed on request must be returned when DLQ prepared.
        log.error("Failed on requesting email webhook for record to endpoint; {} {}", record,
            endpoint, e);
      }
    }
  }

  @Transactional
  public void delete(final UUID productId, final Integer endpointId) {
    try {
      final var entity = repository.findByIdAndProductId(endpointId, productId);
      repository.delete(entity);
    } catch (PersistenceException e) {
      throw EmailException.of("Failed to delete email webhook endpoint",
          ErrorType.EMAIL_WEBHOOK_DELETING_ENDPOINT_ERROR, e);
    }
  }

  @Transactional
  public void enable(final UUID productId, final Integer endpointId) {
    try {
      final var entity = repository.findByIdAndProductId(endpointId, productId);
      entity.setEnabled(true);
      repository.save(entity);
    } catch (PersistenceException e) {
      throw EmailException.of("Failed to enable email webhook endpoint",
          ErrorType.EMAIL_WEBHOOK_ENABLE_ENDPOINT_ERROR, e);
    }
  }

  @Transactional
  public void disable(final UUID productId, final Integer endpointId) {
    try {
      final var entity = repository.findByIdAndProductId(endpointId, productId);
      entity.setEnabled(false);
      repository.save(entity);
    } catch (PersistenceException e) {
      throw EmailException.of("Failed to disable email webhook endpoint",
          ErrorType.EMAIL_WEBHOOK_DISABLE_ENDPOINT_ERROR, e);
    }
  }

  public void validate(final UUID productId, final EmailWebhookEventType eventType, final String url) {
    if (!StringUtils.startsWith(url, "https://")) {
      throw EmailException.of(ErrorType.EMAIL_WEBHOOK_ENDPOINT_MUST_INCLUDE_HTTPS.getMessage(), ErrorType.EMAIL_WEBHOOK_ENDPOINT_MUST_INCLUDE_HTTPS);
    }

    /*
      Creating a sample payload based on eventType.
     */
    final var requestBody = toRequest(EmailRecordDetailDto.builder()
        .productId(productId)
        .entryId(UUID.randomUUID())
        .fromName("from")
        .fromEmail("from@email.com")
        .toName("to")
        .toEmail("to@email.com")
        .status(EmailRecordStatusType.DELIVERED)
        .primaryDeliveryFailedType("Permanent")
        .secondaryDeliveryFailedType("General")
        .requestedAt(ZonedDateTime.now())
        .submittedAt(ZonedDateTime.now())
        .deliveredAt(ZonedDateTime.now())
        .failedAt(ZonedDateTime.now())
        .build());

    try {
      ResponseEntity<Void> responseEntity = restTemplate.postForEntity(url, requestBody, Void.class);

      if (!responseEntity.getStatusCode().is2xxSuccessful()) {
        log.error("Failed on requesting email webhook for record to endpoint; {}, status: {}", url, responseEntity.getStatusCode());
        throw EmailException.of(ErrorType.EMAIL_WEBHOOK_INVALID_ENDPOINT_ERROR.getMessage(), ErrorType.EMAIL_WEBHOOK_INVALID_ENDPOINT_ERROR);
      }
    } catch (Exception e) {
      log.error("Failed on requesting email webhook for record to endpoint; {}", url, e);
      throw EmailException.of(ErrorType.EMAIL_WEBHOOK_INVALID_ENDPOINT_ERROR.getMessage(), ErrorType.EMAIL_WEBHOOK_INVALID_ENDPOINT_ERROR);
    }
  }
}
