package com.hmg.notification.backends.sms;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.backends.sms.SmsContentLimitProperties.Limit;
import com.hmg.notification.backends.sms.model.admin.SmsApplicationTestDto;
import com.hmg.notification.backends.sms.model.csp.CspSmsResponse;
import com.hmg.notification.backends.sms.model.nhn.UploadAttachmentResponse;
import com.hmg.notification.backends.sms.model.nhn.UploadAttachmentResponse.UploadData;
import com.hmg.notification.backends.sms.verifier.SmsContentVerifier;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.constant.OrderBy;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayer;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import com.hmg.notification.base.common.dto.sms.constant.SmsAdvertisementConstants;
import com.hmg.notification.base.common.dto.sms.enumerate.MessageSizeLimitPolicy;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsDeliveryType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsOptOutType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordStatusType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import com.hmg.notification.base.common.dto.sms.model.setting.advertisement.SmsAdvertisementOptOutSettingResult;
import com.hmg.notification.base.common.error.CommonNotificationException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.SmsException;
import com.hmg.notification.base.common.record.SmsRecordSearchOptions;
import com.hmg.notification.base.common.utils.PhoneUtils;
import com.hmg.notification.base.common.utils.StringEncodeUtils;
import com.hmg.notification.base.domain.admin.payer.model.dto.VendorPayerDetailDto;
import com.hmg.notification.base.domain.admin.resource.sector.ResourceSectorService;
import com.hmg.notification.base.domain.sms.record.SmsRecordService;
import com.hmg.notification.base.domain.sms.record.model.dto.CreateSmsRecordDto;
import com.hmg.notification.base.domain.sms.record.model.dto.SmsRecordDetailDto;
import com.hmg.notification.base.domain.sms.record.model.dto.SmsRecordEntryDetailDto;
import com.hmg.notification.base.domain.sms.setting.advertisement.SmsAdvertisementService;
import com.hmg.notification.base.domain.sms.setting.advertisement.model.dto.AdvertisementSettingDetailDto;
import com.hmg.notification.base.domain.sms.setting.advertisement.model.dto.SmsAdvertisementOptOutSettingDetailDto;
import com.hmg.notification.base.domain.sms.setting.webhook.SmsWebhookService;
import com.hmg.notification.base.domain.sms.template.SmsTemplateService;
import com.hmg.notification.base.domain.sms.template.model.dto.SafeSearchTemplatePayloadDto;
import com.hmg.notification.base.domain.sms.template.model.dto.SmsPayloadAttachmentDetailDto;
import com.hmg.notification.base.domain.sms.template.model.dto.SmsTemplatePayloadDetailDto;
import com.hmg.notification.base.domain.sms.template.model.dto.SmsTemplateWithPayloadsDetailDto;
import com.hmg.notification.infra.datasource.redis.SimpleCacheRepository;
import java.io.ByteArrayInputStream;
import java.nio.charset.Charset;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.apache.commons.lang3.tuple.Pair;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.SliceImpl;
import org.springframework.data.domain.Sort;

class SmsServiceTest {

  private final SmsRecordService recordService;
  private final SmsTemplateService templateService;
  private final ResourceSectorService resourceSectorService;
  private final SmsWebhookService webhookService;
  private final NhnSmsClient nhnSmsClient;
  private final AwsEndUserMessagingClient awsSmsClient;
  private final CspSmsClientFactory cspSmsClientFactory;
  private final SmsContentLimitProperties smsContentLimitProperties;
  private final SimpleCacheRepository simpleCacheRepository;
  private final AwsS3Client awsS3Client;
  private final SmsContentVerifier smsContentVerifier;
  private final SmsAdvertisementService advertisementService;
  private final SmsService smsService;
  private static final VendorPayer DEFAULT_CSP_PAYER = null;
  private static final VendorPayerResult NHN_VENDOR_PAYER = new VendorPayerDetailDto(
      0L,
      "NHN ICT Payer",
      VendorType.NHN,
      List.of(NotificationType.SMS),
      "1234",
      List.of(ApplicationRegion.KR),
      List.of(VendorRegion.KR));

  private static final VendorPayerResult AWS_VENDOR_PAYER = new VendorPayerDetailDto(
      1L,
      "AWS ICT Payer",
      VendorType.AWS,
      List.of(NotificationType.SMS),
      "1234",
      List.of(ApplicationRegion.EU, ApplicationRegion.NA),
      List.of(VendorRegion.DE, VendorRegion.US, VendorRegion.MX));

  public SmsServiceTest() {
    this.recordService = mock(SmsRecordService.class);
    this.templateService = mock(SmsTemplateService.class);
    this.resourceSectorService = mock(ResourceSectorService.class);
    this.webhookService = mock(SmsWebhookService.class);
    this.nhnSmsClient = mock(NhnSmsClient.class);
    this.awsSmsClient = mock(AwsEndUserMessagingClient.class);
    this.cspSmsClientFactory = mock(CspSmsClientFactory.class);
    this.smsContentLimitProperties = mock(SmsContentLimitProperties.class);
    this.simpleCacheRepository = mock(SimpleCacheRepository.class);
    this.smsContentVerifier = new SmsContentVerifier(new StringEncodeUtils());
    this.awsS3Client = mock(AwsS3Client.class);
    this.advertisementService = mock(SmsAdvertisementService.class);
    when(smsContentLimitProperties.charset()).thenReturn(Charset.forName("euc-kr"));
    when(smsContentLimitProperties.sms()).thenReturn(new Limit(0, 90));
    when(smsContentLimitProperties.lms()).thenReturn(new Limit(40, 2000));

    this.smsService = new SmsService(
        recordService,
        templateService,
        resourceSectorService,
        webhookService,
        cspSmsClientFactory,
        smsContentLimitProperties,
        advertisementService,
        awsS3Client,
        smsContentVerifier,
        simpleCacheRepository);

    when(cspSmsClientFactory.getClient(ApplicationRegion.KR, NHN_VENDOR_PAYER)).thenReturn(nhnSmsClient);
    when(cspSmsClientFactory.getClient(ApplicationRegion.EU, AWS_VENDOR_PAYER)).thenReturn(awsSmsClient);
    when(cspSmsClientFactory.getClient(ApplicationRegion.NA, AWS_VENDOR_PAYER)).thenReturn(awsSmsClient);
  }

