package com.hmg.notification.integration.api.webhook.model.communication.aws.ses.mail;

import java.time.ZonedDateTime;
import java.util.List;

public record AwsSesClick(
    String ipAddress,
    String link,
    List<String> linkTags,
    ZonedDateTime timestamp,
    String userAgent
) {

}
