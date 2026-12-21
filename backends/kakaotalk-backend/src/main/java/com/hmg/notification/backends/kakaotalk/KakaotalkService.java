package com.hmg.notification.backends.kakaotalk;

import com.hmg.notification.backends.kakaotalk.model.PhoneNumberBasedRecordIdentifierDto;
import com.hmg.notification.backends.kakaotalk.model.nhn.send.SendRawMessageRequest;
import com.hmg.notification.backends.kakaotalk.model.nhn.template.NhnTemplateDetail;
import com.hmg.notification.backends.kakaotalk.model.nhn.template.RegisterKakaotalkTemplateRequest;
import com.hmg.notification.backends.kakaotalk.model.nhn.template.TemplateCategory;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.constant.OrderBy;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.admin.model.applications.kakaotalk.KakaotalkApplicationResult;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkRecordStatusType;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkWebhookEventType;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.TemplateRegistrationStatus;
import com.hmg.notification.base.common.dto.kakaotalk.model.KakaotalkTemplateResult;
import com.hmg.notification.base.common.dto.kakaotalk.model.record.KakaotalkRecordButton;
import com.hmg.notification.base.common.dto.kakaotalk.model.record.KakaotalkRecordEntryResult;
import com.hmg.notification.base.common.dto.kakaotalk.model.record.KakaotalkRecordResult;
import com.hmg.notification.base.common.dto.kakaotalk.model.webhook.KakaotalkWebhookEndpointResult;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.KakaotalkException;
import com.hmg.notification.base.common.error.NhnCloudException;
import com.hmg.notification.base.common.record.KakaotalkRecordSearchOptions;
import com.hmg.notification.base.common.record.SingleRecordSearchOptions;
import com.hmg.notification.base.domain.kakaotalk.record.KakaotalkRecordService;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.CreateKakaotalkRecordButtonDto;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.CreateKakaotalkRecordDto;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.CreateKakaotalkRecordEntryDto;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.CreateKakaotalkRecordRepresentLinkDto;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.KakaotalkRecordExtra;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.SafeSearchRecordDto;
import com.hmg.notification.base.domain.kakaotalk.template.KakaotalkTemplateService;
import com.hmg.notification.base.domain.kakaotalk.template.model.dto.CreateKakaotalkTemplateButtonDto;
import com.hmg.notification.base.domain.kakaotalk.template.model.dto.CreateKakaotalkTemplateDto;
import com.hmg.notification.base.domain.kakaotalk.template.model.dto.CreateKakaotalkTemplateRepresentLinkDto;
import com.hmg.notification.base.domain.kakaotalk.template.model.dto.KakaotalkTemplateDetailDto;
import com.hmg.notification.base.domain.kakaotalk.template.model.dto.SafeSearchTemplateDto;
import com.hmg.notification.base.domain.kakaotalk.webhook.KakaotalkWebhookService;
import com.hmg.notification.infra.datasource.redis.aop.cache.RedisCacheable;
import com.hmg.notification.infra.datasource.redis.aop.cache.enumerate.EvictionMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.stream.Streams;
import org.hibernate.validator.constraints.URL;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

@Validated
@Service
@Slf4j
public class KakaotalkService {

  private final KakaotalkTemplateService templateService;
  private final KakaotalkRecordService recordService;
  private final KakaotalkWebhookService webhookService;
  private final NhnKtbClient nhnKtbClient;

  public KakaotalkService(
      @NonNull KakaotalkTemplateService templateService,
      @NonNull KakaotalkRecordService recordService,
      @NonNull KakaotalkWebhookService webhookService,
      @NonNull NhnKtbClient nhnKtbClient) {
    this.templateService = templateService;
    this.recordService = recordService;
    this.webhookService = webhookService;
    this.nhnKtbClient = nhnKtbClient;
  }

  private static String render(String templateText, String key, String value) {
    if (templateText == null) {
      return null;
    }
    String escapeQuoteValue = Matcher.quoteReplacement(value);
    return templateText.replaceAll("#\\{" + Pattern.quote(key) + "}", escapeQuoteValue);
  }

