package com.hmg.notification.integration.api.push.controller;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import com.hmg.notification.integration.api.push.model.communication.publish.PublishWithTemplateRequest;
import com.hmg.notification.integration.api.push.model.communication.publish.RecordsResponse;
import com.hmg.notification.integration.api.push.model.communication.record.RecordResponse;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.dto.push.enumerate.SendMode;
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
@Tag(name = "publish")
@RequestMapping("/api/v1/push/publish")
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER)})
public class PublishApiController {

  private final PublishApiService publishApiService;

  public PublishApiController(@NonNull final PublishApiService publishApiService) {
    this.publishApiService = publishApiService;
  }

  @Operation(summary = "Publish by deviceId with template", deprecated = true)
  @PostMapping(
      value = "/templates/{templateId}/devices",
      consumes = APPLICATION_JSON_VALUE,
      produces = APPLICATION_JSON_VALUE)
  public RecordResponse publishByDeviceWithTemplate(
      @PathVariable("templateId")
      @Uuid(message = "[Path Variable] {templateId} must be UUID")
      @NotNull(message = "[Path Variable] {templateId} must be given") final String templateId,
      @RequestBody @Valid final PublishWithTemplateRequest body,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "PUT /api/v1/push/publish/templates/{}/devices; requestBinding={} body={}",
        templateId,
        requestBinding,
        body);
    var response =
        publishApiService.publishByDevice(
            requestBinding.applicationId(),
            PredefinedSector.PRIVILEGED_SECTORS,
            body.to(),
            SendMode.SEND_AND_HISTORY.name(),
            templateId, body.parameters());

    log.debug("Publish by token succeeded; {}", response);
    return response;
  }

  @Operation(summary = "Publish by alias with template", deprecated = true)
  @PostMapping(
      value = "/templates/{templateId}/users",
      consumes = APPLICATION_JSON_VALUE,
      produces = APPLICATION_JSON_VALUE)
  public RecordsResponse publishByUserWithTemplate(
      @PathVariable("templateId")
      @Uuid(message = "[Path Variable] {templateId} must be UUID")
      @NotNull(message = "[Path Variable] {templateId} must be given") final String templateId,
      @RequestBody @Valid final PublishWithTemplateRequest body,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "PUT /api/v1/push/publish/templates/{}/users; requestBinding={} body={}", templateId,
        requestBinding, body);
    var response =
        publishApiService.publishByAlias(
            requestBinding.applicationId(),
            PredefinedSector.PRIVILEGED_SECTORS,
            body.to(),
            SendMode.SEND_AND_HISTORY.name(),
            templateId,
            body.parameters());

    log.debug("Publish by token succeeded; {}", response);
    return response;
  }
}
