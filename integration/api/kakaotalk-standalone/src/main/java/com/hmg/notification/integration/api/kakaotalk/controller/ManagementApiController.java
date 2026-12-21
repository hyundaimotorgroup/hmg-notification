package com.hmg.notification.integration.api.kakaotalk.controller;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE;

import com.hmg.notification.backends.kakaotalk.model.nhn.template.TemplateCategory;
import com.hmg.notification.base.common.constraints.annotation.DateTime;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.dto.admin.enumerate.ComponentType;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.KakaotalkException;
import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.IpCheck;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.kakaotalk.model.communication.record.RecordEntryPageResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.record.RecordKakaotalkRequest;
import com.hmg.notification.integration.api.kakaotalk.model.communication.record.RecordPageResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.record.RecordResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.record.RecordsKakaotalkRequest;
import com.hmg.notification.integration.api.kakaotalk.model.communication.record.RecordsSingleSliceResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.send.SendSingleRequest;
import com.hmg.notification.integration.api.kakaotalk.model.communication.send.SendSingleResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.sender.SenderResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.template.RegisterTemplateRequest;
import com.hmg.notification.integration.api.kakaotalk.model.communication.template.TemplateImageResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.template.TemplateResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.webhook.RegisterEndpointRequest;
import com.hmg.notification.integration.api.kakaotalk.model.communication.webhook.WebhookEndpointResponse;
import com.hmg.notification.integration.api.kakaotalk.service.KakaotalkApiService;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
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
@RequestMapping("/api/v1/kakaotalk")
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER)})
public class ManagementApiController {

  private final KakaotalkApiService kakaotalkApiService;

  private static final Set<String> ALLOWED_IMAGE_EXTENSIONS = Set.of("jpg", "png");

  public ManagementApiController(@NonNull KakaotalkApiService kakaotalkApiService) {
    this.kakaotalkApiService = kakaotalkApiService;
  }

  @Deprecated
  @Tag(name = "template")
  @Operation(summary = "Register kakaotalk template")
  @PutMapping(
      value = "/templates",
      consumes = APPLICATION_JSON_VALUE + ";charset=UTF-8",
      produces = APPLICATION_JSON_VALUE)
  public TemplateResponse registerTemplateDeprecated(
      @RequestBody @Valid final RegisterTemplateRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("PUT /api/v1/kakaotalk/templates; requestBinding={} body={}", requestBinding, body);
    TemplateResponse response = kakaotalkApiService.registerTemplate(
        requestBinding.applicationId(),
        requestBinding.sectors(),
        body);
    log.debug("Register template succeeded; response={}", response);
    return response;
  }

  @Tag(name = "template")
  @Operation(summary = "Register kakaotalk template")
  @PostMapping(
      value = "/templates",
      consumes = APPLICATION_JSON_VALUE + ";charset=UTF-8",
      produces = APPLICATION_JSON_VALUE)
  public TemplateResponse registerTemplate(
      @RequestBody @Valid final RegisterTemplateRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("POST /api/v1/kakaotalk/templates; requestBinding={} body={}", requestBinding, body);
    TemplateResponse response = kakaotalkApiService.registerTemplate(
        requestBinding.applicationId(),
        requestBinding.sectors(),
        body);
    log.debug("Register template succeeded; response={}", response);
    return response;
  }

