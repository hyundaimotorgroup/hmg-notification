package com.hmg.notification.integration.api.sms.controller;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.IMAGE_JPEG_VALUE;
import static org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE;

import com.hmg.notification.base.common.constraints.annotation.DateTime;
import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.dto.admin.enumerate.ComponentType;
import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordEntrySearchType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordEntryStatusType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.SmsException;
import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.IpCheck;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.sms.model.communication.attachment.AttachmentWithIdResponse;
import com.hmg.notification.integration.api.sms.model.communication.optout.OptOutedNumberRequest;
import com.hmg.notification.integration.api.sms.model.communication.optout.OptOutedNumberSliceResponse;
import com.hmg.notification.integration.api.sms.model.communication.record.RecordEntryPageResponse;
import com.hmg.notification.integration.api.sms.model.communication.record.RecordPageResponse;
import com.hmg.notification.integration.api.sms.model.communication.record.RecordResponse;
import com.hmg.notification.integration.api.sms.model.communication.record.RecordSmsRequest;
import com.hmg.notification.integration.api.sms.model.communication.record.RecordStatsResponse;
import com.hmg.notification.integration.api.sms.model.communication.record.RecordsSingleSliceResponse;
import com.hmg.notification.integration.api.sms.model.communication.record.RecordsSmsRequest;
import com.hmg.notification.integration.api.sms.model.communication.send.SampleExcelRequest;
import com.hmg.notification.integration.api.sms.model.communication.send.SendSingleRequest;
import com.hmg.notification.integration.api.sms.model.communication.send.SendSingleResponse;
import com.hmg.notification.integration.api.sms.model.communication.sender.SendTokenVerificationRequest;
import com.hmg.notification.integration.api.sms.model.communication.sender.SenderResponse;
import com.hmg.notification.integration.api.sms.model.communication.sender.VerifiedPhoneNumberResponse;
import com.hmg.notification.integration.api.sms.model.communication.sender.VerifyTokenVerificationRequest;
import com.hmg.notification.integration.api.sms.model.communication.template.RegisterRichTemplateRequest;
import com.hmg.notification.integration.api.sms.model.communication.template.RegisterTemplateRequest;
import com.hmg.notification.integration.api.sms.model.communication.template.TemplateResponse;
import com.hmg.notification.integration.api.sms.model.communication.template.UpdateTemplateRequest;
import com.hmg.notification.integration.api.sms.service.SmsApiService;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.util.unit.DataSize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequestMapping("/api/v1/sms")
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER)})
public class ManagementApiController {

  private final SmsApiService service;
  private static final Set<String> ALLOWED_IMAGE_EXTENSIONS = Set.of("jpeg", "jpg");
  private static final Long MAX_FILE_NAME_LENGTH = DataSize.ofBytes(45).toBytes();
  private static final Long MAX_FILE_SIZE = DataSize.ofKilobytes(300).toBytes();
  private static final Long MAX_TOTAL_FILE_SIZE = DataSize.ofKilobytes(800).toBytes();
  private static final Integer MAX_FILE_COUNT = 3;

  public ManagementApiController(@NonNull final SmsApiService smsApiService) {
    this.service = smsApiService;
  }

  @Tag(name = "sender")
  @Operation(summary = "Get sender phone numbers")
  @GetMapping(value = "/senders", produces = APPLICATION_JSON_VALUE)
  public List<SenderResponse> getSenderNumbers(
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug("GET /api/v1/sms/senders; requestBinding={}", requestBinding);
    var response = service.getSenders(
        requestBinding.productId(),
        requestBinding.region(),
        requestBinding.sectors());
    log.debug("Get senders succeeded; {}", response);
    return response;
  }

  @Tag(name = "template")
  @Operation(summary = "Register sms template with attachments")
  @PostMapping(value = "/templates/rich", consumes = MULTIPART_FORM_DATA_VALUE, produces = APPLICATION_JSON_VALUE)
  public TemplateResponse registerTemplateWithFiles(
      @RequestPart("body") @Valid final RegisterRichTemplateRequest body,
      @RequestPart(value = "files", required = false) final List<MultipartFile> files,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("POST /api/v1/sms/templates/rich; requestBinding={} body={}", requestBinding, body);

    validateFiles(files);
    final var response = service.registerTemplate(
        requestBinding.region(),
        requestBinding.productId(),
        body.name(),
        body.description(),
        requestBinding.sectors(),
        body.type(),
        body.title(),
        body.body(),
        body.deliveryType(),
        body.advertisementOptOutSettingId(),
        files);

    service.refreshTemplateCache(
        requestBinding.productId(),
        UUID.fromString(response.templateId()));
    log.debug("Register template succeeded; {}", response);

    return response;
  }

