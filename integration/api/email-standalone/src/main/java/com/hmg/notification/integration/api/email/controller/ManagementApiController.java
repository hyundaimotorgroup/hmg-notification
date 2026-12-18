package com.hmg.notification.integration.api.email.controller;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE;

import com.hmg.notification.base.common.constraints.annotation.DateTime;
import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordEntrySearchType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordEntryStatusType;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.CspException;
import com.hmg.notification.base.common.error.EmailException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.IpCheck;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.email.model.communication.attachment.AttachmentWithIdResponse;
import com.hmg.notification.integration.api.email.model.communication.record.RecordEmailRequest;
import com.hmg.notification.integration.api.email.model.communication.record.RecordEntryPageResponse;
import com.hmg.notification.integration.api.email.model.communication.record.RecordPageResponse;
import com.hmg.notification.integration.api.email.model.communication.record.RecordResponse;
import com.hmg.notification.integration.api.email.model.communication.record.RecordStatsResponse;
import com.hmg.notification.integration.api.email.model.communication.record.RecordsEmailRequest;
import com.hmg.notification.integration.api.email.model.communication.record.RecordsSingleSliceResponse;
import com.hmg.notification.integration.api.email.model.communication.send.SampleExcelRequest;
import com.hmg.notification.integration.api.email.model.communication.send.SyncSendMultipleRequest;
import com.hmg.notification.integration.api.email.model.communication.send.SyncSendMultipleResponse;
import com.hmg.notification.integration.api.email.model.communication.send.SyncSendSingleRequest;
import com.hmg.notification.integration.api.email.model.communication.send.SyncSendSingleResponse;
import com.hmg.notification.integration.api.email.model.communication.sender.SenderResponse;
import com.hmg.notification.integration.api.email.model.communication.template.RegisterRichTemplateRequest;
import com.hmg.notification.integration.api.email.model.communication.template.RegisterTemplateRequest;
import com.hmg.notification.integration.api.email.model.communication.template.TemplateResponse;
import com.hmg.notification.integration.api.email.model.communication.template.UpdateTemplateRequest;
import com.hmg.notification.integration.api.email.model.communication.webhook.RegisterEndpointRequest;
import com.hmg.notification.integration.api.email.model.communication.webhook.WebhookEndpointResponse;
import com.hmg.notification.integration.api.email.service.CommunicationUtils;
import com.hmg.notification.integration.api.email.service.EmailApiService;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.ValidationException;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequestMapping("/api/v1/email")
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_SECTORS_HEADER)})
public class ManagementApiController {

  private static final Set<String> ALLOWED_FILE_EXTENSIONS = Set.of(
      "jpeg",
      "jpg",
      "png",
      "pdf",
      "doc",
      "docx",
      "xls",
      "xlsx");
  private static final Set<String> ALLOWED_IMAGE_EXTENSIONS = Set.of("jpeg", "jpg", "png", "gif");
  private final EmailApiService service;

  public ManagementApiController(@NonNull final EmailApiService emailApiService) {
    this.service = emailApiService;
  }

  @Tag(name = "sender")
  @Operation(summary = "Get sender emails and their names")
  @GetMapping(value = "/senders", produces = APPLICATION_JSON_VALUE)
  public List<SenderResponse> getSenderEmails(
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug("GET /api/v1/email/senders; requestBinding={}", requestBinding);
    var response = service.getSenders(
        requestBinding.productId(),
        requestBinding.region(),
        requestBinding.sectors());

    log.debug("Get senders succeeded; {}", response);

    return response;
  }

  @Tag(name = "template")
  @Operation(summary = "Register email template")
  @PostMapping(value = "/templates", consumes = APPLICATION_JSON_VALUE
      +
      ";charset=UTF-8", produces = APPLICATION_JSON_VALUE)
  public TemplateResponse registerTemplate(
      @RequestBody @Valid final RegisterTemplateRequest body,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding)
      throws CspException {
    log.debug("POST /api/v1/email/templates; requestBinding={} body={}", requestBinding, body);
    var response = service.registerTemplate(
        requestBinding.productId(),
        requestBinding.sectors(),
        body.name(),
        body.description(),
        body.deliveryType(),
        body.subject(),
        body.text(),
        body.html(),
        body.attachmentIds());

    log.debug("Register template succeeded; {}", response);

    return response;
  }