  @Tag(name = "template")
  @Operation(summary = "Get template page")
  @GetMapping(value = "/templates", produces = APPLICATION_JSON_VALUE)
  public List<TemplateResponse> getTemplatePage(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {

    log.debug("GET /api/v1/kakaotalk/templates; requestBinding={}", requestBinding);
    final var response = kakaotalkApiService.getTemplates(
        requestBinding.productId(),
        requestBinding.sectors());
    log.debug("Get kakaotalk templates succeeded; {}", response);
    return response;
  }

  @Tag(name = "template")
  @Operation(summary = "Get single template detail")
  @GetMapping(value = "/templates/{templateId}", produces = APPLICATION_JSON_VALUE)
  public TemplateResponse getTemplate(
      @PathVariable("templateId")
      @NotBlank(message = "[Path variable] {templateId} must be given") final String templateId,
      @RequestAttribute("RequestBinding") RequestBinding requestBinding) {

    log.debug(
        "GET /api/v1/kakaotalk/templates/{}; requestBinding={}", templateId, requestBinding);
    TemplateResponse response = kakaotalkApiService.getTemplate(
        requestBinding.productId(),
        requestBinding.sectors(),
        templateId);
    log.debug("Get kakaotalk template detail succeeded; {}", response);
    return response;
  }

  @Tag(name = "template")
  @Operation(summary = "Get single template detail")
  @DeleteMapping(value = "/templates/{templateId}", produces = APPLICATION_JSON_VALUE)
  public void deleteTemplate(
      @PathVariable("templateId")
      @NotBlank(message = "[Path variable] {templateId} must be given") final String templateId,
      @RequestAttribute("RequestBinding") RequestBinding requestBinding) {
    log.debug(
        "DELETE /api/v1/kakaotalk/templates/{}; requestBinding={}", templateId, requestBinding);
    kakaotalkApiService.deleteTemplate(
        requestBinding.productId(),
        requestBinding.sectors(),
        templateId);
    log.debug("Delete kakaotalk template succeeded");
  }

  @Tag(name = "template")
  @Operation(summary = "Get template categoryCode")
  @GetMapping(value = "/template/categories", produces = APPLICATION_JSON_VALUE)
  public List<TemplateCategory> getTemplateCategories(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {

    log.debug("GET /api/v1/kakaotalk/template/categories; requestBinding={}", requestBinding);
    final var response = kakaotalkApiService.getTemplateCategories();
    log.debug("Get kakaotalk template categories succeeded; {}", response);

    return response;
  }

  @Tag(name = "template")
  @Operation(summary = "Upload template image and create imageUrl")
  @PostMapping(value = "/template-image", consumes = MULTIPART_FORM_DATA_VALUE, produces = APPLICATION_JSON_VALUE)
  public TemplateImageResponse uploadTemplateImage(
      @RequestPart("file") @NotNull(message = "[Request Part] {file} must be given") MultipartFile file,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug("POST /api/v1/kakaotalk/template-image; requestBinding={}", requestBinding);
    validateFileExtension(file);

    final var response = kakaotalkApiService.uploadTemplateImage(file);

    log.debug("Upload Kakaotalk template image succeeded; {}", response);

    return response;
  }

  @Tag(name = "sender")
  @Operation(summary = "Get kakaotalk sender channels")
  @GetMapping(value = "/senders", produces = APPLICATION_JSON_VALUE)
  public List<SenderResponse> getSenders(
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug("GET /api/v1/kakaotalk/senders; requestBinding={}", requestBinding);
    var response = kakaotalkApiService.getSenders(
        requestBinding.productId(),
        requestBinding.sectors(),
        requestBinding.region());

    log.debug("Get senders succeeded; {}", response);

    return response;
  }

  @Tag(name = "send")
  @Operation(summary = "Send single kakaotalk")
  @PostMapping(value = "/templates/{templateId}/single", produces = APPLICATION_JSON_VALUE)
  public SendSingleResponse sendSingle(
      @PathVariable("templateId")
      @NotBlank(message = "[Path variable] {templateId} must be given") final String templateId,
      @RequestBody @Valid SendSingleRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v1/kakaotalk/templates/{}/publish; requestBinding={} body={}",
        templateId,
        requestBinding,
        body);
    var response = kakaotalkApiService.sendSingle(
        requestBinding.productId(),
        requestBinding.applicationId(),
        requestBinding.sectors(),
        body.receiverNumber(),
        body.billingKey(),
        templateId,
        body.parameters());

    log.debug("Send single Kakaotalk alimtalk succeeded; {}", response);

    return response;
  }

  @Hidden
  @Tag(name = "send")
  @Operation(summary = "Retry failed single kakaotalk record")
  @PatchMapping(value = "/record-entries/{recordEntryId}/records/{recordId}", produces = APPLICATION_JSON_VALUE)
  public SendSingleResponse retryFailedRecord(
      @PathVariable(name = "recordEntryId") @Uuid(message = "[Path Variable] {recordEntryId} must be UUID") @NotNull(message = "[Path Variable] {recordEntryId} must be given") final String recordEntryId,
      @PathVariable(name = "recordId") @NotNull(message = "[Path Variable] {recordId} must be given") final Integer recordId,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding
  ) {
    log.debug(
        "PATCH /api/v1/kakaotalk/record-entries/{}/records/{}; requestBinding={}",
        recordEntryId,
        recordId,
        requestBinding);

    if (requestBinding.isApi()) {
      throw AdminException.of(
          "This API is only support by console",
          ErrorType.ADMIN_HMG_NOT_SUPPORTED_ERROR);
    }

    var response = kakaotalkApiService.retryFailedRecord(
        requestBinding.productId(),
        UUID.fromString(recordEntryId),
        recordId,
        requestBinding.region(),
        requestBinding.sectors()
    );

    log.debug("Retry failed record succeeded; {}", response);

    return response;
  }

  @Tag(name = "record")
  @Operation(summary = "Get records")
  @GetMapping(value = "/records", produces = APPLICATION_JSON_VALUE)
  @IpCheck
  public RecordsSingleSliceResponse getRecords(
      @Valid @NotNull final RecordsKakaotalkRequest searchRequest,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "GET /api/v1/kakaotalk/records; recordsRequest={}; requestBinding={}",
        searchRequest,
        requestBinding);

    var response = kakaotalkApiService.getRecords(
        requestBinding.productId(),
        requestBinding.sectors(),
        searchRequest);

    log.debug("Get record entry page succeeded; {}", response);

    return response;
  }

