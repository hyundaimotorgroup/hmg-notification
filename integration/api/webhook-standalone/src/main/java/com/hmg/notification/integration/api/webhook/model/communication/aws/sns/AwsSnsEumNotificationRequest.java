package com.hmg.notification.integration.api.webhook.model.communication.aws.sns;

import com.fasterxml.jackson.annotation.JsonProperty;
import tools.jackson.databind.annotation.JsonDeserialize;
import com.hmg.notification.integration.api.webhook.model.communication.aws.eum.AwsEumFeedbackRequest;

public record AwsSnsEumNotificationRequest(
    String Type,
    String MessageId,
    String TopicArn,
    String Subject,
    String Timestamp,
    String SignatureVersion,
    String Signature,
    String SigningCertURL,
    String UnsubscribeURL,

    @JsonProperty("Message")
    @JsonDeserialize(using = EumFeedbackMessageDeserializer.class)
    AwsEumFeedbackRequest message) {

}
