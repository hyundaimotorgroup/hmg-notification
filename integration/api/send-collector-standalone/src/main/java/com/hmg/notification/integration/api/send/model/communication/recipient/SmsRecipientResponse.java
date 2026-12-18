package com.hmg.notification.integration.api.send.model.communication.recipient;

import com.hmg.notification.base.common.api.privacy.Masking;
import com.hmg.notification.base.common.api.privacy.MaskingType;
import com.hmg.notification.base.domain.send.excel.SmsReceiver;
import java.util.Map;

public record SmsRecipientResponse(
    @Masking(type = MaskingType.PHONE_NUMBER) String receiverNumber,
    Map<String, String> parameters,
    Integer rowNumber) implements RecipientResponse {

  public static SmsRecipientResponse from(SmsReceiver smsReceiver, Integer rowNumber) {
    return new SmsRecipientResponse(smsReceiver.recipientNumber(), smsReceiver.parameters(), rowNumber);
  }
}