  @Test
  @DisplayName(value = "Send LMS; Success")
  void sendTest_LMS_Success() {
    // given
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var entryId = UUID.randomUUID();
    var senderNumber = "0212345678";
    var recipientNumber = "01011112222";
    var payloadId = 1;
    var smsType = SmsType.LMS;
    var parameters = Map.of("my-title", "Hello", "my-body", "World");
    var templatePayload = SmsTemplatePayloadDetailDto.builder()
        .productId(productId)
        .entryId(entryId)
        .payloadId(payloadId)
        .type(smsType)
        .title("{{my-title}}")
        .body("{{my-body}}")
        .archived(false)
        .build();
    var initialRecord = SmsRecordDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .senderNumber(senderNumber)
        .recipientNumber(recipientNumber)
        .entryId(entryId)
        .payloadId(payloadId)
        .type(smsType)
        .title("Hello")
        .body("world")
        .status(SmsRecordStatusType.REQUEST_ACCEPTED)
        .build();
    var sendResponse = new CspSmsResponse("test-request-id");
    var afterSentRecord = SmsRecordDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .senderNumber(senderNumber)
        .recipientNumber(recipientNumber)
        .entryId(entryId)
        .payloadId(payloadId)
        .type(smsType)
        .title("Hello")
        .body("world")
        .status(SmsRecordStatusType.REQUEST_SUBMITTED)
        .submittedAt(ZonedDateTime.now())
        .build();
    var smsApplication = SmsApplicationTestDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .senderNumber(senderNumber)
        .applicationRegion(ApplicationRegion.KR)
        .vendorRegion(VendorRegion.KR)
        .vendorPayer(NHN_VENDOR_PAYER)
        .build();
    var recordEntry = SmsRecordEntryDetailDto.builder().entryId(entryId).build();

    when(recordService.createRecord(any(CreateSmsRecordDto.class))).thenReturn(initialRecord);
    when(nhnSmsClient.sendLmsMessage(any(), any(), any(), any(), any(), any())).thenReturn(sendResponse);
    when(recordService.updateRecordStatusAsRequestSubmitted(any(), any())).thenReturn(
        afterSentRecord);
    when(cspSmsClientFactory.getClient(any(), eq(NHN_VENDOR_PAYER), any())).thenReturn(nhnSmsClient);

    // when
    var result = smsService.send(
        smsApplication,
        ApplicationRegion.KR,
        templatePayload,
        recordEntry,
        recipientNumber,
        senderNumber,
        parameters,
        MessageSizeLimitPolicy.FAILED,
        null,
        null);

    // then
    assertThat(result).isNotNull();
    assertThat(result.status()).isEqualTo(SmsRecordStatusType.REQUEST_SUBMITTED);

    ArgumentCaptor<CreateSmsRecordDto> createSmsRecordDtoCaptor = ArgumentCaptor.forClass(CreateSmsRecordDto.class);

    verify(recordService).createRecord(createSmsRecordDtoCaptor.capture());
    verify(nhnSmsClient).sendLmsMessage(any(), any(), eq(PhoneUtils.formatToE164(recipientNumber).getRight()), any(), any(), any());
    verify(recordService).updateRecordStatusAsRequestSubmitted(any(), any());

    assertThat(createSmsRecordDtoCaptor.getValue().recipientNumber()).isEqualTo(recipientNumber);
    assertThat(createSmsRecordDtoCaptor.getValue().countryCode()).isEqualTo(PhoneUtils.formatToE164(recipientNumber).getLeft());
  }

  @Test
  @DisplayName(value = "Send LMS; Success")
  void sendTest_LMS_Success_Advertisement() {
    // given
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var entryId = UUID.randomUUID();
    var senderNumber = "0212345678";
    var recipientNumber = "01011112222";
    var optOutNumber = "08011112222";
    var payloadId = 1;
    var smsType = SmsType.LMS;
    var parameters = Map.of("my-title", "Hello", "my-body", "World", SmsAdvertisementConstants.PARAMETER_KR_SENDER_NAME, "현대자동차");
    var templatePayload = SmsTemplatePayloadDetailDto.builder()
        .productId(productId)
        .entryId(entryId)
        .payloadId(payloadId)
        .type(smsType)
        .title("{{my-title}}")
        .body("{{my-body}}")
        .deliveryType(SmsDeliveryType.ADVERTISEMENT)
        .optOutSetting(SmsAdvertisementOptOutSettingDetailDto.builder()
            .advertisementOptOutSettingId(1234L)
            .advertisementSettingId(5678L)
            .number(optOutNumber)
            .build())
        .archived(false)
        .build();
    var initialRecord = SmsRecordDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .senderNumber(senderNumber)
        .recipientNumber(recipientNumber)
        .optOutNumber(optOutNumber)
        .entryId(entryId)
        .payloadId(payloadId)
        .type(smsType)
        .deliveryType(SmsDeliveryType.ADVERTISEMENT)
        .title("Hello")
        .body("world")
        .status(SmsRecordStatusType.REQUEST_ACCEPTED)
        .build();
    var sendResponse = new CspSmsResponse("test-request-id");
    var afterSentRecord = SmsRecordDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .senderNumber(senderNumber)
        .recipientNumber(recipientNumber)
        .optOutNumber(optOutNumber)
        .entryId(entryId)
        .payloadId(payloadId)
        .type(smsType)
        .deliveryType(SmsDeliveryType.ADVERTISEMENT)
        .title("Hello")
        .body("world")
        .status(SmsRecordStatusType.REQUEST_SUBMITTED)
        .submittedAt(ZonedDateTime.now())
        .build();
    var smsApplication = SmsApplicationTestDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .senderNumber(senderNumber)
        .applicationRegion(ApplicationRegion.KR)
        .vendorRegion(VendorRegion.KR)
        .vendorPayer(NHN_VENDOR_PAYER)
        .build();
    var recordEntry = SmsRecordEntryDetailDto.builder().entryId(entryId).build();
    var now = ZonedDateTime.of(2025, 1, 1, 8, 1, 0, 0, ZoneId.of("Asia/Seoul"));

    try (var ignored = mockStatic(ZonedDateTime.class)) {
      when(ZonedDateTime.now()).thenReturn(now);
      when(recordService.createRecord(any(CreateSmsRecordDto.class))).thenReturn(initialRecord);
      when(nhnSmsClient.sendLmsMessage(any(), any(), any(), any(), any(), any())).thenReturn(sendResponse);
      when(recordService.updateRecordStatusAsRequestSubmitted(any(), any())).thenReturn(
          afterSentRecord);
      when(cspSmsClientFactory.getClient(any(), eq(NHN_VENDOR_PAYER), any())).thenReturn(nhnSmsClient);

      // when
      var result = smsService.send(
          smsApplication,
          ApplicationRegion.KR,
          templatePayload,
          recordEntry,
          recipientNumber,
          senderNumber,
          parameters,
          MessageSizeLimitPolicy.FAILED,
          null,
          null);

      // then
      assertThat(result).isNotNull();
      assertThat(result.status()).isEqualTo(SmsRecordStatusType.REQUEST_SUBMITTED);

      ArgumentCaptor<CreateSmsRecordDto> createSmsRecordDtoCaptor = ArgumentCaptor.forClass(CreateSmsRecordDto.class);

      verify(recordService).createRecord(createSmsRecordDtoCaptor.capture());
      verify(nhnSmsClient).sendLmsMessage(any(), any(), eq(PhoneUtils.formatToE164(recipientNumber).getRight()), any(), any(), any());
      verify(recordService).updateRecordStatusAsRequestSubmitted(any(), any());

      assertThat(createSmsRecordDtoCaptor.getValue().recipientNumber()).isEqualTo(recipientNumber);
      assertThat(createSmsRecordDtoCaptor.getValue().countryCode()).isEqualTo(PhoneUtils.formatToE164(recipientNumber).getLeft());
    }
  }

