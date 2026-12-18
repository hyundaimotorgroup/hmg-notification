package com.hmg.notification.integration.api.webhook.model.communication.aws.ses.complaint;

import com.hmg.notification.base.common.dto.webhook.model.email.AwsSesComplainedRecipientResult;

public record AwsSesComplainedRecipient(String emailAddress) implements
    AwsSesComplainedRecipientResult {

}
