package com.hmg.notification.integration.api.send.model.communication.email;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.hmg.notification.base.common.error.BulkSendException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.domain.send.email.EmailSendEvent;
import com.hmg.notification.integration.api.send.model.communication.email.BulkSendEmailRequest.Receiver;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class BulkSendEmailRequestTest {

  @Test
  @DisplayName("toSendEvent default datetime")
  void toSendEvent() {
    var receiver = new Receiver("abc@example.com", "name", Collections.emptyMap());
    var recipients = List.of(receiver);
    var templateId = UUID.randomUUID().toString();
    var recordId = UUID.randomUUID().toString();
    var billingKey = "billingKey";

    var emailRequest = new BulkSendEmailRequest(recipients, templateId, recordId, null, null, null, null);

    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var recordEntryId = UUID.randomUUID();
    var publishedAt = ZonedDateTime.now();
    var tomorrow = ZonedDateTime.now().plusDays(1);

    EmailSendEvent sendEvent = (EmailSendEvent) emailRequest.toSendEvent(productId, applicationId, recordEntryId, publishedAt);

    Assertions.assertThat(sendEvent.requestClosedAt().withNano(0)).isEqualTo(tomorrow.withNano(0));
    Assertions.assertThat(sendEvent.submitClosedAt().withNano(0)).isEqualTo(tomorrow.withNano(0));
    Assertions.assertThat(sendEvent.scheduledAt()).isNull();
    Assertions.assertThat(sendEvent.publishedAt()).isEqualTo(publishedAt);
  }

  @Test
  @DisplayName("toSendEvent scheduled case")
  void toSendEvent_scheduled_case() {
    var receiver = new Receiver("abc@example.com", "name", Collections.emptyMap());
    var recipients = List.of(receiver);
    var templateId = UUID.randomUUID().toString();
    var recordId = UUID.randomUUID().toString();
    var scheduledAt = ZonedDateTime.now().plusDays(1);

    var emailRequest = new BulkSendEmailRequest(recipients, templateId, recordId, null, null, scheduledAt.toString(), null);

    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var recordEntryId = UUID.randomUUID();
    var publishedAt = ZonedDateTime.now();

    EmailSendEvent sendEvent = (EmailSendEvent) emailRequest.toSendEvent(productId, applicationId, recordEntryId, publishedAt);

    Assertions.assertThat(sendEvent.requestClosedAt()).isEqualTo(scheduledAt);
    Assertions.assertThat(sendEvent.submitClosedAt()).isEqualTo(scheduledAt.plusDays(1));
    Assertions.assertThat(sendEvent.scheduledAt()).isEqualTo(scheduledAt.withSecond(0).withNano(0));
    Assertions.assertThat(sendEvent.publishedAt()).isEqualTo(publishedAt);
  }

  @Test
  @DisplayName("toSendEvent invalid scheduledAt")
  void toSendEvent_scheduledAt_invalid() {
    var receiver = new Receiver("abc@example.com", "name", Collections.emptyMap());
    var recipients = List.of(receiver);
    var templateId = UUID.randomUUID().toString();
    var recordId = UUID.randomUUID().toString();
    var scheduledAt = ZonedDateTime.now().minusHours(1);

    var emailRequest = new BulkSendEmailRequest(recipients, templateId, recordId, null, null, scheduledAt.toString(), null);

    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var recordEntryId = UUID.randomUUID();
    var publishedAt = ZonedDateTime.now();

    var exception = assertThrows(BulkSendException.class, () -> emailRequest.toSendEvent(productId, applicationId, recordEntryId, publishedAt));

    Assertions.assertThat(exception.getErrorType()).isEqualTo(ErrorType.BULK_SEND_SCHEDULE_TIME_ERROR);
  }
}