  @Test
  @DisplayName(value = "Send LMS; Failed because of parameter absent")
  void sendTest_LMS_Failure_Advertisement_ParameterAbsent() {
    // given
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var entryId = UUID.randomUUID();
    var senderNumber = "0212345678";
    var recipientNumber = "01011112222";
    var payloadId = 1;
    var smsType = SmsType.LMS;
    var parameters = Map.of("my-title", "Hello", "my-body", "World");
    var templatePayload = SmsTemplatePayloadDetailDto.builder()
        .productId(productId)
        .entryId(entryId)
        .payloadId(payloadId)
        .type(smsType)
        .title("{{my-title}}")
        .body("{{my-body}}")
        .deliveryType(SmsDeliveryType.ADVERTISEMENT)
        .optOutSetting(SmsAdvertisementOptOutSettingDetailDto.builder()
            .advertisementOptOutSettingId(1234L)
            .advertisementSettingId(5678L)
            .number("08011112222")
            .build())
        .archived(false)
        .build();
    var initialRecord = SmsRecordDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .senderNumber(senderNumber)
        .recipientNumber(recipientNumber)
        .entryId(entryId)
        .payloadId(payloadId)
        .type(smsType)
        .title("Hello")
        .body("world")
        .status(SmsRecordStatusType.REQUEST_ACCEPTED)
        .build();
    var sendResponse = new CspSmsResponse("test-request-id");
    var afterSentRecord = SmsRecordDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .senderNumber(senderNumber)
        .recipientNumber(recipientNumber)
        .entryId(entryId)
        .payloadId(payloadId)
        .type(smsType)
        .title("Hello")
        .body("world")
        .status(SmsRecordStatusType.REQUEST_FAILED)
        .failedReason("Advertisement SMS tried to send during night time from 9 PM to 8 AM")
        .submittedAt(ZonedDateTime.now())
        .build();
    var smsApplication = SmsApplicationTestDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .senderNumber(senderNumber)
        .applicationRegion(ApplicationRegion.KR)
        .vendorRegion(VendorRegion.KR)
        .vendorPayer(NHN_VENDOR_PAYER)
        .build();
    var recordEntry = SmsRecordEntryDetailDto.builder().entryId(entryId).build();
    var now = ZonedDateTime.of(2025, 1, 1, 22, 0, 0, 0, ZoneId.of("Asia/Seoul"));

    try (var ignored = mockStatic(ZonedDateTime.class)) {
      when(ZonedDateTime.now()).thenReturn(now);
      when(recordService.createRecord(any(CreateSmsRecordDto.class))).thenReturn(initialRecord);
      when(nhnSmsClient.sendLmsMessage(any(), any(), any(), any(), any(), any())).thenReturn(sendResponse);
      when(recordService.updateRecordStatusAsRequestFailed(any(), any())).thenReturn(
          afterSentRecord);

      // when / then
      assertThrows(SmsException.class, () -> smsService.send(
          smsApplication,
          ApplicationRegion.KR,
          templatePayload,
          recordEntry,
          recipientNumber,
          senderNumber,
          parameters,
          MessageSizeLimitPolicy.FAILED,
          null,
          null));
    }
  }

  @Test
  @DisplayName(value = "Send LMS; Failed because of night time")
  void sendTest_LMS_Failure_Advertisement_NightTime() {
    // given
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var entryId = UUID.randomUUID();
    var senderNumber = "0212345678";
    var recipientNumber = "01011112222";
    var optOutNumber = "08011112222";
    var payloadId = 1;
    var smsType = SmsType.LMS;
    var parameters = Map.of("my-title", "Hello", "my-body", "World", SmsAdvertisementConstants.PARAMETER_KR_SENDER_NAME, "현대자동차");
    var templatePayload = SmsTemplatePayloadDetailDto.builder()
        .productId(productId)
        .entryId(entryId)
        .payloadId(payloadId)
        .type(smsType)
        .title("{{my-title}}")
        .body("{{my-body}}")
        .deliveryType(SmsDeliveryType.ADVERTISEMENT)
        .optOutSetting(SmsAdvertisementOptOutSettingDetailDto.builder()
            .advertisementOptOutSettingId(1234L)
            .advertisementSettingId(5678L)
            .number(optOutNumber)
            .build())
        .archived(false)
        .build();
    var templatePayloadDetailDto = SmsTemplateWithPayloadsDetailDto.builder()
        .productId(productId)
        .entryId(entryId)
        .enabled(true)
        .sectors(Set.of(PredefinedSector.ALL.name()))
        .payloads(Map.of(1, templatePayload))
        .build();
    var templatePayloadSafeSearch = SafeSearchTemplatePayloadDto.builder()
        .productId(productId)
        .entryId(entryId)
        .build();
    var initialRecord = SmsRecordDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .senderNumber(senderNumber)
        .recipientNumber(recipientNumber)
        .optOutNumber(optOutNumber)
        .entryId(entryId)
        .payloadId(payloadId)
        .type(smsType)
        .deliveryType(SmsDeliveryType.ADVERTISEMENT)
        .title("Hello")
        .body("world")
        .status(SmsRecordStatusType.REQUEST_ACCEPTED)
        .build();
    var sendResponse = new CspSmsResponse("test-request-id");
    var afterSentRecord = SmsRecordDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .senderNumber(senderNumber)
        .recipientNumber(recipientNumber)
        .optOutNumber(optOutNumber)
        .entryId(entryId)
        .payloadId(payloadId)
        .type(smsType)
        .deliveryType(SmsDeliveryType.ADVERTISEMENT)
        .title("Hello")
        .body("world")
        .status(SmsRecordStatusType.REQUEST_FAILED)
        .failedReason("Advertisement SMS tried to send during night time from 9 PM to 8 AM")
        .submittedAt(ZonedDateTime.now())
        .build();
    var smsApplication = SmsApplicationTestDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .senderNumber(senderNumber)
        .applicationRegion(ApplicationRegion.KR)
        .vendorRegion(VendorRegion.KR)
        .vendorPayer(NHN_VENDOR_PAYER)
        .build();
    var recordEntry = SmsRecordEntryDetailDto.builder().entryId(entryId).build();
    var now = ZonedDateTime.of(2025, 1, 1, 22, 0, 0, 0, ZoneId.of("Asia/Seoul"));

    try (var ignored = mockStatic(ZonedDateTime.class)) {
      when(ZonedDateTime.now()).thenReturn(now);
      when(templateService.getWithPayloads(eq(templatePayloadSafeSearch))).thenReturn(templatePayloadDetailDto);
      when(recordService.createRecord(any(CreateSmsRecordDto.class))).thenReturn(initialRecord);
      when(nhnSmsClient.sendLmsMessage(any(), any(), any(), any(), any(), any())).thenReturn(sendResponse);
      when(recordService.updateRecordStatusAsRequestFailed(any(), any())).thenReturn(
          afterSentRecord);

      // when
      final var result = smsService.send(
          smsApplication,
          ApplicationRegion.KR,
          templatePayload,
          recordEntry,
          recipientNumber,
          senderNumber,
          parameters,
          MessageSizeLimitPolicy.FAILED,
          null,
          null);

      // then
      assertEquals(afterSentRecord, result);
      verify(recordService).updateRecordStatusAsRequestFailed(any(), any());
    }
  }

