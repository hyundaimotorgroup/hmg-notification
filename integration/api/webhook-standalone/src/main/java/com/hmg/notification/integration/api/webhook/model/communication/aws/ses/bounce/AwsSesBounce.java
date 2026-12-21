package com.hmg.notification.integration.api.webhook.model.communication.aws.ses.bounce;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.ZonedDateTime;
import java.util.List;

public record AwsSesBounce(
    String bounceType,
    String bounceSubType,
    @NotEmpty(message = "[Request Body] {bounce.bouncedRecipients} must be given at least one element") List<@NotNull AwsSesBouncedRecipient> bouncedRecipients,
    ZonedDateTime timestamp,
    String feedbackId,
    String remoteMtaIp,
    String reportingMTA) {

}
