package com.hmg.notification.backends.sms;

import com.hmg.notification.backends.sms.model.csp.CspSmsResponse;
import com.hmg.notification.backends.sms.model.nhn.AddOptOutedNumberRequest;
import com.hmg.notification.backends.sms.model.nhn.GetSmsDetailResponse;
import com.hmg.notification.backends.sms.model.nhn.NhnCloudGetOptOutedNumbersResponse;
import com.hmg.notification.backends.sms.model.nhn.NhnCloudGetSmsDetailResponse;
import com.hmg.notification.backends.sms.model.nhn.NhnCloudSendResponse;
import com.hmg.notification.backends.sms.model.nhn.NhnCloudUploadAttachmentResponse;
import com.hmg.notification.backends.sms.model.nhn.NhnCloudVoidResponse;
import com.hmg.notification.backends.sms.model.nhn.OptOutedNumberPageResponse;
import com.hmg.notification.backends.sms.model.nhn.Recipient;
import com.hmg.notification.backends.sms.model.nhn.SendLmsRequest;
import com.hmg.notification.backends.sms.model.nhn.SendMmsRequest;
import com.hmg.notification.backends.sms.model.nhn.SendResponse;
import com.hmg.notification.backends.sms.model.nhn.SendSmsRequest;
import com.hmg.notification.backends.sms.model.nhn.UploadAttachmentRequest;
import com.hmg.notification.backends.sms.model.nhn.UploadAttachmentResponse;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.model.applications.sms.SmsApplicationResult;
import com.hmg.notification.base.common.error.NhnCloudException;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import com.hmg.notification.modules.csp.nhn.NhnCloudProperties;
import com.hmg.notification.modules.csp.nhn.model.NhnCloudAbstractResponse;
import java.util.List;
import lombok.NonNull;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class NhnSmsClient implements CspSmsClient {

  protected static final ParameterizedTypeReference<NhnCloudSendResponse>
      SEND_SMS_RESPONSE_TYPE = new ParameterizedTypeReference<>() {
  };
  private static final ParameterizedTypeReference<NhnCloudGetSmsDetailResponse>
      GET_SMS_DETAIL_TYPE = new ParameterizedTypeReference<>() {
  };
  private static final ParameterizedTypeReference<NhnCloudUploadAttachmentResponse>
      UPLOAD_ATTACHMENT_RESPONSE_TYPE = new ParameterizedTypeReference<>() {
  };
  private static final ParameterizedTypeReference<NhnCloudGetOptOutedNumbersResponse>
      SMS_OPTED_OUT_NUMBER_PAGE_RESPONSE_TYPE = new ParameterizedTypeReference<>() {
  };
  private static final ParameterizedTypeReference<NhnCloudVoidResponse>
      VOID_RESPONSE_TYPE = new ParameterizedTypeReference<>() {
  };

  private final RestTemplate smsClient;
  protected final NhnCloudProperties.Endpoint endpoint;
  private final String appKey;

  public NhnSmsClient(
      @Qualifier("nhnCloudSmsTemplate") @NonNull final RestTemplate nhnCloudSmsTemplate,
      @NonNull final NhnCloudProperties nhnCloudProperties) {
    this.smsClient = nhnCloudSmsTemplate;
    this.endpoint = nhnCloudProperties.sms();
    this.appKey = nhnCloudProperties.sms().appKey();
  }

  @Override
  public CspSmsResponse sendSmsMessage(
      final SmsApplicationResult application,
      final String billingKey,
      final String recipientNumber,
      final String body,
      final Boolean advertisement) {
    final var senderNumber = application.senderNumber();
    final var sendSmsRequest = SendSmsRequest.builder()
        .sendNo(senderNumber)
        .recipientList(List.of(Recipient.of(recipientNumber)))
        .senderGroupingKey(billingKey)
        .body(body)
        .build();

    final var sendResponse = this.sendSms(sendSmsRequest, advertisement);

    sendResponse.verifySingleSendResult();

    return new CspSmsResponse(sendResponse.data().requestId());
  }

  @Override
  public CspSmsResponse sendLmsMessage(
      final SmsApplicationResult application,
      final String billingKey,
      final String recipientNumber,
      final String title,
      final String body,
      final Boolean advertisement) {
    final var senderNumber = application.senderNumber();
    final var sendLmsRequest = SendLmsRequest.builder()
        .sendNo(senderNumber)
        .recipientList(List.of(Recipient.of(recipientNumber)))
        .senderGroupingKey(billingKey)
        .title(title)
        .body(body)
        .build();

    final var sendResponse = this.sendLms(sendLmsRequest, advertisement);

    sendResponse.verifySingleSendResult();

    return new CspSmsResponse(sendResponse.data().requestId());
  }

  @Override
  public CspSmsResponse sendMmsMessage(
      final SmsApplicationResult application,
      final String billingKey,
      String recipientNumber,
      String title,
      String body,
      List<Integer> attachFileIdList,
      final Boolean advertisement) {
    final var senderNumber = application.senderNumber();
    final var sendMmsRequest = SendMmsRequest.builder()
        .sendNo(senderNumber)
        .recipientList(List.of(Recipient.of(recipientNumber)))
        .senderGroupingKey(billingKey)
        .title(title)
        .body(body)
        .attachFileIdList(attachFileIdList)
        .build();

    final var sendResponse = this.sendMms(sendMmsRequest, advertisement);

    sendResponse.verifySingleSendResult();

    return new CspSmsResponse(sendResponse.data().requestId());
  }

  /*
    Change to private method after applying foreign sending in mass message.Change to private method after applying foreign sending in mass message
   */
  public SendResponse sendSms(final SendSmsRequest sendSmsRequest, final Boolean advertisement) throws NhnCloudException {
    var request = new HttpEntity<>(sendSmsRequest);
    final var endpoint = this.endpoint.getUrl(advertisement ?
                                              NhnCloudProperties.SMS_SEND_ADVERTISEMENT_MESSAGE :
                                              NhnCloudProperties.SMS_SEND_MESSAGE);
    var response =
        smsClient.exchange(
            endpoint,
            HttpMethod.POST,
            request,
            SEND_SMS_RESPONSE_TYPE,
            appKey);

    return NhnCloudAbstractResponse.checkAndReturn(response, ApplicationType.SMS);
  }

  public SendResponse sendSms(final SendSmsRequest sendSmsRequest, final Boolean advertisement, boolean dryRun)
      throws NhnCloudException {
    return sendSms(sendSmsRequest, advertisement);
  }

  /*
    Change to private method after applying foreign sending in mass message.Change to private method after applying foreign sending in mass message
   */
  public SendResponse sendLms(final SendLmsRequest sendLmsRequest, final Boolean advertisement) throws NhnCloudException {
    var request = new HttpEntity<>(sendLmsRequest);
    final var endpoint = this.endpoint.getUrl(advertisement ?
                                              NhnCloudProperties.MMS_SEND_ADVERTISEMENT_MESSAGE :
                                              NhnCloudProperties.MMS_SEND_MESSAGE);
    var response =
        smsClient.exchange(
            endpoint,
            HttpMethod.POST,
            request,
            SEND_SMS_RESPONSE_TYPE,
            appKey
        );
    return NhnCloudAbstractResponse.checkAndReturn(response, ApplicationType.SMS);
  }

  public SendResponse sendLms(final SendLmsRequest sendLmsRequest, final Boolean advertisement, boolean dryRun)
      throws NhnCloudException {
    return sendLms(sendLmsRequest, advertisement);
  }

  public SendResponse sendMms(final SendMmsRequest sendMmsRequest, final Boolean advertisement) throws NhnCloudException {
    final var request = new HttpEntity<>(sendMmsRequest);
    final var endpoint = this.endpoint.getUrl(advertisement ?
                                              NhnCloudProperties.MMS_SEND_ADVERTISEMENT_MESSAGE :
                                              NhnCloudProperties.MMS_SEND_MESSAGE);
    final var response =
        smsClient.exchange(
            endpoint,
            HttpMethod.POST,
            request,
            SEND_SMS_RESPONSE_TYPE,
            appKey);
    return NhnCloudAbstractResponse.checkAndReturn(response, ApplicationType.SMS);
  }

  public GetSmsDetailResponse.GetData getSmsDetail(final String requestId) {
    var response =
        smsClient.exchange(
            endpoint.getUrl(NhnCloudProperties.SMS_GET_DETAIL),
            HttpMethod.GET,
            null,
            GET_SMS_DETAIL_TYPE,
            requestId);

    var smsDetailResult = NhnCloudAbstractResponse.checkAndReturn(response);

    return smsDetailResult.data();
  }

  public UploadAttachmentResponse uploadAttachment(final UploadAttachmentRequest uploadRequest) {
    final var request = new HttpEntity<>(uploadRequest);

    final var response = smsClient.exchange(
        endpoint.getUrl(NhnCloudProperties.MMS_UPLOAD_ATTACHMENT),
        HttpMethod.POST,
        request,
        UPLOAD_ATTACHMENT_RESPONSE_TYPE,
        appKey);
    return NhnCloudAbstractResponse.checkAndReturn(response);
  }

  public OptOutedNumberPageResponse getSmsOptOutedNumbers(
      final String optOutNumber,
      final String optOutedNumber,
      final Integer pageNum,
      final Integer pageSize) {
    final var response =
        smsClient.exchange(
            endpoint.getUrl(NhnCloudProperties.SMS_GET_OPT_OUTED_NUMBERS),
            HttpMethod.GET,
            null,
            SMS_OPTED_OUT_NUMBER_PAGE_RESPONSE_TYPE,
            appKey,
            optOutNumber,
            optOutedNumber,
            pageNum,
            pageSize);
    return NhnCloudAbstractResponse.checkAndReturn(response, ApplicationType.SMS);
  }

  public void addSmsOptOutedNumber(
      final String optOutNumber,
      final String optOutedNumber) {
    final var request = new HttpEntity<>(AddOptOutedNumberRequest.of(optOutNumber, optOutedNumber));
    final var response =
        smsClient.exchange(
            endpoint.getUrl(NhnCloudProperties.SMS_ADD_OPT_OUTED_NUMBER),
            HttpMethod.POST,
            request,
            VOID_RESPONSE_TYPE,
            appKey);

    NhnCloudAbstractResponse.check(response, ApplicationType.SMS);
  }

  public void removeSmsOptOutedNumber(
      final String optOutNumber,
      final String auditUserId,
      final String optOutedNumber) {
    final var response =
        smsClient.exchange(
            endpoint.getUrl(NhnCloudProperties.SMS_REMOVE_OPT_OUTED_NUMBER),
            HttpMethod.DELETE,
            null,
            VOID_RESPONSE_TYPE,
            appKey,
            optOutNumber,
            auditUserId,
            optOutedNumber);

    NhnCloudAbstractResponse.check(response, ApplicationType.SMS);
  }

  @Override
  public SmsTargetType getSmsTargetType() {
    return SmsTargetType.NHN;
  }
}
