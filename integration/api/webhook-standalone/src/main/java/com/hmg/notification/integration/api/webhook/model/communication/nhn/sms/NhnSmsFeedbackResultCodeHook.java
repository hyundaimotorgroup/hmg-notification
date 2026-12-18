package com.hmg.notification.integration.api.webhook.model.communication.nhn.sms;

import java.time.LocalDateTime;

public record NhnSmsFeedbackResultCodeHook(
    String hookId,
    String senderType,
    String requestId,
    Long recipientSeq,
    LocalDateTime requestDate,
    LocalDateTime receiveDate,
    String sendNo,
    String recipientNo,
    String messageStatus,
    String recipientGroupingKey,
    String senderGroupingKey,
    String resultCode
) implements NhnSmsFeedbackHook {

}
