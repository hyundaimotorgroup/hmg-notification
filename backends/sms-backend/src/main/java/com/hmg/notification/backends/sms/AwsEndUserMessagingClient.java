package com.hmg.notification.backends.sms;

import com.hmg.notification.backends.sms.model.csp.CspSmsResponse;
import com.hmg.notification.backends.sms.model.nhn.OptOutedNumberPageResponse;
import com.hmg.notification.backends.sms.model.nhn.UploadAttachmentRequest;
import com.hmg.notification.backends.sms.model.nhn.UploadAttachmentResponse;
import com.hmg.notification.base.common.dto.admin.model.applications.sms.SmsApplicationResult;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.SmsException;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import com.hmg.notification.modules.csp.aws.clients.AwsPinpointClientFactory;
import java.util.List;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.pinpointsmsvoicev2.PinpointSmsVoiceV2Client;
import software.amazon.awssdk.services.pinpointsmsvoicev2.model.SendMediaMessageRequest;
import software.amazon.awssdk.services.pinpointsmsvoicev2.model.SendTextMessageRequest;

@Component("awsSmsClient")
public class AwsEndUserMessagingClient implements CspSmsClient {

  private final AwsPinpointClientFactory pinpointClientFactory;
  private static final String AWS_CONFIGURATION_SET_NAME = "hmg-notification-configuration-for-feedback";

  public AwsEndUserMessagingClient(final AwsPinpointClientFactory pinpointClientFactory) {
    this.pinpointClientFactory = pinpointClientFactory;
  }

  @Override
  public CspSmsResponse sendSmsMessage(final SmsApplicationResult application, final String billingKey, final String recipientNumber, final String body, final Boolean advertisement) {
    final var arn = application.awsResourceName();
    final var sendTextMessageRequest = SendTextMessageRequest.builder()
        .messageBody(body)
        .destinationPhoneNumber(recipientNumber)
        .originationIdentity(arn)
        .configurationSetName(application.applicationId().toString())
        .build();

    var result = pinpointClientFactory.getClient(arn).sendTextMessage(sendTextMessageRequest);

    return new CspSmsResponse(result.messageId());
  }

  @Override
  public CspSmsResponse sendLmsMessage(final SmsApplicationResult application, final String billingKey, final String recipientNumber, final String title, final String body, final Boolean advertisement) {
    final var arn = application.awsResourceName();
    final var sendTextMessageRequest = SendMediaMessageRequest.builder()
        .messageBody(String.format("[%s] %s", title, body))
        .destinationPhoneNumber(recipientNumber)
        .originationIdentity(arn)
        .configurationSetName(application.applicationId().toString())
        .build();

    var result = pinpointClientFactory.getClient(arn).sendMediaMessage(sendTextMessageRequest);

    return new CspSmsResponse(result.messageId());
  }

  @Override
  public CspSmsResponse sendMmsMessage(SmsApplicationResult application, String billingKey, String recipientNumber, String title, String body, List<Integer> attachFileIdList, final Boolean advertisement) {
    throw SmsException.of(ErrorType.SMS_FEATURE_NOT_SUPPORTED);
  }

  @Override
  public UploadAttachmentResponse uploadAttachment(UploadAttachmentRequest uploadRequest) {
    throw SmsException.of(ErrorType.SMS_FEATURE_NOT_SUPPORTED);
  }

  @Override
  public SmsTargetType getSmsTargetType() {
    return SmsTargetType.AWS;
  }

  @Override
  public OptOutedNumberPageResponse getSmsOptOutedNumbers(
      String optOutNumber,
      String optOutedNumber,
      Integer pageNum,
      Integer pageSize) {
    throw SmsException.of(
        "SMS opt-out is only supported by NHN Cloud",
        ErrorType.SMS_OPT_OUTED_NUMBER_ONLY_SUPPORTED_BY_NHN);
  }

  @Override
  public void addSmsOptOutedNumber(String optOutNumber, String optOutedNumber) {
    throw SmsException.of(
        "SMS opt-out is only supported by NHN Cloud",
        ErrorType.SMS_OPT_OUTED_NUMBER_ONLY_SUPPORTED_BY_NHN);
  }

  @Override
  public void removeSmsOptOutedNumber(String optOutNumber, String auditUserId, String optOutedNumber) {
    throw SmsException.of(
        "SMS opt-out is only supported by NHN Cloud",
        ErrorType.SMS_OPT_OUTED_NUMBER_ONLY_SUPPORTED_BY_NHN);
  }

}
