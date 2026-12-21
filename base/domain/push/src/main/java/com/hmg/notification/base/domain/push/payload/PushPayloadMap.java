package com.hmg.notification.base.domain.push.payload;

public record PushPayloadMap(
    Object apns,
    Object apnsSandbox,
    Object gcm,
    String defaultMessage
) {

}
