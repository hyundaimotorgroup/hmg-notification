package com.hmg.notification.integration.api.send.controller;

import com.hmg.notification.integration.api.send.model.communication.email.BulkSendEmailRequest;
import com.hmg.notification.integration.api.send.model.communication.email.BulkSendEmailRequest.Receiver;
import com.hmg.notification.integration.api.send.model.communication.sms.BulkSendSmsRecipientGroupRequest;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.LongStream;

public class TestDtoFactory {

  public static BulkSendEmailRequest createEmailInitialRequest(
      UUID templateId,
      ZonedDateTime requestClosedAt,
      ZonedDateTime submitClosedAt,
      ZonedDateTime scheduledAt,
      long numReceiver) {
    var recipients = generateEmailReceivers(numReceiver);
    return new BulkSendEmailRequest(
        recipients,
        templateId.toString(),
        null,
        requestClosedAt != null ? requestClosedAt.toString() : null,
        submitClosedAt != null ? submitClosedAt.toString() : null,
        scheduledAt != null ? scheduledAt.toString() : null,
        false);
  }

  public static BulkSendEmailRequest createEmailContinuousRequest(
      UUID recordId,
      long numReceiver) {
    var recipients = generateEmailReceivers(numReceiver);
    return new BulkSendEmailRequest(
        recipients,
        null,
        recordId.toString(),
        null,
        null,
        null,
        false);
  }

  public static BulkSendSmsRecipientGroupRequest createSendSmsRecipientGroupRequest(
      UUID templateId,
      UUID groupId,
      String billingKey,
      ZonedDateTime requestClosedAt,
      ZonedDateTime submitClosedAt,
      ZonedDateTime scheduledAt) {
    return new BulkSendSmsRecipientGroupRequest(
        templateId.toString(),
        groupId.toString(),
        billingKey,
        requestClosedAt.toString(),
        submitClosedAt.toString(),
        scheduledAt.toString()
    );
  }

  private static List<Receiver> generateEmailReceivers(long numReceiver) {
    return LongStream.range(0, numReceiver)
        .mapToObj(i -> new Receiver(i + "@test.com", String.valueOf(i), Map.of("name", String.valueOf(i))))
        .toList();
  }
}
