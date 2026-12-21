package com.hmg.notification.integration.api.webhook.model.communication.aws.ses.delivery;

import java.time.ZonedDateTime;
import java.util.List;

public record AwsSesDelivery(
    ZonedDateTime timestamp,
    Long processingTimeMillis,
    List<String> recipients,
    String smtpResponse,
    String reportingMTA,
    String remoteMtaIp
) {

}
