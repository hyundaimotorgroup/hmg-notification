package com.hmg.notification.integration.api.webhook.model.communication.aws.ses.complaint;

import java.time.ZonedDateTime;
import java.util.List;

public record AwsSesCompliant(
    List<AwsSesComplainedRecipient> complainedRecipients,
    ZonedDateTime timestamp,
    String feedbackId,
    String complaintSubType,
    String userAgent,
    String complaintFeedbackType,
    ZonedDateTime arrivalDate) {

}
