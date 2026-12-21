package com.hmg.notification.base.domain.send.excel;

import com.hmg.notification.base.common.ticket.event.SendEventTarget;
import com.hmg.notification.base.common.utils.EmailUtils;
import com.hmg.notification.base.domain.send.email.EmailSendEventTarget;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.UUID;

public record EmailReceiver(String toEmail, String toName, Map<String, String> parameters) implements ExcelReceiver {

  public EmailReceiver(Map<String, String> mandatoryFields, Map<String, String> parameterFields) {
    this(mandatoryFields.get("toEmail"), mandatoryFields.get("toName"), parameterFields);
    EmailUtils.validateEmail(toEmail);
  }

  @Override
  public SendEventTarget toSendEventTarget(UUID productId, UUID applicationId, UUID recordEntryId, String billingKey, Long collectorId,
      Long recordSequence, ZonedDateTime requestedAt) {
    return EmailSendEventTarget.builder()
        .productId(productId)
        .applicationId(applicationId)
        .recordEntryId(recordEntryId)
        .collectorId(collectorId)
        .recordSequence(recordSequence)
        .email(toEmail)
        .name(toName)
        .parameters(parameters)
        .requestedAt(requestedAt)
        .build();
  }
}