  @Tag(name = "template")
  @Operation(summary = "Register email template with attachments or image contents", hidden = true)
  @PostMapping(value = "/templates/rich", consumes = MULTIPART_FORM_DATA_VALUE, produces = APPLICATION_JSON_VALUE)
  public TemplateResponse registerTemplateWithFiles(
      @RequestPart("body") @Valid final RegisterRichTemplateRequest body,
      @RequestPart(value = "contents", required = false) final List<MultipartFile> contents,
      @RequestPart(value = "files", required = false) final List<MultipartFile> files,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug("POST /api/v1/email/templates/rich; requestBinding={} body={}", requestBinding, body);
    if (contents != null &&
        contents.stream().map(MultipartFile::getOriginalFilename).collect(Collectors.toSet()).size()
            != contents.size()) {
      throw EmailException.of(
          "Duplicate file name exists",
          ErrorType.EMAIL_TEMPLATE_CONTENT_NAME_DUPLICATE_ERROR);
    }
    validateFileExtension(contents, ALLOWED_IMAGE_EXTENSIONS);
    validateFileExtension(files, ALLOWED_FILE_EXTENSIONS);
    var response = service.registerTemplate(
        requestBinding.productId(),
        requestBinding.sectors(),
        body.name(),
        body.description(),
        body.deliveryType(),
        body.subject(),
        body.text(),
        body.html(),
        contents,
        files);

    log.debug("Register template succeeded; {}", response);

    return response;
  }

  @Tag(name = "template")
  @Operation(summary = "Update email template with attachments or image contents", hidden = true)
  @PutMapping(value = "/templates/rich/{templateId}?renewAllContents={renewAllContent}&renewAllAttachments={renewAllAttachments}", consumes = MULTIPART_FORM_DATA_VALUE, produces = APPLICATION_JSON_VALUE)
  public TemplateResponse updateTemplateWithFiles(
      @PathVariable("templateId") @Uuid final String templateId,
      @RequestParam(value = "renewAllContents", defaultValue = "false") final Boolean renewAllContents,
      @RequestParam(value = "renewAllAttachments", defaultValue = "false") final Boolean renewAllAttachments,
      @RequestPart("body") @Valid final RegisterRichTemplateRequest body,
      @RequestPart(value = "contents", required = false) final List<MultipartFile> contents,
      @RequestPart(value = "files", required = false) final List<MultipartFile> files,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "PUT /api/v1/email/templates/rich/{}; requestBinding={} body={}",
        templateId,
        requestBinding,
        body);
    if (contents != null &&
        contents.stream().map(MultipartFile::getOriginalFilename).collect(Collectors.toSet()).size()
            != contents.size()) {
      throw EmailException.of(
          "Duplicate file name exists",
          ErrorType.EMAIL_TEMPLATE_CONTENT_NAME_DUPLICATE_ERROR);
    }
    validateFileExtension(contents, ALLOWED_IMAGE_EXTENSIONS);
    validateFileExtension(files, ALLOWED_FILE_EXTENSIONS);
    var response = service.updateTemplate(
        requestBinding.productId(),
        requestBinding.sectors(),
        UUID.fromString(templateId),
        renewAllContents,
        renewAllAttachments,
        body.name(),
        body.description(),
        body.deliveryType(),
        body.subject(),
        body.text(),
        body.html(),
        contents,
        files);

    log.debug("Update template succeeded; {}", response);

