package com.hmg.notification.integration.api.webhook.model.communication.nhn.kakaotalk;

public record NhnKakaotalkFeedbackResultCodeHook(
    String hookId,
    String requestId,
    Long recipientSeq,
    String requestDate,
    String createDate,
    String receiveDate,
    String recipientNo,
    String resultCode
) implements NhnKakaotalkFeedbackHook {

}