  public static KakaotalkTemplateResult render(
      final KakaotalkTemplateResult template,
      final Map<String, String> parameters) {

    var renderedContent = template.content();
    var renderedButtons = template.buttons();
    for (var parameter : parameters.entrySet()) {
      String key = parameter.getKey();
      String value = parameter.getValue();
      renderedContent = render(renderedContent, key, value);
      renderedButtons = Stream.ofNullable(renderedButtons)
          .flatMap(Collection::stream)
          .map(button -> {
            var linkMo = render(button.linkMo(), key, value);
            var linkPc = render(button.linkPc(), key, value);
            var schemeIos = render(button.schemeIos(), key, value);
            var schemeAndroid = render(button.schemeAndroid(), key, value);
            return button.withRenderedText(linkMo, linkPc, schemeIos, schemeAndroid);
          })
          .toList();
    }
    return template.withRenderedAttributes(renderedContent, renderedButtons);
  }

  public void registerTemplate(
      String senderKey,
      RegisterKakaotalkTemplateRequest registerTemplateRequest) {
    nhnKtbClient.registerTemplate(senderKey, registerTemplateRequest);
  }

  @RedisCacheable(
      key = /* language=SpEL */ "'templates:kakaotalk:{' + #productId + '}:' + #templateId",
      returnType = KakaotalkTemplateDetailDto.class,
      eviction = EvictionMode.REFRESH
  )
  public KakaotalkTemplateResult createTemplate(
      CreateKakaotalkTemplateDto createTemplate,
      List<CreateKakaotalkTemplateButtonDto> createTemplateButtons,
      CreateKakaotalkTemplateRepresentLinkDto createTemplateRepresentLink) {
    return templateService.create(
        createTemplate,
        createTemplateButtons,
        createTemplateRepresentLink);
  }

  public List<KakaotalkTemplateResult> getTemplates(
      final UUID productId,
      final Set<String> sectors) {
    return templateService.getTemplates(productId)
        .stream()
        .filter(template -> PredefinedSector.isApproved(template.sectors(), sectors))
        .map(KakaotalkTemplateResult.class::cast)
        .toList();
  }

  public List<TemplateCategory> getTemplateCategories() {
    return nhnKtbClient.getTemplateCategories();
  }

  @RedisCacheable(
      key = /* language=SpEL */ "'templates:kakaotalk:{' + #productId + '}:' + #templateId",
      returnType = KakaotalkTemplateDetailDto.class,
      readThrough = true
  )
  public KakaotalkTemplateResult getTemplate(
      final UUID productId,
      final Set<String> sectors,
      final UUID templateId) {
    var safeSearch = SafeSearchTemplateDto.of(productId, templateId);
    final var template = templateService.getOne(safeSearch);

    if (!PredefinedSector.isApproved(template.sectors(), sectors)) {
      throw KakaotalkException.of(
          "Failed to load kakaotalk template; safeSearch: " + safeSearch,
          ErrorType.KAKAOTALK_TEMPLATES_LOAD_ERROR);
    }

    return template;
  }

  public NhnTemplateDetail getTemplateFromVendor(
      String senderKey,
      String templateCode) {
    return nhnKtbClient.getTemplate(senderKey, templateCode);
  }

  @RedisCacheable(
      key = /* language=SpEL */ "'templates:kakaotalk:{' + #productId + '}:' + #templateId",
      eviction = EvictionMode.DROP
  )
  public void deleteTemplate(
      final UUID productId,
      final String senderKey,
      final UUID templateId) {
    var safeSearch = SafeSearchTemplateDto.of(productId, templateId);
    final var template = templateService.getOne(safeSearch);

    if (template.registrationStatus() != TemplateRegistrationStatus.REJECTED) {
      throw KakaotalkException.of(ErrorType.KAKAOTALK_TEMPLATE_INVALID_DELETABLE_STATUS.getMessage(), ErrorType.KAKAOTALK_TEMPLATE_INVALID_DELETABLE_STATUS);
    }

    nhnKtbClient.deleteTemplate(senderKey, template.templateCode());
    templateService.disableTemplate(safeSearch);
  }

  public KakaotalkRecordEntryResult createRecordEntry(
      @NonNull UUID applicationId,
      @NonNull UUID productId, @NonNull SendType sendType) {
    return recordService.createEntry(applicationId, productId, sendType);
  }

