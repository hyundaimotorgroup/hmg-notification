package com.hmg.notification.integration.api.send.model.communication.sms;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.hmg.notification.base.common.error.BulkSendException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.domain.send.sms.SmsSendEvent;
import com.hmg.notification.integration.api.send.model.communication.sms.BulkSendSmsRequest.Receiver;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class BulkSendSmsRequestTest {

  @Test
  @DisplayName("toSendEvent default datetime")
  void toSendEvent() {
    var receiver = new Receiver("01012341234", Collections.emptyMap());
    var recipients = List.of(receiver);
    var templateId = UUID.randomUUID().toString();
    var recordId = UUID.randomUUID().toString();
    var billingKey = "billingKey";

    var smsRequest = new BulkSendSmsRequest(recipients, templateId, recordId, billingKey, null, null, null, false);

    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var recordEntryId = UUID.randomUUID();
    var publishedAt = ZonedDateTime.now();
    var tomorrow = ZonedDateTime.now().plusDays(1);

    SmsSendEvent sendEvent = (SmsSendEvent) smsRequest.toSendEvent(productId, applicationId, recordEntryId, publishedAt);

    Assertions.assertThat(sendEvent.requestClosedAt().withNano(0)).isEqualTo(tomorrow.withNano(0));
    Assertions.assertThat(sendEvent.submitClosedAt().withNano(0)).isEqualTo(tomorrow.withNano(0));
    Assertions.assertThat(sendEvent.scheduledAt()).isNull();
    Assertions.assertThat(sendEvent.publishedAt()).isEqualTo(publishedAt);
  }

  @Test
  @DisplayName("toSendEvent scheduled case")
  void toSendEvent_scheduled_case() {
    var receiver = new Receiver("01012341234", Collections.emptyMap());
    var recipients = List.of(receiver);
    var templateId = UUID.randomUUID().toString();
    var recordId = UUID.randomUUID().toString();
    var billingKey = "billingKey";
    var scheduledAt = ZonedDateTime.now().plusDays(1);

    var smsRequest = new BulkSendSmsRequest(recipients, templateId, recordId, billingKey, null, null, scheduledAt.toString(), false);

    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var recordEntryId = UUID.randomUUID();
    var publishedAt = ZonedDateTime.now();

    SmsSendEvent sendEvent = (SmsSendEvent) smsRequest.toSendEvent(productId, applicationId, recordEntryId, publishedAt);

    Assertions.assertThat(sendEvent.requestClosedAt()).isEqualTo(scheduledAt);
    Assertions.assertThat(sendEvent.submitClosedAt()).isEqualTo(scheduledAt.plusDays(1));
    Assertions.assertThat(sendEvent.scheduledAt()).isEqualTo(scheduledAt.withSecond(0).withNano(0));
    Assertions.assertThat(sendEvent.publishedAt()).isEqualTo(publishedAt);
  }

  @Test
  @DisplayName("toSendEvent invalid scheduledAt")
  void toSendEvent_scheduledAt_invalid() {
    var receiver = new Receiver("01012341234", Collections.emptyMap());
    var recipients = List.of(receiver);
    var templateId = UUID.randomUUID().toString();
    var recordId = UUID.randomUUID().toString();
    var billingKey = "billingKey";
    var scheduledAt = ZonedDateTime.now().minusHours(1);

    var smsRequest = new BulkSendSmsRequest(recipients, templateId, recordId, billingKey, null, null, scheduledAt.toString(), false);

    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var recordEntryId = UUID.randomUUID();
    var publishedAt = ZonedDateTime.now();

    var exception = assertThrows(BulkSendException.class, () -> smsRequest.toSendEvent(productId, applicationId, recordEntryId, publishedAt));

    Assertions.assertThat(exception.getErrorType()).isEqualTo(ErrorType.BULK_SEND_SCHEDULE_TIME_ERROR);
  }
}