package com.hmg.notification.integration.api.push.controller;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import com.hmg.notification.base.common.constraints.annotation.DateTime;
import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.push.enumerate.PushRecordEntryStatusType;
import com.hmg.notification.base.common.error.CspException;
import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.IpCheck;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.push.model.communication.device.CreateMappingRequest;
import com.hmg.notification.integration.api.push.model.communication.device.DevicePageResponse;
import com.hmg.notification.integration.api.push.model.communication.device.DeviceResponse;
import com.hmg.notification.integration.api.push.model.communication.device.GetDevicesRequest;
import com.hmg.notification.integration.api.push.model.communication.device.RegisterDeviceRequest;
import com.hmg.notification.integration.api.push.model.communication.record.RecordEntryPageResponse;
import com.hmg.notification.integration.api.push.model.communication.record.RecordPageResponse;
import com.hmg.notification.integration.api.push.model.communication.record.RecordPushRequest;
import com.hmg.notification.integration.api.push.model.communication.record.RecordSingleSliceResponse;
import com.hmg.notification.integration.api.push.model.communication.record.RecordStatsResponse;
import com.hmg.notification.integration.api.push.model.communication.record.SampleExcelRequest;
import com.hmg.notification.integration.api.push.model.communication.sender.SenderResponse;
import com.hmg.notification.integration.api.push.model.communication.template.RegisterTemplateRequest;
import com.hmg.notification.integration.api.push.model.communication.template.TemplateEntriesResponse;
import com.hmg.notification.integration.api.push.model.communication.template.TemplateEntryResponse;
import com.hmg.notification.integration.api.push.model.communication.template.TemplatePayloadResponse;
import com.hmg.notification.integration.api.push.model.communication.template.TemplateSearchRequest;
import com.hmg.notification.integration.api.push.model.communication.template.TemplateWithPayloadResponse;
import com.hmg.notification.integration.api.push.model.communication.template.UpdateRichTemplateRequest;
import com.hmg.notification.integration.api.push.model.communication.template.UpdateTemplateMetaRequest;
import com.hmg.notification.integration.api.push.model.communication.template.UpdateTemplatePayloadRequest;
import com.hmg.notification.integration.api.push.model.communication.template.UpdateTokenRequest;
import com.hmg.notification.integration.api.push.service.PushApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.Length;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/push")
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER)})
public class ManagementApiController {

  private final PushApiService pushApiService;

  public ManagementApiController(@NonNull final PushApiService pushApiService) {
    this.pushApiService = pushApiService;
  }

  @Tag(name = "sender")
  @Operation(summary = "Get sender push applications and their name")
  @GetMapping(value = "/senders", produces = APPLICATION_JSON_VALUE)
  public List<SenderResponse> getSender(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("GET /api/v1/push/senders; requestBinding={}", requestBinding);
    var response = pushApiService.getSenders(
        requestBinding.productId(),
        requestBinding.region(),
        requestBinding.sectors()
    );

    log.debug("Get senders succeeded; {}", response);

    return response;
  }

  @Tag(name = "device")
  @Operation(summary = "Register device", description =
      "Original deviceId will be returned and nothing's changed "
          + "if given push token is previously defined.")
  @PostMapping(value = "/devices", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
  public DeviceResponse registerDevice(
      @RequestBody @Valid final RegisterDeviceRequest body,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding)
      throws CspException {
    log.debug("PUT /api/v1/push/devices; requestBinding={} body={}", requestBinding, body);
    var response = pushApiService.registerPushToken(
        requestBinding.applicationId(),
        requestBinding.sectors(),
        body.aliases(),
        body.token(),
        body.platform(),
        body.pushCredential(),
        body.locale(),
        body.deviceUuid(),
        body.os(),
        body.osVersion(),
        body.appVersion());

    log.debug("Registration succeeded; {}", response);

    return response;
  }

  @Tag(name = "device")
  @Operation(summary = "Update device information", description =
      "Only alias, locale, osVersion, appVersion are allowed to be updated. "
          + "Undefined field will not be updated.")
  @PostMapping(value = "/devices/{deviceId}", produces = APPLICATION_JSON_VALUE, consumes = APPLICATION_JSON_VALUE)
  public DeviceResponse updateDevice(
      @PathVariable("deviceId") @Uuid(message = "[Path Variable] {deviceId} must be UUID") @NotNull(message = "[Path Variable] {deviceId} must be given") final String deviceId,
      @RequestBody @Valid final UpdateTokenRequest body,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v1/push/devices/{}; requestBinding={} body={}",
        deviceId,
        requestBinding,
        body);
    var response = pushApiService.updateDevice(
        requestBinding.applicationId(),
        requestBinding.sectors(),
        deviceId,
        body.locale(),
        body.osVersion(),
        body.appVersion());

    log.debug("Updating device succeeded; {}", response);

    return response;
  }

