package com.hmg.notification.integration.api.send.model.communication.recipient;

import com.hmg.notification.base.common.api.privacy.Masking;
import com.hmg.notification.base.common.api.privacy.MaskingType;
import com.hmg.notification.base.domain.send.excel.EmailReceiver;
import java.util.Map;

public record EmailRecipientResponse(
    @Masking(type = MaskingType.EMAIL) String toEmail,
    @Masking(type = MaskingType.NAME) String toName,
    Map<String, String> parameters,
    Integer rowNumber
) implements RecipientResponse {

  public static EmailRecipientResponse from(EmailReceiver emailReceiver, Integer rowNumber) {
    return new EmailRecipientResponse(emailReceiver.toEmail(), emailReceiver.toName(), emailReceiver.parameters(), rowNumber);
  }

}
