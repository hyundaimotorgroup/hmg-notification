package com.hmg.notification.backends.kakaotalk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.backends.kakaotalk.model.nhn.send.SendRawMessageResponse;
import com.hmg.notification.backends.kakaotalk.model.nhn.send.SendRawMessageResponse.SendResult;
import com.hmg.notification.backends.kakaotalk.model.nhn.template.RegisterKakaotalkTemplateRequest;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.ButtonType;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.EmphasizeType;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkRecordStatusType;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.MessageType;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.TemplateRegistrationStatus;
import com.hmg.notification.base.common.dto.kakaotalk.model.KakaotalkTemplate;
import com.hmg.notification.base.common.dto.kakaotalk.model.record.KakaotalkRecordResult;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.KakaotalkException;
import com.hmg.notification.base.common.error.NhnCloudKakaotalkErrorType;
import com.hmg.notification.base.domain.kakaotalk.record.KakaotalkRecordService;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.CreateKakaotalkRecordButtonDto;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.CreateKakaotalkRecordDto;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.CreateKakaotalkRecordRepresentLinkDto;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.KakaotalkRecordEntryDetailDto;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.KakaotalkRecordExtra;
import com.hmg.notification.base.domain.kakaotalk.template.KakaotalkTemplateService;
import com.hmg.notification.base.domain.kakaotalk.template.model.dto.CreateKakaotalkTemplateButtonDto;
import com.hmg.notification.base.domain.kakaotalk.template.model.dto.CreateKakaotalkTemplateDto;
import com.hmg.notification.base.domain.kakaotalk.template.model.dto.CreateKakaotalkTemplateRepresentLinkDto;
import com.hmg.notification.base.domain.kakaotalk.template.model.dto.KakaotalkTemplateButtonDetailDto;
import com.hmg.notification.base.domain.kakaotalk.template.model.dto.KakaotalkTemplateDetailDto;
import com.hmg.notification.base.domain.kakaotalk.template.model.dto.KakaotalkTemplateRepresentLinkDetailDto;
import com.hmg.notification.base.domain.kakaotalk.template.model.dto.SafeSearchTemplateDto;
import com.hmg.notification.base.domain.kakaotalk.webhook.KakaotalkWebhookService;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.apache.commons.lang3.stream.Streams;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class KakaotalkServiceTest {

  private final KakaotalkTemplateService templateService;
  private final KakaotalkRecordService recordService;
  private final KakaotalkWebhookService webhookService;
  private final NhnKtbClient nhnKtbClient;
  private final KakaotalkService kakaotalkService;

  public KakaotalkServiceTest() {
    templateService = mock(KakaotalkTemplateService.class);
    recordService = mock(KakaotalkRecordService.class);
    webhookService = mock(KakaotalkWebhookService.class);
    nhnKtbClient = mock(NhnKtbClient.class);
    kakaotalkService = new KakaotalkService(templateService, recordService, webhookService, nhnKtbClient);
  }

  @Test
  @DisplayName("Register Kakaotalk template with NHN Cloud KTB; Success")
  public void registerTemplateTest_Success() {
    // given
    var senderKey = "test-sender-key";
    var registerKakaotalkTemplateRequest =
        RegisterKakaotalkTemplateRequest.of(
            "test-template-code",
            "test-template-name",
            "This is test template content",
            MessageType.BA,
            EmphasizeType.NONE,
            null,
            false,
            "008002",
            null,
            null,
            "https://image.kakao.com",
            "image.jpg");

    doNothing()
        .when(nhnKtbClient)
        .registerTemplate(eq(senderKey), eq(registerKakaotalkTemplateRequest));

    // when
    kakaotalkService.registerTemplate(senderKey, registerKakaotalkTemplateRequest);

    // then
    verify(nhnKtbClient)
        .registerTemplate(eq(senderKey), eq(registerKakaotalkTemplateRequest));
  }

  @Test
  @DisplayName("Create Kakaotalk template on DB; Success")
  void createTemplateTest_Success() {
    // given
    var applicationId = UUID.randomUUID();
    var templateId = UUID.randomUUID();
    var productId = UUID.randomUUID();
    var representLinkId = UUID.randomUUID();
    var createTemplate =
        CreateKakaotalkTemplateDto.of(
            applicationId,
            productId,
            "test-template-name",
            "test-template-description",
            "test-template-code",
            "@testChannel",
            "This is test template content",
            "https://image.kakao.com",
            MessageType.BA.name(),
            EmphasizeType.NONE.name(),
            false,
            "008002");
    var createTemplateButtons =
        List.of(
            CreateKakaotalkTemplateButtonDto.of(
                1,
                ButtonType.WL.name(),
                "example",
                "https://example.com",
                "https://example.com",
                null,
                null,
                null,
                null),
            CreateKakaotalkTemplateButtonDto.of(
                2,
                ButtonType.WL.name(),
                "example",
                "https://example.com",
                "https://example.com",
                null,
                null,
                null,
                null));
    var createRepresentLink =
        CreateKakaotalkTemplateRepresentLinkDto.of(
            "test-link-mobile",
            "test-link-pc",
            "test-scheme-ios",
            "test-scheme-android");

    var representLinkEntity = createRepresentLink.toEntity();
    representLinkEntity.setId(representLinkId);
    var buttonEntities =
        createTemplateButtons.stream()
            .map(CreateKakaotalkTemplateButtonDto::toEntity)
            .peek(buttonEntity -> buttonEntity.setId(UUID.randomUUID()))
            .peek(buttonEntity -> buttonEntity.setTemplateId(templateId))
            .toList();
    var templateEntity = createTemplate.toEntity();
    templateEntity.setId(templateId);
    templateEntity.setRepresentLink(representLinkEntity);
    templateEntity.setButtons(buttonEntities);

    var templateDetailDto = templateEntity.toDetailDto();

    when(templateService.create(
        eq(createTemplate),
        eq(createTemplateButtons),
        eq(createRepresentLink)))
        .thenReturn(templateDetailDto);

    // when
    var actual =
        kakaotalkService.createTemplate(createTemplate, createTemplateButtons, createRepresentLink);

    // then
    assertThat(actual)
        .isNotNull();
    assertThat(actual.applicationId())
        .isEqualTo(applicationId);
    assertThat(actual.buttons())
        .allSatisfy(button -> assertThat(button.templateId()).isEqualTo(templateId));
    assertThat(actual.representLink().representLinkId()).isEqualTo(representLinkId);

    verify(templateService)
        .create(eq(createTemplate), eq(createTemplateButtons), eq(createRepresentLink));
  }

  @Test
  @DisplayName(value = "Get Kakaotalk template page; Success")
  public void getTemplates_Success() {
    // given
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();

    var now = ZonedDateTime.now();
    var templateResults = List.of(
        KakaotalkTemplateDetailDto.simple(
            UUID.randomUUID(),
            applicationId,
            productId,
            "test-template-name-1",
            "test-template-code-1",
            "@testChannel",
            TemplateRegistrationStatus.REQUESTED,
            now,
            now),
        KakaotalkTemplateDetailDto.simple(
            UUID.randomUUID(),
            applicationId,
            productId,
            "test-template-name-2",
            "test-template-code-2",
            "@testChannel",
            TemplateRegistrationStatus.REQUESTED,
            now,
            now));

    when(templateService.getTemplates(productId)).thenReturn(templateResults);

    // when
    var actual = kakaotalkService.getTemplates(productId, PredefinedSector.PRIVILEGED_SECTORS);

    // then
    assertThat(actual).hasSize(2);
    assertThat(actual.stream().map(KakaotalkTemplate::templateId)).doesNotHaveDuplicates();

    verify(templateService).getTemplates(productId);
  }

  @Test
  @DisplayName(value = "Get Kakaotalk template; Success")
  public void getTemplate_Success() {
    // given
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var templateId = UUID.randomUUID();
    var safeSearch = SafeSearchTemplateDto.of(productId, templateId);

    var now = ZonedDateTime.now();
    var templateResult =
        KakaotalkTemplateDetailDto.detailed(
            templateId,
            applicationId,
            productId,
            "test-template-name-2",
            "test-template-description-2",
            "test-template-code-2",
            "@testChannel",
            "This is test template content-2",
            "https://image.kakao.com",
            MessageType.BA.name(),
            EmphasizeType.NONE.name(),
            false,
            "008002",
            List.of(
                KakaotalkTemplateButtonDetailDto.of(
                    UUID.randomUUID(),
                    templateId,
                    1,
                    ButtonType.WL.name(),
                    "example",
                    "https://example.com",
                    "https://example.com",
                    null,
                    null,
                    null,
                    null,
                    ZonedDateTime.now(),
                    "UNKNOWN",
                    ZonedDateTime.now(),
                    "UNKNOWN")),
            null,
            TemplateRegistrationStatus.REQUESTED,
            PredefinedSector.PRIVILEGED_SECTORS,
            true,
            now,
            "UNKNOWN",
            now,
            "UNKNOWN");

    when(templateService.getOne(eq(safeSearch)))
        .thenReturn(templateResult);

    // when
    var actual = kakaotalkService.getTemplate(productId, PredefinedSector.PRIVILEGED_SECTORS, templateId);

    // then
    assertThat(actual.templateId()).isEqualTo(templateId);
    assertThat(actual.buttons()).size().isEqualTo(1);
    assertThat(actual.templateId()).isEqualTo(actual.buttons().get(0).templateId());

    verify(templateService)
        .getOne(eq(safeSearch));
  }

  @Test
  @DisplayName(value = "Create Kakaotalk record entry; Success")
  public void createRecordEntryTest_Success() {
    // given
    var applicationId = UUID.randomUUID();
    var productId = UUID.randomUUID();
    var sendType = SendType.SINGLE;
    var entryResult = KakaotalkRecordEntryDetailDto.of(
        UUID.randomUUID(),
        productId,
        applicationId,
        sendType,
        ZonedDateTime.now(),
        null,
        null,
        null
    );
    when(recordService.createEntry(eq(applicationId), eq(productId), eq(sendType)))
        .thenReturn(entryResult);

    // when
    var actual = kakaotalkService.createRecordEntry(applicationId, productId, sendType);

    // then
    assertThat(actual.applicationId()).isEqualTo(applicationId);
    verify(recordService).createEntry(eq(applicationId), eq(productId), eq(sendType));
  }

  @Test
  @DisplayName(value = "")
  public void sendTest_Success() {
    // given
    var entryId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var productId = UUID.randomUUID();
    var sendType = SendType.SINGLE;
    var senderKey = "test-sender-key";
    var recordEntry = KakaotalkRecordEntryDetailDto.of(
        entryId,
        productId,
        applicationId,
        sendType,
        ZonedDateTime.now(),
        null,
        null,
        null
    );
    var receiverNumber = "01012345678";
    var billingKey = "billingKey";
    var templateId = UUID.randomUUID();
    var parameters = Map.of(
        "name", "nelo",
        "address", "seoul"
    );

    var template = KakaotalkTemplateDetailDto.detailed(
        templateId,
        applicationId,
        productId,
        "test-template-name-1",
        "test-template-description-1",
        "test-template-code-1",
        "@testChannel",
        "Hello #{name} #{address}",
        "https://image.kakao.com",
        MessageType.BA.name(),
        EmphasizeType.NONE.name(),
        false,
        "008002",
        List.of(
            KakaotalkTemplateButtonDetailDto.of(
                UUID.randomUUID(),
                templateId,
                1,
                ButtonType.WL.name(),
                "테스트 링크",
                "https://myservice/#{name}",
                "https://myservice/#{name}",
                null,
                null,
                null,
                null,
                ZonedDateTime.now(),
                "UNKNOWN",
                ZonedDateTime.now(),
                "UNKNOWN")),
        KakaotalkTemplateRepresentLinkDetailDto.of(
            UUID.randomUUID(),
            "https://test-represent-link-mobile",
            "https://test-represent-link-pc",
            null,
            null,
            ZonedDateTime.now(),
            null,
            ZonedDateTime.now(),
            null),
        TemplateRegistrationStatus.REQUESTED,
        Set.of(),
        true,
        ZonedDateTime.now(),
        "UNKNOWN",
        ZonedDateTime.now(),
        "UNKNOWN");

    var renderedTemplate = KakaotalkService.render(template, parameters);

    var createRecord = CreateKakaotalkRecordDto.from(
        entryId,
        applicationId,
        productId,
        senderKey,
        receiverNumber,
        billingKey,
        renderedTemplate);
    var createRecordButtons = Streams.of(renderedTemplate.buttons())
        .map(button -> CreateKakaotalkRecordButtonDto.from(
            button,
            null,
            null,
            null,
            null,
            null,
            null)
        )
        .toList();
    var createRecordRepresentLink =
        CreateKakaotalkRecordRepresentLinkDto.from(renderedTemplate.representLink());

    var recordEntity = createRecord.toEntity();
    var buttonEntities =
        createRecordButtons.stream().map(CreateKakaotalkRecordButtonDto::toEntity).toList();
    var representLinkEntity = createRecordRepresentLink.toEntity();
    recordEntity.setButtons(buttonEntities);
    recordEntity.setRepresentLink(representLinkEntity);
    var sendResponse = new SendRawMessageResponse("testRequestId", "testGroupKey", List.of(
        new SendResult(0L, null, 0, null, null)));

    when(templateService.getOne(any()))
        .thenReturn(template);
    when(recordService.createRecord(any(), any(), any()))
        .thenReturn(recordEntity.toDetailDto());
    when(nhnKtbClient.send(any())).thenReturn(sendResponse);

    recordEntity.setStatus(KakaotalkRecordStatusType.REQUEST_SUBMITTED);
    when(recordService.updateRecordStatusToNextSuccess(any(), any(), any()))
        .thenReturn(recordEntity.toDetailDto());

    // when
    var actual = kakaotalkService.send(
        applicationId,
        productId,
        senderKey,
        recordEntry,
        receiverNumber,
        billingKey,
        templateId,
        parameters,
        PredefinedSector.PRIVILEGED_SECTORS);

    // then
    assertThat(actual.content())
        .isEqualTo("Hello nelo seoul");
    assertThat(actual.buttons()).hasSize(1);
    assertThat(actual.buttons()).allSatisfy(
        button -> {
          assertThat(button.linkMo()).isEqualTo("https://myservice/nelo");
          assertThat(button.linkPc()).isEqualTo("https://myservice/nelo");
        }
    );

    verify(templateService)
        .getOne(any());
    verify(recordService)
        .createRecord(any(), any(), any());
    verify(nhnKtbClient)
        .send(any());
  }

  @Test
  @DisplayName(value = "Send Kakaotalk message: failed")
  void sendTest_Failed() {
    // given
    final var nhnErrorType = NhnCloudKakaotalkErrorType.INVALID_TEMPLATE_STATUS;
    final var errorType = ErrorType.KAKAOTALK_TEMPLATE_INVALID_TEMPLATE_STATUS;
    var entryId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var productId = UUID.randomUUID();
    var sendType = SendType.SINGLE;
    var senderKey = "test-sender-key";
    var recordEntry = KakaotalkRecordEntryDetailDto.of(
        entryId,
        productId,
        applicationId,
        sendType,
        ZonedDateTime.now(),
        null,
        ZonedDateTime.now(),
        ZonedDateTime.now()
    );
    var receiverNumber = "01012345678";
    var billingKey = "billingKey";
    var templateId = UUID.randomUUID();
    var parameters = Map.of(
        "name", "nelo",
        "address", "seoul"
    );

    var template = KakaotalkTemplateDetailDto.detailed(
        templateId,
        applicationId,
        productId,
        "test-template-name-1",
        "test-template-description-1",
        "test-template-code-1",
        "@testChannel",
        "Hello #{name} #{address}",
        "https://image.kakao.com",
        MessageType.BA.name(),
        EmphasizeType.NONE.name(),
        false,
        "008002",
        Collections.emptyList(),
        null,
        TemplateRegistrationStatus.REQUESTED,
        PredefinedSector.PRIVILEGED_SECTORS,
        true,
        ZonedDateTime.now(),
        "UNKNOWN",
        ZonedDateTime.now(),
        "UNKNOWN");

    var renderedTemplate = KakaotalkService.render(template, parameters);

    var createRecord = CreateKakaotalkRecordDto.from(
        entryId,
        applicationId,
        productId,
        senderKey,
        receiverNumber,
        billingKey,
        renderedTemplate);

    var recordEntity = createRecord.toEntity();
    var sendResponse = new SendRawMessageResponse("testRequestId", "testGroupKey", List.of(
        new SendResult(0L, null, nhnErrorType.getResultCode(), nhnErrorType.getResultMessage(), null)));

    when(templateService.getOne(any()))
        .thenReturn(template);
    when(recordService.createRecord(any(), any(), any()))
        .thenReturn(recordEntity.toDetailDto());
    when(nhnKtbClient.send(any())).thenReturn(sendResponse);

    recordEntity.setStatus(KakaotalkRecordStatusType.REQUEST_SUBMITTED);
    recordEntity.setFailedReason(nhnErrorType.getResultMessage());
    when(recordService.updateRecordStatusToNextFailure(any(), any(), any()))
        .thenReturn(recordEntity.toDetailDto());

    // when
    KakaotalkRecordResult result = kakaotalkService.send(
        applicationId,
        productId,
        senderKey,
        recordEntry,
        receiverNumber,
        billingKey,
        templateId,
        parameters,
        PredefinedSector.PRIVILEGED_SECTORS);

    assertThat(result.failedReason()).isEqualTo(nhnErrorType.getResultMessage());

    ArgumentCaptor<KakaotalkRecordExtra> argumentCaptor = ArgumentCaptor.forClass(KakaotalkRecordExtra.class);
    // then
    verify(templateService)
        .getOne(any());
    verify(recordService)
        .createRecord(any(), any(), any());
    verify(nhnKtbClient)
        .send(any());
    verify(recordService)
        .updateRecordStatusToNextFailure(any(), any(), argumentCaptor.capture());

    assertThat(argumentCaptor.getValue().reason()).isEqualTo(errorType.getMessage());
  }

  @Test
  void test_updateDeliveryResult() {
    // given
    final var requestId = UUID.randomUUID().toString();
    final var recipientSeq = 1L;
    final var resultCode = "1000";
    final var failedReason = NhnCloudKakaotalkErrorType.getErrorType(Integer.valueOf(resultCode)).getResultMessage();
    final var timestamp = ZonedDateTime.now();

    // when
    kakaotalkService.updateDeliveryResult(requestId, recipientSeq, resultCode, failedReason, timestamp);

    // then
    verify(recordService).updateRecordDeliveredResult(requestId, recipientSeq, resultCode, failedReason, timestamp);
  }

  @Test
  @DisplayName("Delete Kakaotalk template with REJECTED status; Success")
  void deleteTemplate_Success() {
    // given
    var productId = UUID.randomUUID();
    var templateId = UUID.randomUUID();
    var senderKey = "test-sender-key";
    var templateCode = "test-template-code";
    var safeSearch = SafeSearchTemplateDto.of(productId, templateId);

    var template = KakaotalkTemplateDetailDto.simple(
        templateId,
        UUID.randomUUID(),
        productId,
        "test-template-name",
        templateCode,
        "@testChannel",
        TemplateRegistrationStatus.REJECTED,
        ZonedDateTime.now(),
        ZonedDateTime.now()
    );

    when(templateService.getOne(eq(safeSearch)))
        .thenReturn(template);
    doNothing()
        .when(nhnKtbClient)
        .deleteTemplate(eq(senderKey), eq(templateCode));
    doNothing()
        .when(templateService)
        .disableTemplate(eq(safeSearch));

    // when
    kakaotalkService.deleteTemplate(productId, senderKey, templateId);

    // then
    verify(templateService).getOne(eq(safeSearch));
    verify(nhnKtbClient).deleteTemplate(eq(senderKey), eq(templateCode));
    verify(templateService).disableTemplate(eq(safeSearch));
  }

  @Test
  @DisplayName("Delete Kakaotalk template with non-REJECTED status; Failed")
  void deleteTemplate_FailedWithInvalidStatus() {
    // given
    var productId = UUID.randomUUID();
    var templateId = UUID.randomUUID();
    var senderKey = "test-sender-key";
    var templateCode = "test-template-code";
    var safeSearch = SafeSearchTemplateDto.of(productId, templateId);

    var template = KakaotalkTemplateDetailDto.simple(
        templateId,
        UUID.randomUUID(),
        productId,
        "test-template-name",
        templateCode,
        "@testChannel",
        TemplateRegistrationStatus.APPROVED,
        ZonedDateTime.now(),
        ZonedDateTime.now()
    );

    when(templateService.getOne(eq(safeSearch)))
        .thenReturn(template);

    // when & then
    try {
      kakaotalkService.deleteTemplate(productId, senderKey, templateId);
      org.junit.jupiter.api.Assertions.fail("Expected KakaotalkException");
    } catch (KakaotalkException e) {
      assertThat(e.getErrorType())
          .isEqualTo(ErrorType.KAKAOTALK_TEMPLATE_INVALID_DELETABLE_STATUS);
    }

    verify(templateService).getOne(eq(safeSearch));
    verify(nhnKtbClient, times(0)).deleteTemplate(any(), any());
    verify(templateService, times(0)).disableTemplate(any());
  }

}