  @Tag(name = "device")
  @Operation(summary = "Delete device")
  @DeleteMapping(value = "/devices/{deviceId}", produces = APPLICATION_JSON_VALUE)
  public void deleteDevice(
      @PathVariable("deviceId") @Uuid(message = "[Path Variable] {deviceId} must be UUID") @NotNull(message = "[Path Variable] {deviceId} must be given") final String deviceId,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding)
      throws CspException {
    log.debug("DELETE /api/v1/push/devices/{}; requestBinding={}", deviceId, requestBinding);
    pushApiService.deleteDeviceId(
        requestBinding.applicationId(),
        requestBinding.sectors(),
        deviceId);

    log.debug("Device deletion succeeded; {}", deviceId);
  }

  @Tag(name = "device")
  @Operation(summary = "Get device page")
  @GetMapping(value = "/devices", produces = APPLICATION_JSON_VALUE)
  public DevicePageResponse getDevicePage(
      @Valid @NotNull final GetDevicesRequest searchRequest,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    final var applicationId = requestBinding.applicationId();
    return pushApiService.getDevices(applicationId, searchRequest);
  }

  @Tag(name = "device")
  @Operation(summary = "Get device detail")
  @GetMapping(value = "/devices/{deviceId}", produces = APPLICATION_JSON_VALUE)
  public DeviceResponse getDeviceDetail(
      @PathVariable("deviceId") @Uuid(message = "[Path Variable] {deviceId} must be UUID") @NotNull(message = "[Path Variable] {deviceId} must be given") final String deviceId,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    final var applicationId = requestBinding.applicationId();
    return pushApiService.getDevice(applicationId, UUID.fromString(deviceId));
  }

  @Tag(name = "mapping")
  @Operation(summary = "Create alias from device")
  @PostMapping(value = "/mappings", produces = APPLICATION_JSON_VALUE, consumes = APPLICATION_JSON_VALUE)
  public void mapAlias(
      @RequestBody @Valid final CreateMappingRequest body,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug("POST /api/v1/push/mappings; requestBinding={} body={}", requestBinding, body);
    pushApiService.createDeviceMapping(
        requestBinding.applicationId(),
        requestBinding.sectors(),
        body.deviceId(),
        body.alias());

    log.debug("Updating device-user mapping succeeded");
  }

  @Tag(name = "mapping")
  @Operation(summary = "Delete alias mapping from alias")
  @DeleteMapping(value = "/mappings/alias")
  public void unmapAlias(
      @NotNull(message = "[Query Parameter] {alias} must be given") @NotBlank(message = "[Query Parameter] {alias} must be given") @Length(max = 255, message = "[Request Body] length of {alias} must be smaller than 255") final String alias,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug("DELETE /api/v1/push/mappings?alias={} requestBinding={}", alias, requestBinding);
    pushApiService.deleteAliasMappings(
        requestBinding.applicationId(),
        requestBinding.sectors(),
        alias);

    log.debug("Deleting alias based device-alias mappings succeeded");
  }