  @Test
  @DisplayName(value = "Send LMS with exceeded title; Failure")
  void sendTest_LMS_Exceeded_Title_Failure() {
    // given
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var entryId = UUID.randomUUID();
    var senderNumber = "0212345678";
    var recipientNumber = "01011112222";
    var payloadId = 1;
    var smsType = SmsType.LMS;
    var titleParam = "가나다라마바사아자차카타파하가나다라마바사"; // 21 korean chars -> 42 bytes(euc-kr), exceeded LMS title
    var parameters = Map.of("my-title", titleParam, "my-body", "World");
    var templatePayload = SmsTemplatePayloadDetailDto.builder()
        .productId(productId)
        .entryId(entryId)
        .payloadId(payloadId)
        .type(smsType)
        .title("{{my-title}}")
        .body("{{my-body}}")
        .archived(false)
        .build();
    var smsApplication = SmsApplicationTestDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .applicationRegion(ApplicationRegion.KR)
        .vendorRegion(VendorRegion.KR)
        .vendorPayer(NHN_VENDOR_PAYER)
        .senderNumber(senderNumber)
        .build();
    var recordEntry = SmsRecordEntryDetailDto.builder().entryId(entryId).build();
    var initialRecord = SmsRecordDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .senderNumber(senderNumber)
        .recipientNumber(recipientNumber)
        .entryId(entryId)
        .payloadId(payloadId)
        .type(smsType)
        .body("my-body")
        .title(titleParam)
        .status(SmsRecordStatusType.REQUEST_FAILED)
        .build();
    var afterSentRecord = SmsRecordDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .senderNumber(senderNumber)
        .recipientNumber(recipientNumber)
        .entryId(entryId)
        .payloadId(payloadId)
        .type(smsType)
        .status(SmsRecordStatusType.REQUEST_FAILED)
        .failedReason(ErrorType.SMS_CONTENT_BYTE_EXCEEDED_ERROR.getMessage())
        .submittedAt(ZonedDateTime.now())
        .build();

    when(recordService.createRecord(any(CreateSmsRecordDto.class))).thenReturn(initialRecord);
    when(recordService.updateRecordStatusAsRequestFailed(any(), any())).thenReturn(
        afterSentRecord);

    // when
    var result = smsService.send(
        smsApplication,
        ApplicationRegion.KR,
        templatePayload,
        recordEntry,
        recipientNumber,
        senderNumber,
        parameters,
        MessageSizeLimitPolicy.FAILED,
        null,
        null);
    verify(recordService, times(1)).updateRecordStatusAsRequestFailed(any(), any());
    assertThat(result).isNotNull();
    assertThat(result.status()).isEqualTo(SmsRecordStatusType.REQUEST_FAILED);
    assertThat(result.failedReason()).isEqualTo(ErrorType.SMS_CONTENT_BYTE_EXCEEDED_ERROR.getMessage());
  }

  @Test
  @DisplayName(value = "Send LMS with exceeded title and body; Failure")
  void sendTest_LMS_Exceeded_Title_And_Body_Failure() {
    // given
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var entryId = UUID.randomUUID();
    var senderNumber = "0212345678";
    var recipientNumber = "01011112222";
    var payloadId = 1;
    var smsType = SmsType.LMS;
    var titleParam = "가나다라마바사아자차카타파하가나다라마바"; // 20 korean chars -> 40 bytes(euc-kr)
    var bodyParam = "가".repeat(981); // 981 korean chars -> 1962 bytes(euc-kr)    40 + 1982 = 2002, exceeded LMS content

    var parameters = Map.of("my-title", titleParam, "my-body", bodyParam);
    var templatePayload = SmsTemplatePayloadDetailDto.builder()
        .productId(productId)
        .entryId(entryId)
        .payloadId(payloadId)
        .type(smsType)
        .title("{{my-title}}")
        .body("{{my-body}}")
        .archived(false)
        .build();
    var smsApplication = SmsApplicationTestDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .applicationRegion(ApplicationRegion.KR)
        .vendorRegion(VendorRegion.KR)
        .vendorPayer(NHN_VENDOR_PAYER)
        .senderNumber(senderNumber)
        .build();
    var recordEntry = SmsRecordEntryDetailDto.builder().entryId(entryId).build();
    var initialRecord = SmsRecordDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .senderNumber(senderNumber)
        .recipientNumber(recipientNumber)
        .entryId(entryId)
        .payloadId(payloadId)
        .type(smsType)
        .body("my-body")
        .title(titleParam)
        .status(SmsRecordStatusType.REQUEST_FAILED)
        .build();
    var sendResponse = new CspSmsResponse("test-request-id");
    var afterSentRecord = SmsRecordDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .senderNumber(senderNumber)
        .recipientNumber(recipientNumber)
        .entryId(entryId)
        .payloadId(payloadId)
        .type(smsType)
        .status(SmsRecordStatusType.REQUEST_FAILED)
        .failedReason(ErrorType.SMS_CONTENT_BYTE_EXCEEDED_ERROR.getMessage())
        .submittedAt(ZonedDateTime.now())
        .build();

    // when
    when(recordService.createRecord(any(CreateSmsRecordDto.class))).thenReturn(initialRecord);
    when(cspSmsClientFactory.getClient(any(), eq(NHN_VENDOR_PAYER))).thenReturn(nhnSmsClient);
    when(nhnSmsClient.sendLmsMessage(any(), any(), any(), any(), any(), any())).thenReturn(sendResponse);
    when(recordService.updateRecordStatusAsRequestFailed(any(), any())).thenReturn(
        afterSentRecord);

    var result = smsService.send(
        smsApplication,
        ApplicationRegion.KR,
        templatePayload,
        recordEntry,
        recipientNumber,
        senderNumber,
        parameters,
        MessageSizeLimitPolicy.FAILED,
        null,
        null);
    assertThat(result).isNotNull();
    assertThat(result.status()).isEqualTo(SmsRecordStatusType.REQUEST_FAILED);
    assertThat(result.failedReason()).isEqualTo(ErrorType.SMS_CONTENT_BYTE_EXCEEDED_ERROR.getMessage());
  }

