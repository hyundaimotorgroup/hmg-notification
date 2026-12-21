package com.hmg.notification.integration.api.admin.controller.rcs;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import com.hmg.notification.base.common.dto.rcs.enumerate.RcsContentType;
import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.admin.model.communication.template.rcs.RcsTemplateDetailResponse;
import com.hmg.notification.integration.api.admin.model.communication.template.rcs.RcsTemplateListResponse;
import com.hmg.notification.integration.api.admin.model.communication.template.rcs.RcsTemplateResponse;
import com.hmg.notification.integration.api.admin.model.communication.template.rcs.RegisterRcsTemplateRequest;
import com.hmg.notification.integration.api.admin.model.communication.template.rcs.UpdateRcsTemplateRequest;
import com.hmg.notification.integration.api.admin.service.RcsAdminApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.UUID;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// TODO: delete - migrated to kakaotalk-standalone
@Slf4j
@RestController
@Tag(name = "Template")
@RequestMapping("/api/v2/management/rcs")
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER)})
public class RcsTemplateController {

  private final RcsAdminApiService service;

  public RcsTemplateController(@NonNull final RcsAdminApiService rcsApiService) {
    this.service = rcsApiService;
  }

  @Operation(summary = "Register rcs template")
  @PostMapping(value = "/templates")
  public RcsTemplateResponse registerTemplate(
      @RequestBody @Valid final RegisterRcsTemplateRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("POST /api/v2/management/rcs/templates; requestBinding={}", requestBinding);
    final var response = service.registerRcsTemplate(requestBinding.productId(), requestBinding.applicationId(), body.toCreateRcsTemplateDto());

    log.debug("RCS template registered successfully; {}", response);

    return response;
  }

  @Operation(summary = "Update RCS template")
  @PutMapping(value = "/templates/{templateId}")
  public RcsTemplateResponse updateTemplate(
      @PathVariable("templateId") @NotBlank(message = "[Path Variable] {templateId} must be given") final String templateId,
      @RequestBody @Valid final UpdateRcsTemplateRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("PUT /api/v2/management/rcs/templates/{}; requestBinding={}", templateId, requestBinding);
    final var response = service.updateRcsTemplate(
        requestBinding.productId(),
        UUID.fromString(templateId),
        body.toUpdateRcsTemplateDto()
    );

    log.debug("RCS template updated successfully; {}", response);

    return response;
  }

  @GetMapping(value = "/templates", produces = APPLICATION_JSON_VALUE)
  public RcsTemplateListResponse getTemplates(
      @RequestParam(name = "name", required = false) final String name,
      @RequestParam(name = "label", required = false) final String label,
      @RequestParam(name = "contentType", required = false) final RcsContentType contentType,
      @RequestParam(name = "page", defaultValue = "0", required = false) final Integer page,
      @RequestParam(name = "size", defaultValue = "1000", required = false) final Integer size,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("GET /api/v2/management/rcs/templates; requestBinding={}", requestBinding);
    final var response = service.getRcsTemplates(requestBinding.productId(), requestBinding.sectors(), name, label, contentType, page, size);

    log.debug("Get all RCS templates succeeded; {}", response);

    return response;
  }

  @GetMapping(value = "/templates/{templateId}", produces = APPLICATION_JSON_VALUE)
  public RcsTemplateDetailResponse getTemplate(
      @PathVariable("templateId") @NotBlank(message = "[Path Variable] {templateId} must be given") final String templateId,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("GET /api/v2/management/rcs/templates/{}; requestBinding={}", templateId, requestBinding);
    var response = service.getRcsTemplate(requestBinding.productId(), UUID.fromString(templateId));

    log.debug("Get RCS template detail succeeded; {}", response);

    return response;
  }

  @Operation(summary = "Delete RCS template")
  @DeleteMapping(value = "/templates/{templateId}")
  public void deleteTemplate(
      @PathVariable("templateId") @NotBlank(message = "[Path Variable] {templateId} must be given") final String templateId,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("DELETE /api/v2/management/rcs/templates/{}; requestBinding={}", templateId, requestBinding);

    service.deleteRcsTemplate(requestBinding.productId(), UUID.fromString(templateId));

    log.debug("RCS template deleted successfully. templateId: {}", templateId);
  }

}