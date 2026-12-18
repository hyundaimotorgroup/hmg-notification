package com.hmg.notification.integration.api.webhook.model.communication.aws.ses.mail;

import java.time.ZonedDateTime;

public record AwsSesOpen(
    String ipAddress,
    ZonedDateTime timestamp,
    String userAgent
) {

}