  @Test
  @DisplayName(value = "Send SMS with exceeded body when limit policy is TRUNCATE_SEND; Success")
  void sendTest_SMS_Exceeded_Body_When_TRUNCATE_SEND_Failure() {
    // given
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var entryId = UUID.randomUUID();
    var senderNumber = "0212345678";
    var recipientNumber = "01011112222";
    var payloadId = 1;
    var smsType = SmsType.SMS;
    var bodyParam = "가".repeat(71); // 981 korean chars -> 1962 bytes(euc-kr)    40 + 1982 = 2002, exceeded LMS content

    var parameters = Map.of("my-body", bodyParam);
    var templatePayload = SmsTemplatePayloadDetailDto.builder()
        .productId(productId)
        .entryId(entryId)
        .payloadId(payloadId)
        .type(smsType)
        .body("{{my-body}}")
        .archived(false)
        .build();
    var smsApplication = SmsApplicationTestDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .applicationRegion(ApplicationRegion.KR)
        .vendorRegion(VendorRegion.KR)
        .vendorPayer(NHN_VENDOR_PAYER)
        .senderNumber(senderNumber)
        .build();
    var recordEntry = SmsRecordEntryDetailDto.builder().entryId(entryId).build();
    var initialRecord = SmsRecordDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .senderNumber(senderNumber)
        .recipientNumber(recipientNumber)
        .entryId(entryId)
        .payloadId(payloadId)
        .type(smsType)
        .body("가".repeat(70))
        .status(SmsRecordStatusType.REQUEST_ACCEPTED)
        .build();
    var sendResponse = new CspSmsResponse("test-request-id");
    var afterSentRecord = SmsRecordDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .senderNumber(senderNumber)
        .recipientNumber(recipientNumber)
        .entryId(entryId)
        .payloadId(payloadId)
        .type(smsType)
        .body("가".repeat(70))
        .status(SmsRecordStatusType.REQUEST_SUBMITTED)
        .submittedAt(ZonedDateTime.now())
        .build();

    // when
    when(recordService.createRecord(any(CreateSmsRecordDto.class))).thenReturn(initialRecord);
    when(nhnSmsClient.sendSmsMessage(any(), any(), any(), any(), any())).thenReturn(sendResponse);
    when(cspSmsClientFactory.getClient(any(), eq(NHN_VENDOR_PAYER), any())).thenReturn(nhnSmsClient);
    when(recordService.updateRecordStatusAsRequestSubmitted(any(), any())).thenReturn(
        afterSentRecord);

    var result = smsService.send(
        smsApplication,
        ApplicationRegion.KR,
        templatePayload,
        recordEntry,
        recipientNumber,
        senderNumber,
        parameters,
        MessageSizeLimitPolicy.TRUNCATE_SEND,
        null,
        null);
    assertThat(result).isNotNull();
    assertThat(result.status()).isEqualTo(SmsRecordStatusType.REQUEST_SUBMITTED);
    assertThat(result.body()).isEqualTo("가".repeat(70));

    // then
    verify(recordService).createRecord(any(CreateSmsRecordDto.class));
    verify(recordService).updateRecordStatusAsRequestSubmitted(any(), any());
  }

  @Test
  @DisplayName(value = "Send international; Failure")
  void send__international_sending_Failure() {
    // given
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var entryId = UUID.randomUUID();
    var senderNumber = "0212345678";
    var recipientNumber = "+13322076524"; // US recipientNumber
    var payloadId = 1;
    var smsType = SmsType.LMS;
    var titleParam = "가나다라마바사아자차카타파";
    var parameters = Map.of("my-title", titleParam, "my-body", "World");
    var templatePayload = SmsTemplatePayloadDetailDto.builder()
        .productId(productId)
        .entryId(entryId)
        .payloadId(payloadId)
        .type(smsType)
        .title("{{my-title}}")
        .body("{{my-body}}")
        .archived(false)
        .build();
    var smsApplication = SmsApplicationTestDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .applicationRegion(ApplicationRegion.KR)
        .vendorRegion(VendorRegion.KR)
        .vendorPayer(NHN_VENDOR_PAYER)
        .senderNumber(senderNumber)
        .build();
    var recordEntry = SmsRecordEntryDetailDto.builder().entryId(entryId).build();
    var initialRecord = SmsRecordDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .senderNumber(senderNumber)
        .recipientNumber(recipientNumber)
        .entryId(entryId)
        .payloadId(payloadId)
        .type(smsType)
        .body("my-body")
        .title(titleParam)
        .status(SmsRecordStatusType.REQUEST_FAILED)
        .build();

    when(recordService.createRecord(any(CreateSmsRecordDto.class))).thenReturn(initialRecord);
    when(recordService.updateRecordStatusAsRequestFailed(any(), eq(ErrorType.SMS_NOT_ENABLED_INTERNATIONAL_SENDING.getMessage()))).thenReturn(initialRecord);

    // when
    var result = smsService.send(
        smsApplication,
        ApplicationRegion.KR,
        templatePayload,
        recordEntry,
        recipientNumber,
        senderNumber,
        parameters,
        MessageSizeLimitPolicy.FAILED,
        null,
        null);
    assertThat(result).isNotNull();
    assertThat(result.status()).isEqualTo(SmsRecordStatusType.REQUEST_FAILED);

    // then
    verify(recordService).updateRecordStatusAsRequestFailed(any(), eq(ErrorType.SMS_NOT_ENABLED_INTERNATIONAL_SENDING.getMessage()));
  }


  @ParameterizedTest
  @MethodSource("templatePersonalizeStream")
  void test_personalize(String personalizedContent, Map<String, String> parameters) {
    final var content = "총액: {{orderAmount}}";

    final var result = SmsService.personalize(content, parameters);

    assertEquals(personalizedContent, result);
  }

  private static Stream<Arguments> templatePersonalizeStream() {
    return Stream.of(
        Arguments.of("총액: $100,000.00", Map.of("orderAmount", "$100,000.00")),
        Arguments.of("총액: 100000", Map.of("orderAmount", "100000")),
        Arguments.of("총액: *100000", Map.of("orderAmount", "*100000")),
        Arguments.of("총액: ^100000", Map.of("orderAmount", "^100000")),
        Arguments.of("총액: ?100000", Map.of("orderAmount", "?100000")),
        Arguments.of("총액: +100000", Map.of("orderAmount", "+100000"))
    );
  }

  @ParameterizedTest
  @MethodSource("templateSmsTypePersonalizeStream")
  void test_personalize(
      final SmsType type,
      final SmsDeliveryType deliveryType,
      final Map<String, String> parameters,
      final SmsAdvertisementOptOutSettingResult smsAdvertisementOptOutSetting,
      final String expectedTitle,
      final String expectedBody) {
    final var title = "총액: {{orderAmount}}";
    final var body = "총액: {{orderAmount}}";

    final Pair<String, String> result = SmsService.personalize(type, deliveryType, title, body, parameters, smsAdvertisementOptOutSetting);

    assertEquals(expectedTitle, result.getLeft());
    assertEquals(expectedBody, result.getRight());
  }