  @Tag(name = "template")
  @Operation(summary = "Register sms template")
  @PostMapping(value = "/templates", consumes = APPLICATION_JSON_VALUE +
      ";charset=UTF-8", produces = APPLICATION_JSON_VALUE)
  public TemplateResponse registerTemplate(
      @RequestBody @Valid final RegisterTemplateRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("POST /api/v1/sms/templates; requestBinding={} body={}", requestBinding, body);
    final var response = service.registerTemplate(
        requestBinding.productId(),
        body.name(),
        body.description(),
        requestBinding.sectors(),
        body.type(),
        body.title(),
        body.body(),
        body.deliveryType(),
        body.advertisementOptOutSettingId(),
        body.attachmentIds());

    service.refreshTemplateCache(
        requestBinding.productId(),
        UUID.fromString(response.templateId()));
    log.debug("Register template succeeded; {}", response);

    return response;
  }

  @Tag(name = "template")
  @Operation(summary = "Get all templates")
  @GetMapping(value = "/templates", produces = APPLICATION_JSON_VALUE)
  public List<TemplateResponse> getTemplates(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("GET /api/v1/sms/templates; requestBinding={}", requestBinding);
    final var response = service.getTemplates(requestBinding.productId(), requestBinding.sectors());

    log.debug("Get all SMS templates succeeded; {}", response);

    return response;
  }

  @Tag(name = "template")
  @Operation(summary = "Get template detail")
  @GetMapping(value = "/templates/{templateId}", produces = APPLICATION_JSON_VALUE)
  public TemplateResponse getTemplate(
      @PathVariable("templateId") @NotBlank(message = "[Path Variable] {templateId} must be given") final String templateId,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("GET /api/v1/sms/templates/{}; requestBinding={}", templateId, requestBinding);
    var response = service.getTemplate(
        requestBinding.productId(),
        requestBinding.sectors(),
        templateId);

    log.debug("Get SMS template detail succeeded; {}", response);

    return response;
  }

  @Tag(name = "template")
  @Operation(summary = "Update template")
  @PostMapping(value = "/templates/{templateId}", consumes = APPLICATION_JSON_VALUE +
      ";charset=UTF-8", produces = APPLICATION_JSON_VALUE)
  public TemplateResponse updateTemplate(
      @PathVariable("templateId") @NotBlank(message = "[Path Variable] {templateId} must be given") final String templateId,
      @RequestBody @Valid final UpdateTemplateRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v1/sms/templates/{}; requestBinding={} body={}",
        templateId,
        requestBinding,
        body);
    var response = service.updateTemplate(
        requestBinding.productId(),
        requestBinding.sectors(),
        templateId,
        body.name(),
        body.description(),
        body.type(),
        body.title(),
        body.body(),
        body.deliveryType(),
        body.advertisementOptOutSettingId(),
        body.attachmentIds());

    service.refreshTemplateCache(
        requestBinding.productId(),
        UUID.fromString(response.templateId()));
    log.debug("Update SMS template succeeded; {}", response);

