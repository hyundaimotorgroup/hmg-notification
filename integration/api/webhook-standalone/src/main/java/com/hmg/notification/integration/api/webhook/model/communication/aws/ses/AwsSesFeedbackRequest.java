package com.hmg.notification.integration.api.webhook.model.communication.aws.ses;

import com.hmg.notification.integration.api.webhook.model.communication.aws.ses.bounce.AwsSesBounce;
import com.hmg.notification.integration.api.webhook.model.communication.aws.ses.complaint.AwsSesCompliant;
import com.hmg.notification.integration.api.webhook.model.communication.aws.ses.delivery.AwsSesDelivery;
import com.hmg.notification.integration.api.webhook.model.communication.aws.ses.mail.AwsSesClick;
import com.hmg.notification.integration.api.webhook.model.communication.aws.ses.mail.AwsSesMail;
import com.hmg.notification.integration.api.webhook.model.communication.aws.ses.mail.AwsSesOpen;
import jakarta.validation.constraints.NotNull;

public record AwsSesFeedbackRequest(
    String eventType,
    @NotNull AwsSesMail mail,
    AwsSesBounce bounce,
    AwsSesCompliant complaint,
    AwsSesDelivery delivery,
    AwsSesOpen open,
    AwsSesClick click
) {

}
