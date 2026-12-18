package com.hmg.notification.integration.api.push.controller;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import com.hmg.notification.integration.api.push.model.communication.publish.PublishWithTemplateRequest;
import com.hmg.notification.integration.api.push.model.communication.publish.PublishWithoutTemplateRequest;
import com.hmg.notification.integration.api.push.model.communication.publish.RecordsResponse;
import com.hmg.notification.integration.api.push.model.communication.record.RecordResponse;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.push.service.PublishApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@Tag(name = "send")
@RequestMapping("/api/v1/push/send")
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER)})
public class SendApiController {

  private final PublishApiService publishApiService;

  public SendApiController(@NonNull final PublishApiService publishApiService) {
    this.publishApiService = publishApiService;
  }

  @Operation(summary = "Send by deviceId with template")
  @PostMapping(value = "/templates/{templateId}/device", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
  public RecordResponse publishByDeviceWithTemplate(
      @PathVariable("templateId") @Uuid(message = "[Path Variable] {templateId} must be UUID") @NotNull(message = "[Path Variable] {templateId} must be given") final String templateId,
      @RequestBody @Valid final PublishWithTemplateRequest body,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v1/push/send/templates/{}/device; requestBinding={} body={}",
        templateId,
        requestBinding,
        body);
    final var response =
        publishApiService.publishByDevice(
            requestBinding.applicationId(),
            requestBinding.sectors(),
            body.to(),
            body.mode(),
            templateId,
            body.parameters());

    log.debug("Publish by deviceId succeeded; {}", response);
    return response;
  }

  @Operation(summary = "Send by alias with template")
  @PostMapping(value = "/templates/{templateId}/alias", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
  public RecordsResponse publishByUserWithTemplate(
      @PathVariable("templateId") @Uuid(message = "[Path Variable] {templateId} must be UUID") @NotNull(message = "[Path Variable] {templateId} must be given") final String templateId,
      @RequestBody @Valid final PublishWithTemplateRequest body,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v1/push/send/templates/{}/alias; requestBinding={} body={}",
        templateId,
        requestBinding,
        body);
    final var response = publishApiService.publishByAlias(
        requestBinding.applicationId(),
        requestBinding.sectors(),
        body.to(),
        body.mode(),
        templateId,
        body.parameters());

    log.debug("Publish by alias succeeded; {}", response);
    return response;
  }

  @Operation(summary = "Send by deviceId without template", hidden = true)
  @PostMapping(value = "/device")
  public RecordResponse publishByDeviceWithoutTemplate(
      @RequestBody @Valid final PublishWithoutTemplateRequest body,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v1/push/send/device; requestBinding={} body={}",
        requestBinding,
        body);

    final var response = publishApiService.publishByDevice(
        requestBinding.applicationId(),
        requestBinding.sectors(),
        body.to(),
        body.useGcmSystemFieldsForCommon(),
        body.mode(),
        body.payload());

    log.debug("Publish by deviceId succeeded; {}", response);
    return response;
  }

  @Operation(summary = "Send by alias without template", hidden = true)
  @PostMapping(value = "/alias")
  public RecordsResponse publishByAliasWithoutTemplate(
      @RequestBody @Valid final PublishWithoutTemplateRequest body,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v1/push/send/alias; requestBinding={} body={}",
        requestBinding,
        body);

    final var response = publishApiService.publishByAlias(
        requestBinding.applicationId(),
        requestBinding.sectors(),
        body.to(),
        body.useGcmSystemFieldsForCommon(),
        body.mode(),
        body.payload());

    log.debug("Publish by alias succeeded; {}", response);
    return response;
  }
}