  @Tag(name = "record")
  @Operation(summary = "Get record entry page")
  @GetMapping(value = "/record-entries", produces = APPLICATION_JSON_VALUE)
  @IpCheck
  public RecordEntryPageResponse getRecordEntries(
      @RequestParam(value = "from") @DateTime(message = "[Query Parameter] {from} must be datetime") final String from,
      @RequestParam(value = "to") @DateTime(message = "[Query Parameter] {to} must be datetime") final String to,
      @RequestParam(name = "page") @NotNull(message = "[Query Parameter] {page} must be given") final Integer page,
      @RequestParam(name = "size") @NotNull(message = "[Query Parameter] {size} must be given") final Integer size,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "GET /api/v1/kakaotalk/record-entries?page={}&size={}; requestBinding={}",
        page,
        size,
        requestBinding);
    var response = kakaotalkApiService.getRecordEntryPage(
        requestBinding.applicationId(),
        requestBinding.sectors(),
        from,
        to,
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
      @RequestParam(value = "from") @DateTime(message = "[Query Parameter] {from} must be datetime") final String from,
      @RequestParam(value = "to") @DateTime(message = "[Query Parameter] {to} must be datetime") final String to,
      @RequestParam(name = "page") @NotNull(message = "[Query Parameter] {page} must be given") final Integer page,
      @RequestParam(name = "size") @NotNull(message = "[Query Parameter] {size} must be given") final Integer size,

      @PathVariable(name = "recordEntryId")
      @Uuid(message = "[Path Variable] {recordEntryId} must be UUID")
      @NotNull(message = "[Path Variable] {recordEntryId} must be given") final String recordEntryId,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "GET /api/v1/kakaotalk/record-entries/{}?from={}&to={}page={}&size={}; requestBinding={}",
        recordEntryId,
        from,
        to,
        page,
        size,
        requestBinding);
    var response = kakaotalkApiService.getRecordPage(
        requestBinding.applicationId(),
        requestBinding.sectors(),
        recordEntryId,
        from,
        to,
        page,
        size);

    log.debug("Get record page succeeded; {}", response);