    return response;
  }

  @Tag(name = "template")
  @Operation(summary = "Get template entries")
  @GetMapping(value = "/templates", produces = APPLICATION_JSON_VALUE)
  public List<TemplateResponse> getTemplates(
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug("GET /api/v1/email/templates; requestBinding={}", requestBinding);
    var response = service.getTemplates(requestBinding.productId(), requestBinding.sectors());

    log.debug("Get template entry page succeeded; response.size={}", response.size());

    return response;
  }

  @Tag(name = "template")
  @Operation(summary = "Get single template detail")
  @GetMapping(value = "/templates/{templateId}", produces = APPLICATION_JSON_VALUE)
  public TemplateResponse getTemplate(
      @PathVariable("templateId") @Uuid(message = "[Path Variable] {templateId} must be UUID") @NotNull(message = "[Path Variable] {templateId} must be given") final String templateId,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug("GET /api/v1/email/templates/{}; requestBinding={}", templateId, requestBinding);
    var response = service.getTemplate(
        requestBinding.productId(),
        requestBinding.sectors(),
        templateId);

    log.debug("Get template detail succeeded; {}", response);

    return response;
  }

  @Tag(name = "template-attachments")
  @Operation(summary = "Upload template attachment and create attachment id", hidden = true)
  @PostMapping(value = "/template-attachment", consumes = MULTIPART_FORM_DATA_VALUE, produces = APPLICATION_JSON_VALUE)
  public AttachmentWithIdResponse uploadAttachment(
      @RequestPart("file") @NotNull(message = "[Request Part] {file} must be given") MultipartFile file,
      @RequestAttribute("RequestBinding") @NotNull RequestBinding requestBinding) {
    log.debug("POST /api/v1/email/template-attachments; requestBinding={}", requestBinding);

    validateFileExtension(List.of(file), ALLOWED_FILE_EXTENSIONS);
    var response = service.uploadTemplateAttachment(requestBinding.productId(), file);

    log.debug("Upload template attachment succeeded; {}", response);

    return response;
  }

  @Tag(name = "template")
  @Operation(summary = "Update template")
  @PutMapping(value = "/templates/{templateId}", produces = APPLICATION_JSON_VALUE, consumes =
      APPLICATION_JSON_VALUE + ";charset=UTF-8")
  public TemplateResponse updateTemplate(
      @PathVariable(name = "templateId") @Uuid(message = "[Path Variable] {templateId} must be UUID") @NotNull(message = "[Path Variable] {templateId} must be given") final String templateId,
      @RequestBody @Valid UpdateTemplateRequest body,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "PUT /api/v1/email/templates/{}; requestBinding={} body={}",
        templateId,
        requestBinding,
        body);
    var response = service.updateTemplate(
        requestBinding.productId(),
        requestBinding.sectors(),
        templateId,
        body.name(),
        body.description(),
        body.deliveryType(),
        body.subject(),
        body.text(),
        body.html(),
        body.attachmentIds());

    log.debug("Update template succeeded; {}", response);

    return response;
  }

  @Tag(name = "template")
  @Operation(summary = "Delete template")
  @DeleteMapping("/templates")
  public void deleteTemplate(
      @RequestParam(name = "templateIds") @NotNull(message = "[Path Variable] {templateIds} must be given") final List<@Uuid(message = "[Query Parameter] Each element of {templateIds} must be UUID") String> templateIds,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "DELETE /api/v1/email/templates?templateIds={}; requestBinding={}",
        templateIds,
        requestBinding);
    service.deleteTemplate(requestBinding.productId(), requestBinding.sectors(), templateIds);

    log.debug("Delete template succeeded");
  }

  @Tag(name = "send")
  @Operation(summary = "Send single email")
  @PostMapping(value = "/templates/{templateId}/send", produces = APPLICATION_JSON_VALUE, consumes =
      APPLICATION_JSON_VALUE + ";charset=UTF-8")
  public SyncSendSingleResponse sendSingle(
      @PathVariable(name = "templateId") @Uuid(message = "[Path Variable] {templateId} must be UUID") @NotNull(message = "[Path Variable] {templateId} must be given") final String templateId,
      @RequestBody @Valid final SyncSendSingleRequest body,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v1/email/templates/{}/send; requestBinding={} body={}",
        templateId,
        requestBinding,
        body);
    var response = service.sendSingle(
        requestBinding.productId(),
        requestBinding.applicationId(),
        requestBinding.sectors(),
        templateId,
        CommunicationUtils.toDto(body));

    log.debug("Send single email succeeded; {}", response);

    return response;
  }

  @Tag(name = "send")
  @Operation(summary = "Send single email with attachments")
  @PostMapping(value = "/templates/{templateId}/send/attachments", produces = APPLICATION_JSON_VALUE, consumes = MULTIPART_FORM_DATA_VALUE)
  public SyncSendSingleResponse sendSingleWithAttachments(
      @PathVariable(name = "templateId") @Uuid(message = "[Path Variable] {templateId} must be UUID") @NotNull(message = "[Path Variable] {templateId} must be given") final String templateId,
      @RequestPart("recipient") @Valid SyncSendSingleRequest body,
      @RequestPart(value = "contents", required = false) List<MultipartFile> contents,
      @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v1/email/templates/{}/send/attachments; requestBinding={} body={}",
        templateId,
        requestBinding,
        body);
    if (CollectionUtils.isNotEmpty(contents)) {
      for (var content : contents) {
        final var type = content.getContentType();
        if (!MediaType.IMAGE_JPEG_VALUE.equalsIgnoreCase(type)
            && !MediaType.IMAGE_PNG_VALUE.equalsIgnoreCase(type)
            && !MediaType.IMAGE_GIF_VALUE.equalsIgnoreCase(type)) {
          throw new ValidationException(
              "[Multipart Field] Content-Type of {contents} is one of ( image/jpeg, image/png, image/gif )");
        }
      }
    }

    var response = service.sendSingle(
        requestBinding.productId(),
        requestBinding.applicationId(),
        requestBinding.sectors(),
        templateId,
        CommunicationUtils.toDto(body),
        contents,
        attachments);

    log.debug("Send single email with attachments succeeded; {}", response);

    return response;
  }

  @Deprecated
  @Tag(name = "send")
  @Operation(summary = "Send multiple email", deprecated = true)
  @PostMapping(value = "/templates/{templateId}/send/multiple", produces = APPLICATION_JSON_VALUE, consumes =
      APPLICATION_JSON_VALUE + ";charset=UTF-8")
  public SyncSendMultipleResponse sendMultiple(
      @PathVariable(name = "templateId") @Uuid(message = "[Path Variable] {templateId} must be UUID") @NotNull(message = "[Path Variable] {templateId} must be given") final String templateId,
      @RequestBody @Valid @Size(message = "[Request Body] number of recipients must be between 1 to 100", min = 1, max = 100) List<@NotNull(message = "[Request Body] element of body must be given") SyncSendMultipleRequest> body,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v1/email/templates/{}/send/multiple; requestBinding={} body={}",
        templateId,
        requestBinding,
        body);
    var response = service.sendMultiple(
        requestBinding.productId(),
        requestBinding.applicationId(),
        requestBinding.sectors(),
        templateId,
        CommunicationUtils.toDto(body));

    log.debug("Send multiple email succeeded; {}", response);

    return response;
  }

  @Tag(name = "record")
  @Operation(summary = "Get record entry page")
  @GetMapping(value = "/record-entries", produces = APPLICATION_JSON_VALUE)
  @IpCheck
  public RecordEntryPageResponse getRecordEntries(
      @RequestParam(name = "from") @DateTime(message = "[Query Parameter] {from} must be datetime") final String from,
      @RequestParam(name = "to") @DateTime(message = "[Query Parameter] {to} must be datetime") final String to,
      @RequestParam(value = "status", required = false) @Enum(clazz = EmailRecordEntryStatusType.class, setDefaultValue = true, message = "[Query Parameter] {status} must be one of { BULK_SEND_ACCEPTED, BULK_SEND_SUBMITTING, BULK_SEND_CANCELED, BULk_SEND_STOPPED, BULK_SEND_FINISHED }") String status,
      @RequestParam(name = "searchKeyword", required = false) String searchKeyword,
      @RequestParam(name = "searchField", required = false) @Enum(clazz = EmailRecordEntrySearchType.class, setDefaultValue = true, message = "[Query Parameter] {searchField} must be onf of {TEMPLATE_ID, TEMPLATE_NAME, RECORD_ID, FROM_EMAIL}") String searchField,
      @RequestParam(name = "sendType", required = false) @Enum(clazz = SendType.class, setDefaultValue = true) String sendType,
      @RequestParam(name = "page") @NotNull(message = "[Query Parameter] {page} must be given") final Integer page,
      @RequestParam(name = "size") @NotNull(message = "[Query Parameter] {size} must be given") final Integer size,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "GET /api/v1/email/record-entries?page={}&size={}&from={}&to={}&status={}&searchKeyword={}&searchField={}&sendType={}; requestBinding={}",
        page,
        size,
        requestBinding);
    var response = requestBinding.isApi() ?
        service.getRecordEntryPageByApplicationId(
            requestBinding.applicationId(),
            requestBinding.sectors(),
            from,
            to,
            status,
            searchKeyword,
            searchField,
            sendType,
            page,
            size) :
        service.getRecordEntryPageByProductId(
            requestBinding.productId(),
            requestBinding.sectors(),
            from,
            to,
            status,
            searchKeyword,
            searchField,
            sendType,
            page,
            size);

    log.debug("Get record entry page succeeded; {}", response);

    return response;
  }

  @Tag(name = "record")
  @Operation(summary = "Get record page")
  @GetMapping(value = "/record-entries/{recordEntryId}", produces = APPLICATION_JSON_VALUE)
  @IpCheck
  public RecordPageResponse getRecords(
      @RequestParam(name = "page") @NotNull(message = "[Query Parameter] {page} must be given") final Integer page,
      @RequestParam(name = "size") @NotNull(message = "[Query Parameter] {size} must be given") final Integer size,
      @RequestParam(name = "from") @DateTime(message = "[Query Parameter] {from} must be datetime") final String from,
      @RequestParam(name = "to") @DateTime(message = "[Query Parameter] {to} must be datetime") final String to,
      @RequestParam(name = "bulkRecordNumber", required = false) final Long bulkRecordNumber,
      @PathVariable(name = "recordEntryId") @Uuid(message = "[Path Variable] {recordEntryId} must be UUID") @NotNull(message = "[Path Variable] {recordEntryId} must be given") final String recordEntryId,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "GET /api/v1/email/record-entries/{}?page={}&size={};bulkRecordNumber={} requestBinding={}",
        recordEntryId,
        page,
        size,
        bulkRecordNumber,
        requestBinding);

    if (!requestBinding.isApi() && Objects.isNull(requestBinding.applicationId())) {
      throw EmailException.of(
          "applicationId is not valid",
          ErrorType.EMAIL_APPLICATION_ID_NOT_VALID);
    }
    var response = service.getRecords(
        requestBinding.applicationId(),
        requestBinding.sectors(),
        recordEntryId,
        bulkRecordNumber,
        from,
        to,
        page,
        size);

    log.debug("Get record page succeeded; {}", response);

    return response;
  }

  @Tag(name = "record")
  @Operation(summary = "Get records")
  @GetMapping(value = "/records", produces = APPLICATION_JSON_VALUE)
  @IpCheck
  public RecordsSingleSliceResponse getRecords(
      @Valid @NotNull final RecordsEmailRequest searchRequest,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "GET /api/v1/email/records; searchRequest={} requestBinding={}",
        searchRequest,
        requestBinding);
    var response = service.getRecords(
        requestBinding.productId(),
        requestBinding.sectors(),
        searchRequest.from(),
        searchRequest.to(),
        searchRequest);

    log.debug("Get record page succeeded; {}", response);

    return response;
  }

  @Tag(name = "record")
  @Operation(summary = "Get single record")
  @GetMapping(value = "/record", produces = APPLICATION_JSON_VALUE)
  @IpCheck
  public RecordResponse getRecord(
      @Valid @NotNull final RecordEmailRequest searchRequest,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "GET /api/v1/email/record; searchRequest={} requestBinding={}",
        searchRequest,
        requestBinding);
    var response = service.getRecord(requestBinding.sectors(), requestBinding.productId(), searchRequest.from(), searchRequest.to(), searchRequest);

    log.debug("Get single record succeeded; {}", response);
    return response;
  }

  @Hidden
  @Tag(name = "record")
  @Operation(summary = "Retry failed record")
  @PatchMapping(value = "/record-entries/{recordEntryId}/records/{recordId}", produces = APPLICATION_JSON_VALUE)
  public SyncSendSingleResponse retryFailedRecord(
      @PathVariable(name = "recordEntryId") @Uuid(message = "[Path Variable] {recordEntryId} must be UUID") @NotNull(message = "[Path Variable] {recordEntryId} must be given") final String recordEntryId,
      @PathVariable(name = "recordId") @NotNull(message = "[Path Variable] {recordId} must be given") final Integer recordId,
      @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "PATCH /api/v1/email/record-entries/{}/records/{}; requestBinding={}",
        recordEntryId,
        recordId,
        requestBinding);

    if (requestBinding.isApi()) {
      throw AdminException.of("This API is only support by console",
          ErrorType.ADMIN_HMG_NOT_SUPPORTED_ERROR);
    }

    var response = service.retryFailedRecord(
        requestBinding.productId(),
        UUID.fromString(recordEntryId),
        recordId,
        requestBinding.sectors(),
        attachments);

    log.debug("Retry failed record succeeded; {}", response);

    return response;
  }

  @Tag(name = "record")
  @Operation(summary = "Retry failed records")
  @PatchMapping(value = "/record-entries/{recordEntryId}", produces = APPLICATION_JSON_VALUE)
  public SyncSendMultipleResponse retryFailedRecords(
      @PathVariable(name = "recordEntryId") @Uuid(message = "[Path Variable] {recordEntryId} must be UUID") @NotNull(message = "[Path Variable] {recordEntryId} must be given") final String recordEntryId,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "PATCH /api/v1/email/record-entries/{}; requestBinding={}",
        recordEntryId,
        requestBinding);

    var response = service.retryFailedRecords(
        requestBinding.applicationId(),
        requestBinding.sectors(),
        recordEntryId);

    log.debug("Retry failed records succeeded; {}", response);

    return response;
  }

  @Tag(name = "record")
  @Operation(summary = "Retry request-submitted records")
  @PatchMapping(value = "/record-entries/{recordEntryId}/retry-unchecked", produces = APPLICATION_JSON_VALUE)
  public SyncSendMultipleResponse retryUncheckedRecords(
      @PathVariable(name = "recordEntryId") @Uuid(message = "[Path Variable] {recordEntryId} must be UUID") @NotNull(message = "[Path Variable] {recordEntryId} must be given") final String recordEntryId,
      @Valid @NotNull final RecordsEmailRequest searchRequest,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "PATCH /api/v1/email/record-entries/{}/retry-unchecked; searchRequest={} requestBinding={}",
        recordEntryId,
        searchRequest,
        requestBinding);

    var response = service.sendRetryWithSameMessageId(
        requestBinding.productId(),
        requestBinding.applicationId(),
        recordEntryId,
        searchRequest.from(),
        searchRequest.to(),
        searchRequest.page(),
        searchRequest.size());

    log.debug("Retry failed records succeeded; {}", response);

    return response;
  }

  @Tag(name = "record")
  @Operation(summary = "Retry failed record with attachment", description = "hmg-Notification is not storing attachments uploaded via POST /templates/{templateId}/send/attachments API so the attachments should also be uploaded when retrying email")
  @PatchMapping(value = "/record-entries/{recordEntryId}/attachments", produces = APPLICATION_JSON_VALUE)
  public SyncSendMultipleResponse retryFailedRecordWithAttachments(
      @PathVariable(name = "recordEntryId") @Uuid(message = "[Path Variable] {recordEntryId} must be UUID") @NotNull(message = "[Path Variable] {recordEntryId} must be given") final String recordEntryId,
      @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "PATCH /api/v1/email/record-entries/{}/attachments; requestBinding={}",
        recordEntryId,
        requestBinding);

    validateFileExtension(attachments, ALLOWED_FILE_EXTENSIONS);

    final var response = service.retryFailedRecords(
        requestBinding.applicationId(),
        requestBinding.sectors(),
        recordEntryId,
        attachments);

    log.debug("Retry failed records succeeded; {}", response);

    return response;
  }

  @Tag(name = "record")
  @Operation(summary = "Get record status stats of an entry")
  @GetMapping(value = "/records/{recordEntryId}/stats", produces = APPLICATION_JSON_VALUE)
  @IpCheck
  public RecordStatsResponse getRecordStats(
      @PathVariable("recordEntryId") @NotBlank(message = "[Path Variable] {recordEntryId} must be given") final String recordEntryId,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding
  ) {
    log.debug("GET /api/v1/email/records/{}/stats; requestBinding: {}", recordEntryId, requestBinding);

    var response = service.getRecordStats(requestBinding.productId(), UUID.fromString(recordEntryId));

    log.debug("Get Email record stats succeeded; {}");
    return response;
  }

  @Tag(name = "webhook")
  @Operation(summary = "Register webhook endpoint")
  @PostMapping(value = "/webhook/endpoints", consumes = APPLICATION_JSON_VALUE
      +
      ";charset=UTF-8", produces = APPLICATION_JSON_VALUE)
  public WebhookEndpointResponse registerWebhookEndpoint(
      @RequestBody @Valid @NotNull final RegisterEndpointRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v1/email/webhook/endpoints requestBinding={} body={}",
        requestBinding,
        body);
    final var response = service.registerWebhookEndpoint(requestBinding.productId(), body.eventType(), body.url());

    log.debug("Register webhook endpoint succeeded; {}", response);

    return response;
  }

  @Tag(name = "webhook")
  @Operation(summary = "Get webhook endpoints")
  @GetMapping(value = "/webhook/endpoints", produces = APPLICATION_JSON_VALUE)
  public List<WebhookEndpointResponse> getWebhookEndpoints(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("GET /api/v1/email/webhook/endpoints requestBinding={}", requestBinding);
    final var response = service.getWebhookEndpoints(requestBinding.productId());

    log.debug("Get webhook endpoints succeeded; {}", response);

    return response;
  }

  @Tag(name = "webhook")
  @Operation(summary = "Delete webhook endpoints")
  @DeleteMapping(value = "/webhook/endpoints/{endpointId}", produces = APPLICATION_JSON_VALUE)
  public void deleteWebhookEndpoint(
      @PathVariable("endpointId") final Integer endpointId,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "DELETE /api/v1/email/webhook/endpoints/{} requestBinding={}",
        endpointId,
        requestBinding);
    service.deleteWebhookEndpoint(requestBinding.productId(), endpointId);

    log.debug("Delete webhook endpoint succeeded");
  }

  @Tag(name = "webhook")
  @Operation(summary = "Enable webhook endpoint")
  @PutMapping(value = "/webhook/endpoints/{endpointId}/enable", produces = APPLICATION_JSON_VALUE)
  public void enableWebhookEndpoint(
      @PathVariable @NotNull final Integer endpointId,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "PUT /api/v1/email/webhook/endpoints/{}/enable requestBinding={}",
        endpointId,
        requestBinding);
    service.enableWebhookEndpoint(requestBinding.productId(), endpointId);

    log.debug("Enable webhook endpoint succeeded");
  }

  @Tag(name = "webhook")
  @Operation(summary = "Disable webhook endpoint")
  @PutMapping(value = "/webhook/endpoints/{endpointId}/disable", produces = APPLICATION_JSON_VALUE)
  public void disableWebhookEndpoint(
      @PathVariable @NotNull final Integer endpointId,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "PUT /api/v1/email/webhook/endpoints/{}/disable requestBinding={}",
        endpointId,
        requestBinding);
    service.disableWebhookEndpoint(requestBinding.productId(), endpointId);

    log.debug("Disable webhook endpoint succeeded");
  }

  @Tag(name = "webhook")
  @Operation(summary = "Validate webhook endpoint")
  @PostMapping(value = "/webhook/endpoint/validate", produces = APPLICATION_JSON_VALUE)
  public void validateWebhookEndpoint(
      @RequestBody @Valid @NotNull final RegisterEndpointRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v1/email/webhook/endpoint/validate requestBinding={} body={}",
        requestBinding,
        body);
    service.validateWebhookEndpoint(requestBinding.productId(), body.eventType(), body.url());

    log.debug("Validate webhook endpoint succeeded");
  }

  @Tag(name = "bulk-send")
  @Operation(summary = "Download sample excel file for bulk sending")
  @PostMapping(value = "/sample-excel/download")
  public void downloadSampleExcel(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding,
      @RequestBody(required = false) final SampleExcelRequest body,
      final HttpServletResponse response
  ) {
    log.debug("POST /api/v1/email/sample-excel/download body={} requestBinding={}", body, requestBinding);

    service.downloadSampleExcel(body, response);

    log.debug("Download sample excel succeeded");
  }

  private static void validateFileExtension(
      final List<MultipartFile> attachments,
      final Set<String> extensions) {
    if (attachments == null) {
      return;
    }
    for (final var attachment : attachments) {
      var extension = attachment.getOriginalFilename();
      if (StringUtils.isBlank(extension)) {
        extension = attachment.getName();
      }
      extension = FilenameUtils.getExtension(extension);
      if (StringUtils.isBlank(extension) || !extensions.contains(extension)) {
        throw EmailException.of(
            "Failed to validate file extension",
            ErrorType.EMAIL_ATTACHMENTS_INVALID_EXTENSION_ERROR);
      }
    }
  }
}
