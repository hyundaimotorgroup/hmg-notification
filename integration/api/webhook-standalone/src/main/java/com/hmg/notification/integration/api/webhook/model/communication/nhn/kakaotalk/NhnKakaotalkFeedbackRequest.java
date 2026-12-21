package com.hmg.notification.integration.api.webhook.model.communication.nhn.kakaotalk;

import java.util.List;

public record NhnKakaotalkFeedbackRequest<T extends NhnKakaotalkFeedbackHook>(
    String hooksId,
    String webhookConfigId,
    String productName,
    String appKey,
    String event,
    List<T> hooks
) {

}
