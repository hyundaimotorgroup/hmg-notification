package com.hmg.notification.integration.api.webhook.model.communication.aws.ses.bounce;

import com.hmg.notification.base.common.dto.webhook.model.email.AwsSesBouncedRecipientResult;

public record AwsSesBouncedRecipient(
    String status,
    String action,
    String diagnosticCode,
    String emailAddress) implements AwsSesBouncedRecipientResult {

}