    return response;
  }

  @Tag(name = "record")
  @Operation(summary = "Get record")
  @GetMapping(value = "/record", produces = APPLICATION_JSON_VALUE)
  @IpCheck
  public RecordResponse getRecord(
      @Valid @NotNull final RecordKakaotalkRequest searchRequest,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "GET /api/v1/kakaotalk/record; searchRequest={} requestBinding={}",
        searchRequest,
        requestBinding);
    var response = kakaotalkApiService.getRecord(
        requestBinding.sectors(),
        requestBinding.productId(),
        searchRequest.recordId() != null ? UUID.fromString(searchRequest.recordId()) : null,
        searchRequest.recordNumber(),
        searchRequest.from(),
        searchRequest.to());

    log.debug("Get record succeeded; {}", response);

    return response;
  }

  @Tag(name = "webhook")
  @Operation(summary = "Register webhook endpoint")
  @PostMapping(value = "/webhook/endpoints", consumes = APPLICATION_JSON_VALUE +
      ";charset=UTF-8", produces = APPLICATION_JSON_VALUE)
  public WebhookEndpointResponse registerWebhookEndpoint(
      @RequestBody @Valid @NotNull final RegisterEndpointRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v1/kakaotalk/webhook/endpoints requestBinding={} body={}",
        requestBinding,
        body);
    final var response = kakaotalkApiService.registerWebhookEndpoint(
        requestBinding.productId(),
        body.eventType(),
        body.url());

    log.debug("Register webhook endpoint succeeded; {}", response);

    return response;
  }

  @Tag(name = "webhook")
  @Operation(summary = "Get webhook endpoints")
  @GetMapping(value = "/webhook/endpoints", produces = APPLICATION_JSON_VALUE)
  public List<WebhookEndpointResponse> getWebhookEndpoints(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("GET /api/v1/kakaotalk/webhook/endpoints requestBinding={}", requestBinding);
    final var response = kakaotalkApiService.getWebhookEndpoints(requestBinding.productId());

    log.debug("Get webhook endpoints succeeded; {}", response);

    return response;
  }

  @Tag(name = "webhook")
  @Operation(summary = "Enable webhook endpoint")
  @PutMapping(value = "/webhook/endpoints/{endpointId}/enable", produces = APPLICATION_JSON_VALUE)
  public void enableWebhookEndpoint(
      @PathVariable @NotNull final Integer endpointId,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "PUT /api/v1/kakaotalk/webhook/endpoints/{}/enable requestBinding={}",
        endpointId,
        requestBinding);
    kakaotalkApiService.enableWebhookEndpoint(requestBinding.productId(), endpointId);

    log.debug("Enable webhook endpoint succeeded");
  }

  @Tag(name = "webhook")
  @Operation(summary = "Disable webhook endpoint")
  @PutMapping(value = "/webhook/endpoints/{endpointId}/disable", produces = APPLICATION_JSON_VALUE)
  public void disableWebhookEndpoint(
      @PathVariable @NotNull final Integer endpointId,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "PUT /api/v1/kakaotalk/webhook/endpoints/{}/disable requestBinding={}",
        endpointId,
        requestBinding);
    kakaotalkApiService.disableWebhookEndpoint(requestBinding.productId(), endpointId);

    log.debug("Disable webhook endpoint succeeded");
  }

  @Tag(name = "webhook")
  @Operation(summary = "Delete webhook endpoint")
  @DeleteMapping(value = "/webhook/endpoints/{endpointId}", produces = APPLICATION_JSON_VALUE)
  public void deleteWebhookEndpoint(
      @PathVariable @NotNull final Integer endpointId,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "DELETE /api/v1/kakaotalk/webhook/endpoints/{} requestBinding={}",
        endpointId,
        requestBinding);
    kakaotalkApiService.deleteWebhookEndpoint(requestBinding.productId(), endpointId);

    log.debug("Delete webhook endpoint succeeded");
  }

  @Tag(name = "webhook")
  @Operation(summary = "Validate webhook endpoint")
  @PostMapping(value = "/webhook/endpoint/validate", produces = APPLICATION_JSON_VALUE)
  public void validateWebhookEndpoint(
      @RequestBody @Valid @NotNull final RegisterEndpointRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v1/kakaotalk/webhook/endpoint/validate requestBinding={} body={}",
        requestBinding,
        body);
    kakaotalkApiService.validateWebhookEndpoint(
        requestBinding.productId(),
        body.eventType(),
        body.url());

    log.debug("Validate webhook endpoint succeeded");
  }

  private static void validateFileExtension(final MultipartFile attachment) {
    var extension = attachment.getOriginalFilename();
    if (StringUtils.isBlank(extension)) {
      extension = attachment.getName();
    }
    extension = FilenameUtils.getExtension(extension);
    if (StringUtils.isBlank(extension) ||
        ALLOWED_IMAGE_EXTENSIONS.stream().noneMatch(extension::equalsIgnoreCase)) {
      throw KakaotalkException.of(
          "Failed to validate file extension",
          ErrorType.KAKAOTALK_TEMPLATE_ATTACHMENT_INVALID_EXTENSION_ERROR);
    }
  }
}
