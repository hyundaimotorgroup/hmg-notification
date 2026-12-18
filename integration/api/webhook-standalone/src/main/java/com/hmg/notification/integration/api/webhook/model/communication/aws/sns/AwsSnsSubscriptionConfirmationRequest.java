package com.hmg.notification.integration.api.webhook.model.communication.aws.sns;

public record AwsSnsSubscriptionConfirmationRequest(
    String Type,
    String MessageId,
    String Token,
    String TopicArn,
    String Message,
    String SubscribeURL,
    String Timestamp,
    String SignatureVersion,
    String Signature,
    String SigningCertURL) {

}