  public List<? extends KakaotalkRecordEntryResult> createRecordEntry(
      List<CreateKakaotalkRecordEntryDto> createRecordEntries) {
    return recordService.createEntry(createRecordEntries);
  }

  public KakaotalkRecordResult send(
      final UUID applicationId,
      final UUID productId,
      final String senderKey,
      final KakaotalkRecordEntryResult recordEntry,
      final String receiverNumber,
      final String billingKey,
      final UUID templateId,
      final Map<String, String> parameters,
      final Set<String> sectors) {
    var safeSearchTemplate = SafeSearchTemplateDto.of(applicationId, templateId, productId);
    var template = templateService.getOne(safeSearchTemplate);

    if (!PredefinedSector.isApproved(template.sectors(), sectors)) {
      throw KakaotalkException.of(
          "Failed to load kakaotalk template; safeSearch: " + safeSearchTemplate,
          ErrorType.KAKAOTALK_TEMPLATES_LOAD_ERROR);
    }

    var renderedTemplate = render(template, parameters);

    var createRecord = CreateKakaotalkRecordDto.from(
        recordEntry.entryId(),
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
        // NOTE 챗봇, 비즈플러그인 관련 기능 개발 시 null 파라미터 수정
        .toList();

    var createRecordRepresentLink = renderedTemplate.representLink() == null ?
        null :
        CreateKakaotalkRecordRepresentLinkDto.from(renderedTemplate.representLink());

    var insertedRecord =
        recordService.createRecord(createRecord, createRecordButtons, createRecordRepresentLink);

    return send(insertedRecord);
  }

  public KakaotalkRecordResult send(
      final KakaotalkRecordResult record
  ) {
    var safeSearch =
        SafeSearchRecordDto.of(
            record.applicationId(),
            record.entryId(),
            record.recordId());

    try {
      var sendRequest =
          SendRawMessageRequest.singleReceiver(record);
      var sendResponse = nhnKtbClient.send(sendRequest);
      sendResponse.verifySingleSendResult();
      var recordIdentifier = PhoneNumberBasedRecordIdentifierDto.builder()
          .requestId(sendResponse.requestId())
          .recipientSeq(1L)
          .build();

      return recordService.updateRecordStatusToNextSuccess(
          safeSearch,
          KakaotalkRecordStatusType.REQUEST_SUBMITTED,
          KakaotalkRecordExtra.of(recordIdentifier, null));
    } catch (KakaotalkException | NhnCloudException e) {
      log.error("[Kakaotalk failed] kakaotalk send is failed; recordId: {}", record.entryId());
      return recordService.updateRecordStatusToNextFailure(
          safeSearch,
          KakaotalkRecordStatusType.REQUEST_FAILED,
          KakaotalkRecordExtra.of(null, e.getDescription()));
    }
  }

  public Slice<KakaotalkRecordEntryResult> getRecordEntries(
      UUID applicationId,
      ZonedDateTime from,
      ZonedDateTime to,
      Integer page,
      Integer size,
      String sort) {
    var pageRequest = PageRequest.of(page, size, Sort.by(Sort.Order.desc(sort)));

    return recordService.getRecordEntryPage(applicationId, from, to, pageRequest);
  }

  public Slice<KakaotalkRecordResult> getRecords(
      UUID applicationId,
      UUID entryId,
      ZonedDateTime from,
      ZonedDateTime to,
      Integer page,
      Integer size) {
    var pageRequest = PageRequest.of(
        page,
        size,
        Sort.by(Sort.Order.desc(OrderBy.RECORDS_ORDER_BY_COLUMN)));

    return recordService.getRecordPage(applicationId, entryId, from, to, pageRequest);
  }

  public KakaotalkRecordResult getRecord(
      final Set<String> sectors,
      @NotNull final SingleRecordSearchOptions searchOption,
      final UUID productId) {
    return recordService.getRecord(searchOption, sectors, productId);
  }

  public KakaotalkRecordResult getRecord(
      UUID productId,
      UUID entryId,
      Integer recordId) {
    return recordService.getRecord(productId, entryId, recordId);
  }

  public Slice<? extends KakaotalkRecordResult> getRecords(
      UUID productId,
      Set<String> sectors,
      KakaotalkRecordSearchOptions searchOption) {
    var pageRequest = PageRequest.of(
        searchOption.page(), searchOption.size(),
        Sort.by(Sort.Order.desc(OrderBy.RECORDS_ORDER_BY_COLUMN)));

    return recordService.getRecords(productId, sectors, searchOption, pageRequest);
  }

  @RedisCacheable(
      key = /* language=SpEL */ "'templates:kakaotalk:{' + #productId + '}:' + #templateId",
      returnType = KakaotalkTemplateDetailDto.class,
      eviction = EvictionMode.DROP
  )
  public void updateTemplateRegistrationStatus(
      final UUID productId,
      final UUID templateId,
      final TemplateRegistrationStatus status,
      final String templateContent) {
    templateService.updateRegistrationStatus(productId, templateId, status, templateContent);
  }

  public KakaotalkRecordResult updateDeliveryResult(
      final String requestId,
      final Long recipientSeq,
      final String resultCode,
      final String failedReason,
      final ZonedDateTime timestamp) {
    return recordService.updateRecordDeliveredResult(requestId, recipientSeq, resultCode, failedReason, timestamp);
  }

  public KakaotalkWebhookEndpointResult registerWebhookEndpoint(
      @NotNull final UUID productId,
      @NotNull final KakaotalkWebhookEventType eventType,
      @NotNull @NotBlank @URL final String url) {
    return webhookService.register(productId, eventType, url);
  }

  public void deleteWebhookEndpoint(
      @NotNull final UUID productId,
      @NotNull final Integer endpointId) {
    webhookService.delete(productId, endpointId);
  }

  public void enableWebhookEndpoint(
      @NotNull final UUID productId,
      @NotNull final Integer endpointId) {
    webhookService.enable(productId, endpointId);
  }

  public void disableWebhookEndpoint(
      @NotNull final UUID productId,
      @NotNull final Integer endpointId) {
    webhookService.disable(productId, endpointId);
  }

  public void validateWebhookEndpoint(
      @NotNull final UUID productId,
      @NonNull final KakaotalkWebhookEventType eventType,
      @NotNull final String url) {
    webhookService.validate(productId, eventType, url);
  }

  public List<? extends KakaotalkWebhookEndpointResult> getWebhookEndpoints(
      @NotNull final UUID productId) {
    return webhookService.getAll(productId);
  }

  public void sendFeedbackWebhook(KakaotalkRecordResult record) {
    webhookService.sendFeedbackWebhook(record);
  }

  public KakaotalkRecordEntryResult getRecordEntry(UUID applicationId, UUID entryId,
      ZonedDateTime from, ZonedDateTime to) {
    return recordService.getEntry(applicationId, entryId);
  }

  public KakaotalkRecordResult sendSingleFailureMessage(
      final KakaotalkApplicationResult application,
      final KakaotalkRecordEntryResult newRecordEntry,
      final KakaotalkRecordResult originalRecord,
      final ApplicationRegion region,
      final Set<String> sectors) {
    var safeSearchTemplate = SafeSearchTemplateDto.of(
        application.applicationId(), originalRecord.templateId(), originalRecord.productId());

    var createRecord = CreateKakaotalkRecordDto.from(originalRecord);

    var createRecordButtons = Streams.of(originalRecord.buttons())
        .sorted(Comparator.comparingInt(KakaotalkRecordButton::ordering))
        .map(CreateKakaotalkRecordButtonDto::from)
        // NOTE 챗봇, 비즈플러그인 관련 기능 개발 시 null 파라미터 수정
        .toList();

    var createRecordRepresentLink = originalRecord.representLink() == null ?
        null :
        CreateKakaotalkRecordRepresentLinkDto.from(originalRecord.representLink());

    var insertedRecord =
        recordService.createRecord(createRecord, createRecordButtons, createRecordRepresentLink);

    return send(insertedRecord);
  }

  public String uploadTemplateImage(final MultipartFile multipartFile) {
    return nhnKtbClient.uploadTemplateImage(multipartFile).templateImageUrl();
  }

}
