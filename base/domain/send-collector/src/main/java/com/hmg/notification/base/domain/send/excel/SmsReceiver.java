package com.hmg.notification.base.domain.send.excel;

import com.hmg.notification.base.common.utils.PhoneUtils;
import com.hmg.notification.base.domain.send.sms.SmsSendEventTarget;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.UUID;


public record SmsReceiver(String recipientNumber, Map<String, String> parameters) implements ExcelReceiver {

  public SmsReceiver(Map<String, String> mandatoryFields, Map<String, String> parameterFields) {
    this(mandatoryFields.get("recipientNumber"), parameterFields);
    PhoneUtils.formatToE164(this.recipientNumber); // validate
  }

  public SmsSendEventTarget toSendEventTarget(UUID productId, UUID applicationId, UUID recordEntryId, String billingKey, Long collectorId, Long recordSequence, ZonedDateTime requestedAt) {
    return SmsSendEventTarget.builder()
        .productId(productId)
        .applicationId(applicationId)
        .recordEntryId(recordEntryId)
        .billingKey(billingKey)
        .collectorId(collectorId)
        .recordSequence(recordSequence)
        .receiverNumber(recipientNumber)
        .parameters(parameters)
        .requestedAt(requestedAt)
        .build();
  }
}
