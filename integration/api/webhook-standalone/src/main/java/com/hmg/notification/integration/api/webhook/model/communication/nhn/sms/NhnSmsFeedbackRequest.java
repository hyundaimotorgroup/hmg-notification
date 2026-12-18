package com.hmg.notification.integration.api.webhook.model.communication.nhn.sms;

import java.util.List;

public record NhnSmsFeedbackRequest<T extends NhnSmsFeedbackHook>(
    String hooksId,
    String webhookConfigId,
    String productName,
    String appKey,
    String event,
    List<T> hooks
) {

}