  private static Stream<Arguments> templateSmsTypePersonalizeStream() {
    final var smsAdvertisementOptOutSetting = SmsAdvertisementOptOutSettingDetailDto.builder()
        .number("0800000000")
        .build();

    final var generalParams = Map.of("orderAmount", "$100,000.00");
    final var adParams = Map.of("orderAmount", "$100,000.00", "@senderName", "TestSender");

    return Stream.of(
        Arguments.of(SmsType.SMS, SmsDeliveryType.GENERAL, generalParams, null,
            "총액: $100,000.00",
            "총액: $100,000.00"),
        Arguments.of(SmsType.LMS, SmsDeliveryType.GENERAL, generalParams, null,
            "총액: $100,000.00",
            "총액: $100,000.00"),
        Arguments.of(SmsType.MMS, SmsDeliveryType.GENERAL, generalParams, null,
            "총액: $100,000.00",
            "총액: $100,000.00"),
        Arguments.of(SmsType.SMS, SmsDeliveryType.ADVERTISEMENT, adParams, smsAdvertisementOptOutSetting,
            "(광고)총액: $100,000.00",
            "(광고)(TestSender)\n총액: $100,000.00\n무료수신거부 0800000000"),
        Arguments.of(SmsType.LMS, SmsDeliveryType.ADVERTISEMENT, adParams, smsAdvertisementOptOutSetting,
            "(광고)총액: $100,000.00",
            "(광고)(TestSender)\n\n총액: $100,000.00\n\n무료수신거부 0800000000"),
        Arguments.of(SmsType.MMS, SmsDeliveryType.ADVERTISEMENT, adParams, smsAdvertisementOptOutSetting,
            "(광고)총액: $100,000.00",
            "(광고)(TestSender)\n\n총액: $100,000.00\n\n무료수신거부 0800000000")
    );
  }

  @Test
  @DisplayName(value = "Send LMS with invalid recipientNumber")
  void sendTest_LMS_invalid_recipientNumber() {
    // given
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var entryId = UUID.randomUUID();
    var senderNumber = "0212345678";
    var recipientNumber = "01011112222adsfasdf";
    var payloadId = 1;
    var smsType = SmsType.LMS;
    var titleParam = "가나다라마바사아자차카타사";
    var parameters = Map.of("my-title", titleParam, "my-body", "World");
    var templatePayload = SmsTemplatePayloadDetailDto.builder()
        .productId(productId)
        .entryId(entryId)
        .payloadId(payloadId)
        .type(smsType)
        .title("{{my-title}}")
        .body("{{my-body}}")
        .archived(false)
        .build();
    var smsApplication = SmsApplicationTestDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .senderNumber(senderNumber)
        .build();
    var recordEntry = SmsRecordEntryDetailDto.builder().entryId(entryId).build();

    // when
    var result = catchThrowableOfType(
        () -> smsService.send(
            smsApplication,
            ApplicationRegion.KR,
            templatePayload,
            recordEntry,
            recipientNumber,
            senderNumber,
            parameters,
            MessageSizeLimitPolicy.FAILED,
            null,
            null), CommonNotificationException.class);
    assertThat(result).isNotNull();
    assertThat(result.getErrorType()).isEqualTo(ErrorType.INVALID_RECEIVER_NUMBER_FORMAT_ERROR);

    // then
    verify(recordService, times(0)).createRecord(any(CreateSmsRecordDto.class));
    verify(nhnSmsClient, times(0)).sendLmsMessage(any(), any(), any(), any(), any(), any());
    verify(recordService, times(0)).updateRecordStatusAsRequestSubmitted(any(), any());
  }

  @Test
  @DisplayName(value = "Send SMS; AWS Client")
  void sendTest_SMS_by_AWS() {
    // given
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var entryId = UUID.randomUUID();
    var senderNumber = "0212345678";
    var awsResourceName = "arn:aws:sms-voice:eu-central-1:123456789012:pool/pool-1234aa12a1234a1a2a3a44aab5a678a9";
    var recipientNumber = "01011112222";
    var payloadId = 1;
    var smsType = SmsType.SMS;
    var parameters = Map.of("my-title", "Hello", "my-body", "World");
    var templatePayload = SmsTemplatePayloadDetailDto.builder()
        .productId(productId)
        .entryId(entryId)
        .payloadId(payloadId)
        .type(smsType)
        .title("{{my-title}}")
        .body("{{my-body}}")
        .archived(false)
        .build();
    var initialRecord = SmsRecordDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .senderNumber(senderNumber)
        .recipientNumber(recipientNumber)
        .entryId(entryId)
        .payloadId(payloadId)
        .type(smsType)
        .title("Hello")
        .body("world")
        .status(SmsRecordStatusType.REQUEST_ACCEPTED)
        .build();
    var sendResponse = new CspSmsResponse("test-request-id");
    var afterSentRecord = SmsRecordDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .senderNumber(senderNumber)
        .recipientNumber(recipientNumber)
        .entryId(entryId)
        .payloadId(payloadId)
        .type(smsType)
        .title("Hello")
        .body("world")
        .status(SmsRecordStatusType.REQUEST_SUBMITTED)
        .submittedAt(ZonedDateTime.now())
        .build();
    var smsApplication = SmsApplicationTestDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .senderNumber(senderNumber)
        .awsResourceName(awsResourceName)
        .applicationRegion(ApplicationRegion.KR)
        .vendorRegion(VendorRegion.KR)
        .vendorPayer(AWS_VENDOR_PAYER)
        .build();
    var recordEntry = SmsRecordEntryDetailDto.builder().entryId(entryId).build();

    when(recordService.createRecord(any(CreateSmsRecordDto.class))).thenReturn(initialRecord);
    when(awsSmsClient.sendSmsMessage(any(), any(), any(), any(), any())).thenReturn(sendResponse);
    when(recordService.updateRecordStatusAsRequestSubmitted(any(), any())).thenReturn(
        afterSentRecord);
    when(cspSmsClientFactory.getClient(any(), eq(AWS_VENDOR_PAYER), any())).thenReturn(awsSmsClient);

    // when
    var result = smsService.send(
        smsApplication,
        ApplicationRegion.EU,
        templatePayload,
        recordEntry,
        recipientNumber,
        senderNumber,
        parameters,
        MessageSizeLimitPolicy.FAILED,
        null,
        null);

    // then
    assertThat(result).isNotNull();
    assertThat(result.status()).isEqualTo(SmsRecordStatusType.REQUEST_SUBMITTED);

    ArgumentCaptor<CreateSmsRecordDto> createSmsRecordDtoCaptor = ArgumentCaptor.forClass(CreateSmsRecordDto.class);

    verify(recordService).createRecord(createSmsRecordDtoCaptor.capture());
    verify(awsSmsClient).sendSmsMessage(eq(smsApplication), any(), eq(PhoneUtils.formatToE164(recipientNumber).getRight()), any(), any());
    verify(recordService).updateRecordStatusAsRequestSubmitted(any(), any());

    assertThat(createSmsRecordDtoCaptor.getValue().recipientNumber()).isEqualTo(recipientNumber);
    assertThat(createSmsRecordDtoCaptor.getValue().countryCode()).isEqualTo(PhoneUtils.formatToE164(recipientNumber).getLeft());
  }


  @Test
  void enableAdvertisementTest_Success() {
    // given
    var productId = UUID.randomUUID();
    var advertisementSetting = AdvertisementSettingDetailDto.builder()
        .productId(productId)
        .advertisementSettingId(1234L)
        .countryCode("82")
        .sendAdvertisement(true)
        .sendAfterNight(false)
        .createdAt(ZonedDateTime.now())
        .createdBy("UNKNOWN")
        .updatedAt(ZonedDateTime.now())
        .updatedBy("UNKNOWN")
        .build();
    when(advertisementService.saveSetting(eq(productId), eq("82"), eq(true), eq(false)))
        .thenReturn(advertisementSetting);

    // when
    var actual = smsService.enableAdvertisement(productId);

    // then
    assertEquals(advertisementSetting, actual);
  }

