package com.hmg.notification.integration.api.kakaotalk.model.communication.event;

import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;

public record RegisterSubscriptionRequest(
    @Enum(
        message = "[Request Body] {notificationType} must be on of EMAIL, SMS, PUSH, KAKAOTALK, RCS, WHATSAPP",
        clazz = NotificationType.class)
    String notificationType,
    String eventType
) {

}
