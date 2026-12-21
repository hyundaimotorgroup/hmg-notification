package com.hmg.notification.integration.api.webhook.model.communication.aws.eum;

/**
 * <a href="https://docs.aws.amazon.com/sms-voice/latest/userguide/configuration-sets-event-format.html">AWS userguide</a>
 */
public record AwsEumFeedbackRequest(
    String eventType,
    Double eventVersion,
    Long eventTimestamp,
    Boolean isFinal,
    String originationPhoneNumber,
    String destinationPhoneNumber,
    String isoCountryCode,
    String mcc,
    String mnc,
    String messageId,
    Long messageRequestTimestamp,
    String messageEncoding,
    String messageType,
    String messageStatus,
    String messageStatusDescription,
    Integer totalMessageParts,
    Double totalMessagePrice,
    Double totalCarrierFee
) {

}