  @Test
  void disableAdvertisementTest_Success() {
    // given
    var productId = UUID.randomUUID();
    var advertisementSetting = AdvertisementSettingDetailDto.builder()
        .productId(productId)
        .advertisementSettingId(1234L)
        .countryCode("82")
        .sendAdvertisement(false)
        .sendAfterNight(false)
        .createdAt(ZonedDateTime.now())
        .createdBy("UNKNOWN")
        .updatedAt(ZonedDateTime.now())
        .updatedBy("UNKNOWN")
        .build();
    when(templateService.checkIfTemplateExistsOfDeliveryType(
        eq(productId),
        eq(SmsDeliveryType.ADVERTISEMENT)))
        .thenReturn(false);
    when(advertisementService.saveSetting(eq(productId), eq("82"), eq(false), eq(false)))
        .thenReturn(advertisementSetting);

    // when
    var actual = smsService.disableAdvertisement(productId);

    // then
    assertEquals(advertisementSetting, actual);
  }

  @Test
  void disableAdvertisementTest_Failure_TemplateExists() {
    // given
    var productId = UUID.randomUUID();
    when(templateService.checkIfTemplateExistsOfDeliveryType(any(), any()))
        .thenReturn(true);

    // when
    // then
    assertThrows(RuntimeException.class, () -> smsService.disableAdvertisement(productId));
  }

  @Test
  void addOptOutNumberTest_Success() {
    // given
    var productId = UUID.randomUUID();
    var advertisementSettingId = 1234L;
    var optOutNumber = "08011112222";
    var optOutSetting = SmsAdvertisementOptOutSettingDetailDto.builder()
        .productId(productId)
        .advertisementSettingId(advertisementSettingId)
        .number(optOutNumber)
        .advertisementOptOutSettingId(5678L)
        .type(SmsOptOutType.EXTERNAL)
        .createdAt(ZonedDateTime.now())
        .createdBy("UNKNOWN")
        .updatedAt(ZonedDateTime.now())
        .updatedBy("UNKNOWN")
        .build();
    when(advertisementService.insertOptOutSetting(
        eq(productId),
        eq(advertisementSettingId),
        eq(SmsOptOutType.EXTERNAL),
        eq(optOutNumber)))
        .thenReturn(optOutSetting);

    // when
    var actual = smsService.addOptOutNumber(
        productId,
        advertisementSettingId,
        SmsOptOutType.EXTERNAL,
        optOutNumber);

    // then
    assertEquals(optOutSetting, actual);
  }

  @Test
  void removeOptOutNumberTest_Success() {
    // given
    var productId = UUID.randomUUID();
    var advertisementSettingId = 1234L;
    when(templateService.checkIfPayloadExistsOfDeliveryTypeAndOptOutSetting(
        eq(productId),
        eq(SmsDeliveryType.ADVERTISEMENT),
        eq(advertisementSettingId)))
        .thenReturn(false);

    // when
    smsService.removeOptOutNumber(productId, advertisementSettingId);

    // then
    verify(templateService, times(1))
        .checkIfPayloadExistsOfDeliveryTypeAndOptOutSetting(any(), any(), any());
    verify(advertisementService, times(1))
        .deleteOptOutSetting(any(), any());
  }

  @Test
  void removeOptOutNumberTest_Failure_TemplateExists() {
    var productId = UUID.randomUUID();
    var advertisementSettingId = 1234L;
    when(templateService.checkIfPayloadExistsOfDeliveryTypeAndOptOutSetting(
        eq(productId),
        eq(SmsDeliveryType.ADVERTISEMENT),
        eq(advertisementSettingId)))
        .thenReturn(true);

    // when
    // then
    assertThrows(RuntimeException.class, () -> smsService.removeOptOutNumber(productId, advertisementSettingId));
  }

  @Test
  void getOptOutNumberTest_Success() {
    var productId = UUID.randomUUID();
    var advertisementSetting = AdvertisementSettingDetailDto.builder()
        .productId(productId)
        .advertisementSettingId(1234L)
        .countryCode("82")
        .sendAdvertisement(false)
        .sendAfterNight(false)
        .optOutSettings(List.of(
            SmsAdvertisementOptOutSettingDetailDto.builder()
                .advertisementOptOutSettingId(5678L)
                .productId(productId)
                .advertisementSettingId(1234L)
                .type(SmsOptOutType.EXTERNAL)
                .number("08011112222")
                .createdAt(ZonedDateTime.now())
                .createdBy("UNKNOWN")
                .updatedAt(ZonedDateTime.now())
                .updatedBy("UNKNOWN")
                .build(),
            SmsAdvertisementOptOutSettingDetailDto.builder()
                .advertisementOptOutSettingId(9012L)
                .productId(productId)
                .advertisementSettingId(1234L)
                .type(SmsOptOutType.NHN)
                .number("08033334444")
                .createdAt(ZonedDateTime.now())
                .createdBy("UNKNOWN")
                .updatedAt(ZonedDateTime.now())
                .updatedBy("UNKNOWN")
                .build()
        ))
        .createdAt(ZonedDateTime.now())
        .createdBy("UNKNOWN")
        .updatedAt(ZonedDateTime.now())
        .updatedBy("UNKNOWN")
        .build();
    when(advertisementService.getSetting(eq(productId), eq("82"), eq(null)))
        .thenReturn(advertisementSetting);

    // when
    var actual = smsService.getAdvertisementSetting(productId, null);

    // then
    assertEquals(advertisementSetting, actual);
  }

  @Test
  void getRecordsTest_Success() {
    // given
    final var productId = UUID.randomUUID();
    final var sectors = PredefinedSector.PRIVILEGED_SECTORS;
    final var now = ZonedDateTime.now();
    final var searchOption = SmsRecordSearchOptions.builder()
        .from(now.minusDays(1))
        .to(now)
        .page(0)
        .size(10)
        .build();
    final var pageRequest = PageRequest.of(
        searchOption.page(),
        searchOption.size(),
        Sort.by(Sort.Order.desc(OrderBy.RECORDS_ORDER_BY_COLUMN)));

    final var contents = List.of(
        SmsRecordDetailDto.builder()
            .productId(productId)
            .applicationId(UUID.randomUUID())
            .senderNumber("020000000")
            .recipientNumber("01012345678")
            .optOutNumber("0800000000")
            .entryId(UUID.randomUUID())
            .payloadId(1)
            .type(SmsType.LMS)
            .deliveryType(SmsDeliveryType.ADVERTISEMENT)
            .title("Hello")
            .body("world")
            .status(SmsRecordStatusType.REQUEST_SUBMITTED)
            .build()
    );

    when(recordService.getRecords(eq(productId), eq(sectors), eq(searchOption), eq(pageRequest)))
        .thenReturn(new SliceImpl<>(contents, pageRequest, false));

    // when
    var actual = smsService.getRecords(productId, sectors, searchOption);

    // then
    assertThat(actual.getContent()).size().isEqualTo(1);
    verify(recordService).getRecords(any(), any(), any(), any());
  }