  @Tag(name = "mapping")
  @Operation(summary = "Delete alias mapping from device")
  @DeleteMapping(value = "/mappings/device", produces = APPLICATION_JSON_VALUE)
  public void unmapDevice(
      @RequestParam("deviceId") @Uuid(message = "[Query Parameter] {deviceId} must be UUID") @NotNull(message = "[Query Parameter] {deviceId} must be given") final String deviceId,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "DELETE /api/v1/push/mappings/device?deviceId={}; requestBinding={}",
        deviceId,
        requestBinding);
    pushApiService.deleteDeviceMappings(
        requestBinding.applicationId(),
        requestBinding.sectors(),
        deviceId);

    log.debug("Deleting deviceId based device-alias mapping succeeded");
  }

  @Tag(name = "mapping")
  @Operation(summary = "Delete alias mapping from device")
  @DeleteMapping(value = "/mappings/device-alias", produces = APPLICATION_JSON_VALUE)
  public void unmapDeviceAndAlias(
      @RequestParam("deviceId") @Uuid(message = "[Query Parameter] {deviceId} must be UUID") @NotNull(message = "[Query Parameter] {deviceId} must be given") final String deviceId,
      @RequestParam("alias") @Uuid(message = "[Query Parameter] {alias} must be UUID") @NotNull(message = "[Query Parameter] {alias} must be given") final String alias,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "DELETE /api/v1/push/mappings/devices-alias?deviceId={}&alias={}; requestBinding={}",
        deviceId,
        alias,
        requestBinding);
    pushApiService.deleteDeviceAliasMapping(
        requestBinding.applicationId(),
        requestBinding.sectors(),
        deviceId,
        alias);

    log.debug("Deleting single mapping of deviceId and alias succeeded");
  }

  @Tag(name = "record")
  @Operation(summary = "Get records by page")
  @GetMapping(value = "/records", produces = APPLICATION_JSON_VALUE)
  public RecordSingleSliceResponse getRecords(
      @NotNull @Valid final RecordPushRequest recordPushRequest,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding
  ) {
    log.debug(
        "GET /api/v1/push/records; recordPushRequest: {}; requestBinding={}", recordPushRequest, requestBinding);

    return pushApiService.getRecords(
        requestBinding.productId(),
        requestBinding.sectors(),
        recordPushRequest
    );
  }

  @Tag(name = "record")
  @Operation(summary = "Get whole record entries page")
  @GetMapping(value = "/record-entries", produces = APPLICATION_JSON_VALUE)
  public RecordEntryPageResponse getRecordEntries(
      @RequestParam(value = "from") @DateTime(message = "[Query Parameter] {from} must be datetime") final String from,
      @RequestParam(value = "to") @DateTime(message = "[Query Parameter] {to} must be datetime") final String to,
      @RequestParam(value = "status", required = false) @Enum(clazz = PushRecordEntryStatusType.class, setDefaultValue = true, message = "[Query Parameter] {status} must be one of { BULK_SEND_ACCPETED, BULK_SEND_SUBMITTING, BULK_SEND_STOPPED, BULK_SEND_FINISHED") String status,
      @RequestParam(value = "searchKeyword", required = false) String searchKeyword,
      @RequestParam(value = "searchField",  required = false) String searchField,
      @RequestParam(value = "sendType", required = false) @Enum(clazz = SendType.class, setDefaultValue = true) String sendType,
      @RequestParam(name = "page") @NotNull(message = "[Query Parameter] {page} must be given") final Integer page,
      @RequestParam(name = "size") @NotNull(message = "[Query Parameter] {size} must be given") final Integer size,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "GET /api/v1/push/record-entries?from={}&to={}&status={}&searchKeyword={}&searchField={}&sendType={}&page={}&size={}; requestBinding={}"
        ,from, to, page, size, status, searchKeyword, searchField, sendType, requestBinding);
    var response = pushApiService.getRecordEntries(
        requestBinding.applicationId(),
        requestBinding.sectors(),
        from,
        to,
        status,
        searchKeyword,
        searchField,
        sendType,
        page,
        size);

    log.debug(
        "Get record entries of requestBinding {} succeeded; {}",
        requestBinding.applicationId(),
        response);
    return response;
  }

  @Tag(name = "record")
  @Operation(summary = "Get records page related to record entry")
  @GetMapping(value = "/record-entries/{recordEntryId}", produces = APPLICATION_JSON_VALUE)
  public RecordPageResponse getRecordByEntry(
      @PathVariable("recordEntryId") @Uuid(message = "[Path Variable] {recordEntryId} must be UUID") @NotNull(message = "[Path Variable] {recordEntryId} must be given") final String recordEntryId,
      @RequestParam(value = "from") @DateTime(message = "[Query Parameter] {from} must be datetime") final String from,
      @RequestParam(value = "to") @DateTime(message = "[Query Parameter] {to} must be datetime") final String to,
      @RequestParam(name = "bulkRecordNumber", required = false) Long bulkRecordNumber,
      @RequestParam(name = "page") @NotNull(message = "[Query Parameter] {page} must be given") final Integer page,
      @RequestParam(name = "size") @NotNull(message = "[Query Parameter] {size} must be given") final Integer size,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "GET /api/v1/push/record-entries/{}?from={}&to={}&page={}&size={}&bulkRecordNumber={};requestBinding={}",
        recordEntryId,
        from,
        to,
        page,
        size,
        bulkRecordNumber,
        requestBinding);
    var response = pushApiService.getRecordsOfEntry(
        requestBinding.applicationId(),
        requestBinding.sectors(),
        recordEntryId,
        from,
        to,
        bulkRecordNumber,
        page,
        size);

    log.debug("Get records of entry {} succeeded; {}", recordEntryId, response);
    return response;
  }

  @Tag(name = "record")
  @Operation(summary = "Get record status of an entry")
  @GetMapping(value = "/records/{recordEntryId}/stats", produces = APPLICATION_JSON_VALUE)
  @IpCheck
  public RecordStatsResponse getRecordStats(
      @PathVariable("recordEntryId") @NotBlank(message = "[Path Variable] {recordEntryId} must be given") final String recordEntryId,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding
  ) {
    log.debug("GET /api/v1/push/records/{}/stats; requestBinding={}", recordEntryId, requestBinding);

    var response = pushApiService.getRecordStats(
        requestBinding.applicationId(),
        UUID.fromString(recordEntryId)
    );

    log.debug("Get Push record stats succeeded; {}", response);

    return response;
  }

  @Tag(name = "template")
  @Operation(summary = "Create template entry")
  @PostMapping(value = "/templates", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
  public TemplateWithPayloadResponse createTemplate(
      @RequestBody @Valid final RegisterTemplateRequest body,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug("PUT /api/v1/push/templates; requestBinding={} body={}", requestBinding, body);
    var response = pushApiService.registerTemplate(
        requestBinding.applicationId(),
        requestBinding.sectors(),
        body.name(),
        body.description(),
        body.defaultLocale(),
        body.isBasicMode(),
        body.tags(),
        body.localizedPayloads());

    log.debug("Register template succeeded; {}", response);
    return response;
  }

  @Tag(name = "template")
  @Operation(summary = "Get template entry page")
  @GetMapping(value = "/templates", produces = APPLICATION_JSON_VALUE)
  public TemplateEntriesResponse getTemplateEntries(
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding,
      final TemplateSearchRequest searchRequest) {
    log.debug(
        "GET /api/v1/push/templates; requestBinding={}; searchRequest={}",
        requestBinding, searchRequest);
    var response = pushApiService.getTemplateEntries(
        requestBinding.applicationId(),
        requestBinding.sectors(),
        searchRequest
    );

    log.debug("Get template page succeeded; {}", response);
    return response;
  }

  @Tag(name = "template")
  @Operation(summary = "Get template detail")
  @GetMapping(value = "/templates/{templateId}", produces = APPLICATION_JSON_VALUE)
  public TemplateWithPayloadResponse getTemplatePayloads(
      @PathVariable("templateId") @Uuid(message = "[Path Variable] {templateId} must be UUID") @NotNull(message = "[Path Variable] {templateId} must be given") final String templateId,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "GET /api/v1/push/templates/{}/payloads; requestBinding={}",
        templateId,
        requestBinding);
    var response = pushApiService.getTemplatePayloads(
        requestBinding.applicationId(),
        requestBinding.sectors(),
        templateId);

    log.debug("Get template payloads succeeded; {}", response);
    return response;
  }

  @Tag(name = "template")
  @Operation(summary = "Update template meta", description = "Updates name or description. Undefined field will not be updated.")
  @PostMapping(value = "/templates/{templateId}/meta", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
  public TemplateEntryResponse updateTemplateMeta(
      @PathVariable("templateId") @Uuid(message = "[Path Variable] {templateId} must be UUID") @NotNull(message = "[Path Variable] {templateId} must be given") final String templateId,
      @RequestBody @Valid final UpdateTemplateMetaRequest body,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v1/push/templates/templates/{}/meta; requestBinding={} body={}",
        templateId,
        requestBinding,
        body);
    var response = pushApiService.updateTemplateMeta(
        requestBinding.applicationId(),
        templateId,
        body.name(),
        body.description(),
        body.defaultLocale(),
        body.isBasicMode(),
        requestBinding.sectors(),
        body.tags());

    log.debug("Update template payload succeeded; {}", response);
    return response;
  }

  @Tag(name = "template")
  @Operation(summary = "Update template payloads.")
  @PostMapping(value = "/templates/{templateId}/payloads", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
  public TemplatePayloadResponse updateTemplatePayload(
      @PathVariable("templateId") @Uuid(message = "[Path Variable] {templateId} must be UUID") @NotNull(message = "[Path Variable] {templateId} must be given") final String templateId,
      @RequestBody @Valid final UpdateTemplatePayloadRequest body,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v1/push/templates/{}/payloads; requestBinding={} body={}",
        templateId,
        requestBinding,
        body);
    var response = pushApiService.updateTemplatePayload(
        requestBinding.applicationId(),
        requestBinding.sectors(),
        templateId,
        body.locale(),
        body.isBasicMode(),
        body.payload());

    log.debug("Update template payload succeeded; {}", response);
    return response;
  }

  @Tag(name = "template")
  @Operation(summary = "Update rich template")
  @PostMapping(value = "/templates/{templateId}/rich", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
  public TemplateWithPayloadResponse updateRichTemplate(
      @PathVariable("templateId") @Uuid(message = "[Path Variable] {templateId} must be UUID") @NotNull(message = "[Path Variable] {templateId} must be given") final String templateId,
      @RequestBody @Valid final UpdateRichTemplateRequest body,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v1/push/templates/{}/rich; requestBinding={} body={}",
        templateId,
        requestBinding,
        body);
    var response = pushApiService.updateRichTemplate(
        requestBinding.applicationId(),
        UUID.fromString(templateId),
        requestBinding.sectors(),
        body.name(),
        body.description(),
        body.defaultLocale(),
        body.isBasicMode(),
        body.tags(),
        body.localizedPayloads());

    log.debug("Update template payloads succeeded; {}", response);
    return response;
  }

  @Tag(name = "template")
  @Operation(summary = "Delete template")
  @DeleteMapping("/templates")
  public void deleteTemplate(
      @RequestParam(name = "templateIds") @NotNull(message = "[Query Parameter] {templateIds} must be given") final List<@Uuid(message = "[Query Parameter] Each element of {templateIds} must be UUID") String> templateIds,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "DELETE /api/v1/push/templates?templateIds={}; requestBinding={}",
        templateIds,
        requestBinding);
    pushApiService.deleteTemplate(requestBinding.productId(), requestBinding.sectors(), templateIds);

    log.debug("Delete template succeeded");
  }

  @Tag(name = "bulk-send")
  @Operation(summary = "Download sample excel file for bulk sending")
  @PostMapping(value = "/sample-excel/download")
  public void downloadSampleExcel(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding,
      @RequestBody(required = false) final SampleExcelRequest body,
      HttpServletResponse response
  ) {

    log.debug("POST /api/v1/push/sample-excel/dowload body={} requestBinding={}",
        body, requestBinding);

    pushApiService.downloadSampleExcel(body, response);

    log.debug("Download sample excel succeeded");
  }

}
