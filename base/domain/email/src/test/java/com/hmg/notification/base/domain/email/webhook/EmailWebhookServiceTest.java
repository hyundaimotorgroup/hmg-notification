package com.hmg.notification.base.domain.email.webhook;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordStatusType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailWebhookEventType;
import com.hmg.notification.base.common.error.EmailException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.factory.RestTemplateFactory;
import com.hmg.notification.base.domain.email.record.model.dto.EmailRecordDetailDto;
import com.hmg.notification.base.domain.email.webhook.model.communication.EmailWebhookRequest;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

class EmailWebhookServiceTest {

  private final EmailWebhookEndpointRepository repository;
  private final RestTemplateFactory restTemplateFactory;
  private final RestTemplate restTemplate;
  private final EmailWebhookService webhookService;

  EmailWebhookServiceTest() {
    this.repository = mock(EmailWebhookEndpointRepository.class);
    this.restTemplateFactory = mock(RestTemplateFactory.class);
    this.restTemplate = mock(RestTemplate.class);
    when(restTemplateFactory.create()).thenReturn(restTemplate);

    this.webhookService = new EmailWebhookService(repository, restTemplateFactory);
  }

  @Test
  void test_enable() {
    final UUID productId = UUID.randomUUID();
    final Integer endpointId = 1;
    final EmailWebhookEndpointEntity entity = EmailWebhookEndpointEntity.builder()
        .enabled(false)
        .build();

    when(repository.findByIdAndProductId(endpointId, productId)).thenReturn(entity);

    webhookService.enable(productId, endpointId);

    ArgumentCaptor<EmailWebhookEndpointEntity> entityArgumentCaptor = ArgumentCaptor.forClass(EmailWebhookEndpointEntity.class);

    verify(repository).save(entityArgumentCaptor.capture());
    Assertions.assertThat(entityArgumentCaptor.getValue().getEnabled())
        .isTrue();
  }

  @Test
  void test_disable() {
    final UUID productId = UUID.randomUUID();
    final Integer endpointId = 1;
    final EmailWebhookEndpointEntity entity = EmailWebhookEndpointEntity.builder()
        .enabled(true)
        .build();

    when(repository.findByIdAndProductId(endpointId, productId)).thenReturn(entity);

    webhookService.disable(productId, endpointId);

    ArgumentCaptor<EmailWebhookEndpointEntity> entityArgumentCaptor = ArgumentCaptor.forClass(EmailWebhookEndpointEntity.class);

    verify(repository).save(entityArgumentCaptor.capture());
    Assertions.assertThat(entityArgumentCaptor.getValue().getEnabled())
        .isFalse();
  }

  @Test
  void test_validate() {
    final UUID productId = UUID.randomUUID();
    final String url = "https://www.example.com";

    when(restTemplate.postForEntity(eq(url), any(), any())).thenReturn(ResponseEntity.ok().build());

    webhookService.validate(productId, EmailWebhookEventType.MESSAGE_DELIVERY_FEEDBACK, url);

    verify(restTemplate).postForEntity(eq(url), any(), any());
  }

  @Test
  void sendFeedbackWebhook_includesResultCode() {
    // given
    final UUID productId = UUID.randomUUID();
    final String expectedResultCode = "5.1.1";
    final var endpoint = EmailWebhookEndpointEntity.builder()
        .url("https://example.com/webhook")
        .enabled(true)
        .build();

    final var record = EmailRecordDetailDto.builder()
        .productId(productId)
        .entryId(UUID.randomUUID())
        .fromName("sender")
        .fromEmail("sender@example.com")
        .toName("receiver")
        .toEmail("receiver@example.com")
        .status(EmailRecordStatusType.DELIVERY_FAILED)
        .resultCode(expectedResultCode)
        .primaryDeliveryFailedType("Permanent")
        .secondaryDeliveryFailedType("General")
        .requestedAt(ZonedDateTime.now())
        .submittedAt(ZonedDateTime.now())
        .failedAt(ZonedDateTime.now())
        .build();

    when(repository.findByProductIdAndEventTypeAndEnabled(
        eq(productId),
        eq(EmailWebhookEventType.MESSAGE_DELIVERY_FEEDBACK.name()),
        eq(true)))
        .thenReturn(List.of(endpoint));

    when(restTemplate.postForEntity(any(String.class), any(), eq(Void.class)))
        .thenReturn(ResponseEntity.ok().build());

    // when
    webhookService.sendFeedbackWebhook(record);

    // then
    ArgumentCaptor<EmailWebhookRequest> captor = ArgumentCaptor.forClass(EmailWebhookRequest.class);
    verify(restTemplate).postForEntity(eq("https://example.com/webhook"), captor.capture(), eq(Void.class));
    Assertions.assertThat(captor.getValue().resultCode()).isEqualTo(expectedResultCode);
  }

  @Test
  void test_validate_http() {
    final UUID productId = UUID.randomUUID();
    final String url = "http://www.example.com";

    var exception = org.junit.jupiter.api.Assertions.assertThrows(EmailException.class, () -> webhookService.validate(productId, EmailWebhookEventType.MESSAGE_DELIVERY_FEEDBACK, url));

    Assertions.assertThat(exception.getErrorType())
        .isEqualTo(ErrorType.EMAIL_WEBHOOK_ENDPOINT_MUST_INCLUDE_HTTPS);
  }
}