    return response;
  }

  @Tag(name = "template")
  @Operation(summary = "Delete template")
  @DeleteMapping(value = "/templates")
  public void deleteTemplate(
      @RequestParam(name = "templateIds") @NotNull(message = "[Path Variable] {templateIds} must be given") final List<@Uuid(message = "[Query Parameter] Each element of {templateIds} must be UUID") String> templateIds,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "DELETE /api/v1/sms/templates?templateIds={}; requestBinding={}",
        templateIds,
        requestBinding);
    service.deleteTemplate(requestBinding.productId(), requestBinding.sectors(), templateIds);

    log.debug("Delete SMS template succeeded");
  }

  @Tag(name = "template")
  @Operation(summary = "Get template attachment image")
  @GetMapping(value = "/templates/attachments/{attachmentId}", produces = IMAGE_JPEG_VALUE)
  public ResponseEntity<Resource> getAttachment(
      @PathVariable("attachmentId") @NotNull(message = "[Path Variable] {attachmentId} must be given") final Integer attachmentId,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "GET /api/v1/sms/templates/attachments/{}; requestBinding={}",
        attachmentId,
        requestBinding);
    final var response = service.getTemplateAttachment(requestBinding.productId(), attachmentId);
    log.debug("Get MMS attachment succeeded; {}", response.getDescription());
    return ResponseEntity.ok(response);
  }

  @Tag(name = "template")
  @Operation(summary = "Upload template attachment and create attachment id")
  @PostMapping(value = "/templates/attachment", consumes = MULTIPART_FORM_DATA_VALUE, produces = APPLICATION_JSON_VALUE)
  public AttachmentWithIdResponse uploadAttachment(
      @RequestPart("file") @NotNull(message = "[Request Part] {file} must be given") MultipartFile file,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug("POST /api/v1/sms/templates/attachment; requestBinding={}", requestBinding);

    validateFiles(List.of(file));
    final var response = service.uploadTemplateAttachment(
        requestBinding.region(),
        requestBinding.productId(),
        file);

    log.debug("Upload SMS template attachment succeeded; {}", response);

    return response;
  }

  @Tag(name = "send")
  @Operation(summary = "Send single SMS")
  @PostMapping(value = "/templates/{templateId}/send", consumes = APPLICATION_JSON_VALUE +
      ";charset=UTF-8", produces = APPLICATION_JSON_VALUE)
  public SendSingleResponse sendSingle(
      @PathVariable("templateId") @NotBlank(message = "[Path Variable] {templateId} must be given") final String templateId,
      @RequestBody @Valid SendSingleRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("POST /api/v1/sms/send; requestBinding={} body={}", requestBinding, body);
    var response = service.sendSingle(
        requestBinding.applicationId(),
        requestBinding.region(),
        requestBinding.sectors(),
        body.receiverNumber(),
        body.senderNumber(),
        templateId,
        body.billingKey(),
        body.parameters(),
        body.messageSizeLimitPolicy(),
        null);

    log.debug("Send single SMS succeeded; {}", response);

    return response;
  }

  @Tag(name = "send")
  @Operation(summary = "Send single sms with attachments")
  @PostMapping(value = "/templates/{templateId}/send/attachments", produces = APPLICATION_JSON_VALUE, consumes = MULTIPART_FORM_DATA_VALUE)
  public SendSingleResponse sendSingleWithAttachments(
      @PathVariable(name = "templateId") @Uuid(message = "[Path Variable] {templateId} must be UUID")
      @NotNull(message = "[Path Variable] {templateId} must be given") final String templateId,
      @RequestPart("recipient") @Valid SendSingleRequest body,
      @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v1/sms/templates/{}/send/attachments; requestBinding={} body={}",
        templateId,
        requestBinding,
        body);

    validateFiles(attachments);

    var response = service.sendSingle(
        requestBinding.applicationId(),
        requestBinding.region(),
        requestBinding.sectors(),
        body.receiverNumber(),
        body.senderNumber(),
        templateId,
        body.billingKey(),
        body.parameters(),
        body.messageSizeLimitPolicy(),
        attachments);

    log.debug("Send single sms with attachments succeeded; {}", response);

    return response;
  }

  @Tag(name = "publish")
  @Operation(summary = "Publish single SMS", deprecated = true)
  @PostMapping(value = "/templates/{templateId}/publish", consumes = APPLICATION_JSON_VALUE +
      ";charset=UTF-8", produces = APPLICATION_JSON_VALUE)
  public SendSingleResponse publishSingle(
      @PathVariable("templateId") @NotBlank(message = "[Path Variable] {templateId} must be given") final String templateId,
      @RequestBody @Valid SendSingleRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("POST /api/v1/sms/publish; requestBinding={} body={}", requestBinding, body);
    var response = service.sendSingle(
        requestBinding.applicationId(),
        requestBinding.region(),
        requestBinding.sectors(),
        body.receiverNumber(),
        body.senderNumber(),
        templateId,
        body.billingKey(),
        body.parameters(),
        body.messageSizeLimitPolicy(),
        null);

    log.debug("Send single SMS succeeded; {}", response);

    return response;
  }

  @Hidden
  @Tag(name = "record")
  @Operation(summary = "Retry failed single sms record")
  @PatchMapping(value = "/record-entries/{recordEntryId}/records/{recordId}", produces = APPLICATION_JSON_VALUE)
  public SendSingleResponse retryFailedRecord(
      @PathVariable(name = "recordEntryId") @Uuid(message = "[Path Variable] {recordEntryId} must be UUID") @NotNull(message = "[Path Variable] {recordEntryId} must be given") final String recordEntryId,
      @PathVariable(name = "recordId") @NotNull(message = "[Path Variable] {recordId} must be given") final Integer recordId,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "PATCH /api/v1/sms/record-entries/{}/records/{}; requestBinding={}",
        recordEntryId,
        recordId,
        requestBinding);

    if (requestBinding.isApi()) {
      throw AdminException.of(
          "This API is only support by console",
          ErrorType.ADMIN_HMG_NOT_SUPPORTED_ERROR);
    }

    var response = service.retryFailedRecord(
        requestBinding.productId(),
        UUID.fromString(recordEntryId),
        recordId,
        requestBinding.region(),
        requestBinding.sectors());

    log.debug("Retry failed record succeeded; {}", response);

    return response;
  }

  @Tag(name = "record")
  @Operation(summary = "Get record page")
  @GetMapping(value = "/records", produces = APPLICATION_JSON_VALUE)
  @IpCheck
  public RecordsSingleSliceResponse getRecords(
      @Valid @NotNull final RecordsSmsRequest recordsSmsRequest,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "GET /api/v1/sms/records; recordsRequest={}; requestBinding={}",
        recordsSmsRequest,
        requestBinding);

    var response = service.getRecords(
        requestBinding.productId(),
        requestBinding.sectors(),
        recordsSmsRequest);

    log.debug("Get SMS record entry page succeeded; {}", response);

    return response;
  }

  @Tag(name = "record")
  @Operation(summary = "Get single record")
  @GetMapping(value = "/record", produces = APPLICATION_JSON_VALUE)
  @IpCheck
  public RecordResponse getRecord(
      @Valid @NotNull final RecordSmsRequest searchRequest,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "GET /api/v1/sms/record; searchRequest={} requestBinding={}",
        searchRequest,
        requestBinding);
    var response = service.getRecord(
        requestBinding.sectors(),
        requestBinding.productId(),
        searchRequest.from(),
        searchRequest.to(),
        searchRequest);

    log.debug("Get single record succeeded; {}", response);
    return response;
  }

  @Tag(name = "record")
  @Operation(summary = "Get record entry page")
  @GetMapping(value = "/record-entries", produces = APPLICATION_JSON_VALUE)
  @IpCheck
  public RecordEntryPageResponse getRecordEntryPage(
      @RequestParam(value = "from") @DateTime(message = "[Query Parameter] {from} must be datetime") String from,
      @RequestParam(value = "to") @DateTime(message = "[Query Parameter] {to} must be datetime") String to,
      @RequestParam(value = "status", required = false) @Enum(clazz = SmsRecordEntryStatusType.class, setDefaultValue = true, message = "[Query Parameter] {status} must be one of { BULK_SEND_ACCEPTED, BULK_SEND_SUBMITTING, BULK_SEND_CANCELED, BULk_SEND_STOPPED, BULK_SEND_FINISHED }") String status,
      @RequestParam(value = "searchKeyword", required = false) String searchKeyword,
      @RequestParam(value = "searchField", required = false) @Enum(clazz = SmsRecordEntrySearchType.class, setDefaultValue = true, message = "[Query Parameter] {searchField] must be one of {TEMPLATE_ID, TEMPLATE_NAME, RECORD_ID, SENDER_NUMBER") String searchField,
      @RequestParam(name = "smsTypes", required = false) List<SmsType> smsTypes,
      @RequestParam(name = "sendType", required = false) @Enum(clazz = SendType.class, setDefaultValue = true) String sendType,
      @RequestParam("page") @NotNull(message = "[Query Parameter] {page} must be given") Integer page,
      @RequestParam("size") @NotNull(message = "[Query Parameter] {size} must be given") Integer size,
//      final RecordEntrySmsRequest smsRequest,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "GET /api/v1/sms/record-entries&from={}&to={}&status={}&searchKeyword={}&searchField={}&smsTypes={}&sendType={}&page={}&size={}; requestBinding={}",
        from, to, status, searchKeyword, searchField, smsTypes, sendType, page, size, requestBinding);
    var response = requestBinding.isApi() ?
        service.getRecordEntryPageByApplicationId(
            requestBinding.applicationId(),
            requestBinding.sectors(),
            from,
            to,
            status,
            searchKeyword,
            searchField,
            smsTypes,
            sendType,
            page,
            size
        ) :
        service.getRecordEntryPageByProductId(
            requestBinding.productId(),
            requestBinding.sectors(),
            from,
            to,
            status,
            searchKeyword,
            searchField,
            smsTypes,
            sendType,
            page,
            size
        );

    log.debug("Get SMS record entry page succeeded; {}", response);

    return response;
  }

  @Tag(name = "record")
  @Operation(summary = "Get record page of an entry")
  @GetMapping(value = "/records/{recordEntryId}", produces = APPLICATION_JSON_VALUE)
  @IpCheck
  public RecordPageResponse getRecordPage(
      @PathVariable("recordEntryId") @NotBlank(message = "[Path Variable] {recordEntryId} must be given") final String recordEntryId,
      @RequestParam("from") @DateTime(message = "[Query Parameter] {from} must be datetime") final String from,
      @RequestParam("to") @DateTime(message = "[Query Parameter] {to} must be datetime") final String to,
      @RequestParam("page") @NotNull(message = "[Query Parameter] {page} must be given") final Integer page,
      @RequestParam("size") @NotNull(message = "[Query Parameter] {size} must be given") final Integer size,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "GET /api/v1/sms/records/{}?from={}&to={}&page={}&size={}; requestBinding={}",
        recordEntryId,
        from,
        to,
        page,
        size,
        requestBinding);
    if (!requestBinding.isApi() && Objects.isNull(requestBinding.applicationId())) {
      throw SmsException.of("applicationId is not valid", ErrorType.SMS_APPLICATION_ID_NOT_VALID);
    }
    var response = service.getRecords(
        requestBinding.applicationId(),
        requestBinding.sectors(),
        recordEntryId,
        from,
        to,
        page,
        size);

    log.debug("Get SMS record page succeeded; {}", response);

    return response;
  }

  @Tag(name = "record")
  @Operation(summary = "Get record status stats of an entry")
  @GetMapping(value = "/records/{recordEntryId}/stats", produces = APPLICATION_JSON_VALUE)
  @IpCheck
  public RecordStatsResponse getRecordStats(
      @PathVariable("recordEntryId") @NotBlank(message = "[Path Variable] {recordEntryId} must be given") final String recordEntryId,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("GET /api/v1/sms/records/{}/stats; requestBinding={}", recordEntryId, requestBinding);

    var response = service.getRecordStats(
        requestBinding.productId(),
        UUID.fromString(recordEntryId));

    log.debug("Get SMS record stats succeeded; {}", response);

    return response;
  }

  private static void validateFiles(final List<MultipartFile> attachments) {
    if (attachments == null) {
      return;
    }
    if (attachments.size() > MAX_FILE_COUNT) {
      throw SmsException.of(
          "Failed to validate file count",
          ErrorType.SMS_ATTACHMENTS_FILE_COUNT_EXCEEDED_ERROR);
    }
    long totalFileSize = 0;
    for (final var attachment : attachments) {
      validateFileNameLength(attachment);
      validateFileExtension(attachment);
      validateFileSize(attachment);
      totalFileSize += attachment.getSize();
    }
    if (totalFileSize > MAX_TOTAL_FILE_SIZE) {
      throw SmsException.of(
          "Failed to validate total file size",
          ErrorType.SMS_ATTACHMENTS_FILE_TOTAL_SIZE_EXCEEDED_ERROR);
    }
  }

  @Tag(name = "opt-out")
  @Operation(summary = "Get opt-out list")
  @GetMapping(value = "/opt-out/{optOutSettingId}")
  public OptOutedNumberSliceResponse getOptOutedNumbers(
      @PathVariable("optOutSettingId") @NotNull(message = "[Path Variable] {optOutSettingId} must be given") final Long optOutSettingId,
      @RequestParam(value = "number", required = false) final String optOutedNumber,
      @RequestParam("page") @NotNull(message = "[Query Parameter] {page} must be given") final Integer page,
      @RequestParam("size") @NotNull(message = "[Query Parameter] {size} must be given") final Integer size,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "GET /api/v1/sms/opt-out/{}?number={}&page={}&size={} requestBinding={}",
        optOutSettingId,
        optOutedNumber,
        page,
        size,
        requestBinding);
    final var response = service.getOptOutedNumbers(
        requestBinding.productId(),
        requestBinding.region(),
        optOutSettingId,
        optOutedNumber,
        page,
        size);

    log.debug("Get opt-outed number slice succeeded");

    return response;
  }

  @Tag(name = "opt-out")
  @Operation(summary = "Add opt-outed number")
  @PostMapping(value = "/opt-out/{optOutSettingId}")
  public void addOptOutedNumber(
      @PathVariable("optOutSettingId") @NotNull(message = "[Path Variable] {optOutSettingId} must be given") final Long optOutSettingId,
      @Valid @RequestBody final OptOutedNumberRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("POST /api/v1/sms/opt-out/{} body={} requestBinding={}",
        optOutSettingId,
        body,
        requestBinding);

    service.addOptOutedNumber(
        requestBinding.productId(),
        requestBinding.region(),
        optOutSettingId,
        body.number());

    log.debug("Add opt-outed number succeeded");
  }

  @Tag(name = "opt-out")
  @Operation(summary = "Remove opt-outed number")
  @DeleteMapping(value = "opt-out/{optOutSettingId}")
  public void removeOptOutedNumber(
      @PathVariable("optOutSettingId") @NotNull(message = "[Path Variable] {optOutSettingId} must be given") final Long optOutSettingId,
      @RequestParam(value = "number") final String optOutedNumber,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("DELETE /api/v1/sms/opt-out/{}&number={} requestBinding={}",
        optOutSettingId,
        optOutedNumber,
        requestBinding);

    service.removeOptOutedNumber(requestBinding.productId(), requestBinding.region(), optOutSettingId, optOutedNumber);

    log.debug("Remove opt-outed number succeeded");
  }

  @Tag(name = "bulk-send")
  @Operation(summary = "Download sample excel file for bulk sending")
  @PostMapping(value = "/sample-excel/download")
  public void downloadSampleExcel(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding,
      @RequestBody(required = false) final SampleExcelRequest body,
      HttpServletResponse response) {

    log.debug("POST /api/v1/sms/sample-excel/download body={} requestBinding={}",
        body,
        requestBinding);

    service.downloadSampleExcel(body, response);

    log.debug("Download sample excel succeeded");
  }

  private static void validateFileNameLength(final MultipartFile attachment) {
    String fileName = attachment.getOriginalFilename();
    if (fileName == null ||
        fileName.getBytes(StandardCharsets.UTF_8).length >= MAX_FILE_NAME_LENGTH) {
      throw SmsException.of(
          "Failed to validate file name length",
          ErrorType.SMS_ATTACHMENTS_FILE_NAME_LENGTH_EXCEEDED_ERROR);
    }
  }

  private static void validateFileExtension(final MultipartFile attachment) {
    var extension = attachment.getOriginalFilename();
    if (StringUtils.isBlank(extension)) {
      extension = attachment.getName();
    }
    extension = FilenameUtils.getExtension(extension);
    if (StringUtils.isBlank(extension) ||
        ALLOWED_IMAGE_EXTENSIONS.stream().noneMatch(extension::equalsIgnoreCase)) {
      throw SmsException.of(
          "Failed to validate file extension",
          ErrorType.SMS_ATTACHMENTS_INVALID_EXTENSION_ERROR);
    }
  }

  private static void validateFileSize(final MultipartFile attachment) {
    if (attachment.getSize() > MAX_FILE_SIZE) {
      throw SmsException.of(
          "Failed to validate file size",
          ErrorType.SMS_ATTACHMENTS_FILE_SIZE_EXCEEDED_ERROR);
    }
  }
}