  @Test
  @DisplayName("Send MMS with override files (NHN)")
  void send_MMS_withOverrideFiles() throws Exception {
    // given
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var entryId = UUID.randomUUID();
    var senderNumber = "0212345678";
    var recipientNumber = "01011112222";
    var payloadId = 1;
    var now = ZonedDateTime.now();

    var templateAttachment = SmsPayloadAttachmentDetailDto.builder()
        .attachmentId(10).cspAttachmentId("999").cspAttachedAt(now)
        .filename("template.jpg").location("s3/template.jpg").build();
    var templatePayload = SmsTemplatePayloadDetailDto.builder()
        .productId(productId).entryId(entryId).payloadId(payloadId)
        .type(SmsType.MMS).title("title").body("body").archived(false)
        .attachments(List.of(templateAttachment)).build();
    var overrideFile = mock(org.springframework.web.multipart.MultipartFile.class);
    var s3Key = "s3/override.jpg";
    var initialRecord = SmsRecordDetailDto.builder()
        .productId(productId).applicationId(applicationId)
        .senderNumber(senderNumber).recipientNumber(recipientNumber)
        .entryId(entryId).payloadId(payloadId)
        .type(SmsType.MMS).status(SmsRecordStatusType.REQUEST_ACCEPTED).build();
    var afterSentRecord = SmsRecordDetailDto.builder()
        .productId(productId).applicationId(applicationId)
        .senderNumber(senderNumber).recipientNumber(recipientNumber)
        .entryId(entryId).payloadId(payloadId)
        .type(SmsType.MMS).status(SmsRecordStatusType.REQUEST_SUBMITTED)
        .submittedAt(now).build();
    var smsApplication = SmsApplicationTestDto.builder()
        .productId(productId).applicationId(applicationId)
        .vendorPayer(NHN_VENDOR_PAYER)
        .senderNumber(senderNumber).applicationRegion(ApplicationRegion.KR).build();
    var recordEntry = SmsRecordEntryDetailDto.builder().entryId(entryId).build();

    when(overrideFile.getOriginalFilename()).thenReturn("override.jpg");
    when(overrideFile.getInputStream()).thenReturn(new ByteArrayInputStream("img".getBytes()));
    when(nhnSmsClient.uploadAttachment(any())).thenReturn(new UploadAttachmentResponse(new UploadData(777, "override.jpg", "/path")));
    when(awsS3Client.saveObject(eq(productId), eq(overrideFile))).thenReturn(s3Key);
    when(recordService.createRecord(any(CreateSmsRecordDto.class))).thenReturn(initialRecord);
    when(nhnSmsClient.sendMmsMessage(any(), any(), any(), any(), any(), any(), any()))
        .thenReturn(new CspSmsResponse("req-id"));
    when(recordService.updateRecordStatusAsRequestSubmitted(any(), any())).thenReturn(afterSentRecord);
    when(cspSmsClientFactory.getClient(any(), eq(NHN_VENDOR_PAYER), any())).thenReturn(nhnSmsClient);
    when(cspSmsClientFactory.getClient(any(), eq(DEFAULT_CSP_PAYER))).thenReturn(nhnSmsClient);

    // when
    var result = smsService.send(
        smsApplication, ApplicationRegion.KR, templatePayload, recordEntry,
        recipientNumber, senderNumber, Map.of(), MessageSizeLimitPolicy.FAILED, null,
        List.of(overrideFile));

    // then: CSP sent with uploaded cspAttachmentId=777, not template's 999
    assertThat(result.status()).isEqualTo(SmsRecordStatusType.REQUEST_SUBMITTED);
    ArgumentCaptor<List<Integer>> captor = ArgumentCaptor.forClass(List.class);
    verify(nhnSmsClient).sendMmsMessage(any(), any(), any(), any(), any(), captor.capture(), any());
    verify(awsS3Client).saveObject(eq(productId), eq(overrideFile));
    verify(nhnSmsClient).uploadAttachment(any());
    assertThat(captor.getValue()).containsExactly(777);
  }

  @Test
  @DisplayName("Send with override files on non-MMS template")
  void send_withOverrideFiles_nonMmsTemplate() {
    // given
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var entryId = UUID.randomUUID();
    var senderNumber = "0212345678";
    var recipientNumber = "01011112222";

    var templatePayload = SmsTemplatePayloadDetailDto.builder()
        .productId(productId).entryId(entryId).payloadId(1)
        .type(SmsType.SMS).body("body").archived(false).build();
    var smsApplication = SmsApplicationTestDto.builder()
        .productId(productId).applicationId(applicationId)
        .senderNumber(senderNumber).applicationRegion(ApplicationRegion.KR).build();
    var recordEntry = SmsRecordEntryDetailDto.builder().entryId(entryId).build();
    var overrideFile = mock(org.springframework.web.multipart.MultipartFile.class);

    var thrown = catchThrowableOfType(
        () -> smsService.send(
            smsApplication, ApplicationRegion.KR, templatePayload, recordEntry,
            recipientNumber, senderNumber, Map.of(), MessageSizeLimitPolicy.FAILED, null,
            List.of(overrideFile)),
        SmsException.class);
    assertThat(thrown.getErrorType()).isEqualTo(ErrorType.SMS_ATTACHMENTS_REQUIRE_MMS_TEMPLATE_ERROR);
  }

  @Test
  @DisplayName("uploadAttachmentForSend; Success - returns transient attachment with cspId and s3Location")
  void uploadAttachmentForSend_success() throws Exception {
    // given
    var productId = UUID.randomUUID();
    var region = ApplicationRegion.KR;
    var filename = "test.jpg";
    var s3Key = "products/" + productId + "/attachments/test.jpg";
    var cspFileId = 42;

    var file = mock(org.springframework.web.multipart.MultipartFile.class);
    when(file.getOriginalFilename()).thenReturn(filename);
    when(file.getInputStream()).thenReturn(
        new java.io.ByteArrayInputStream("img-data".getBytes()));

    when(cspSmsClientFactory.getClient(region, DEFAULT_CSP_PAYER)).thenReturn(nhnSmsClient);
    when(nhnSmsClient.uploadAttachment(any(
        com.hmg.notification.backends.sms.model.nhn.UploadAttachmentRequest.class)))
        .thenReturn(new com.hmg.notification.backends.sms.model.nhn.UploadAttachmentResponse(
            new com.hmg.notification.backends.sms.model.nhn.UploadAttachmentResponse.UploadData(
                cspFileId, filename, "/path")));
    when(awsS3Client.saveObject(eq(productId), eq(file))).thenReturn(s3Key);

    // when
    var result = smsService.uploadAttachmentForSend(region, productId, file);

    // then
    assertThat(result.cspAttachmentId()).isEqualTo(String.valueOf(cspFileId));
    assertThat(result.location()).isEqualTo(s3Key);
    assertThat(result.filename()).isEqualTo(filename);
    assertThat(result.cspAttachedAt()).isNotNull();
    assertThat(result.attachmentId()).isNull();
  }
}
