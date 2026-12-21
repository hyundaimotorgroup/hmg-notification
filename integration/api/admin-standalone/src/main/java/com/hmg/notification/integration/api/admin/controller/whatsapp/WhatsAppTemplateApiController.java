package com.hmg.notification.integration.api.admin.controller.whatsapp;

import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateLanguage;
import com.hmg.notification.base.domain.whatsapp.template.model.dto.SearchWhatsAppTemplateDto;
import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.admin.model.communication.template.whatsapp.RegisterWhatsAppTemplateRequest;
import com.hmg.notification.integration.api.admin.model.communication.template.whatsapp.UpdateWhatsAppTemplateRequest;
import com.hmg.notification.integration.api.admin.model.communication.template.whatsapp.WhatsAppTemplateDetailResponse;
import com.hmg.notification.integration.api.admin.model.communication.template.whatsapp.WhatsAppTemplateListResponse;
import com.hmg.notification.integration.api.admin.model.communication.template.whatsapp.WhatsAppTemplateResponse;
import com.hmg.notification.integration.api.admin.service.WhatsAppAdminApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// TODO: delete - migrated to kakaotalk-standalone
@Slf4j
@RequiredArgsConstructor
@RestController
@Tag(name = "Template")
@RequestMapping("/api/v2/management/whatsapp/templates")
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_SECTORS_HEADER)})
public class WhatsAppTemplateApiController {

  private final WhatsAppAdminApiService adminApiService;

  @PostMapping
  @Operation(summary = "Register WhatsApp template")
  public WhatsAppTemplateResponse registerWhatsAppTemplate(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding,
      @RequestBody @Valid final RegisterWhatsAppTemplateRequest body) {
    log.debug("POST /api/v2/management/whatsapp/templates; body={}", body);

    var response = adminApiService.registerWhatsAppTemplate(requestBinding.productId(),
        requestBinding.applicationId(),
        body.toCreateWhatsAppTemplateDto(),
        requestBinding.sectors());

    log.debug("WhatsApp template registered successfully; {}", response);

    return response;
  }

  @GetMapping
  @Operation(summary = "Get WhatsApp templates")
  public WhatsAppTemplateListResponse getWhatsAppTemplateList(
      @RequestParam(name = "businessAccountId", required = false) final String businessAccountId,
      @RequestParam(name = "senderNumber", required = false) final String senderNumber,
      @RequestParam(name = "name", required = false) final String name,
      @RequestParam(name = "label", required = false) final String label,
      @RequestParam(name = "status", required = false) final String status,
      @RequestParam(name = "page", defaultValue = "0", required = false) final Integer page,
      @RequestParam(name = "size", defaultValue = "1000", required = false) final Integer size,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("GET /api/v2/management/whatsapp/templates");

    final var searchRequest = SearchWhatsAppTemplateDto.builder()
        .businessAccountId(businessAccountId)
        .sender(senderNumber)
        .name(name)
        .status(status)
        .label(label)
        .sectors(requestBinding.sectors())
        .page(page)
        .size(size)
        .build();

    var response = adminApiService.getWhatsAppTemplateList(requestBinding.productId(), searchRequest);

    log.debug("WhatsApp template searched successfully; {}", response);

    return response;
  }

  @PatchMapping("/{templateId}/language/{language}")
  @Operation(summary = "Update WhatsApp template")
  public WhatsAppTemplateResponse updateWhatsAppTemplate(
      @PathVariable("templateId")
      @Uuid(message = "[Path Variable] {templateId} must be UUID")
      @NotNull(message = "[Path Variable] {templateId} must be given") final String templateId,
      @PathVariable("language")
      @NotNull(message = "[Path Variable] {language} must be given") final String language,
      @RequestBody @Valid final UpdateWhatsAppTemplateRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("PATCH /api/v2/management/whatsapp/templates/{}/language/{}; body={}", templateId, language, body);

    var response = adminApiService.updateWhatsAppTemplate(requestBinding.productId(),
        requestBinding.applicationId(),
        UUID.fromString(templateId),
        WhatsAppTemplateLanguage.fromCode(language),
        body.toUpdateWhatsAppTemplateDto());

    log.debug("WhatsApp template updated successfully; {}", response);

    return response;
  }

  @GetMapping("/{templateId}/language/{language}")
  @Operation(summary = "Get WhatsApp template detail")
  public WhatsAppTemplateDetailResponse getWhatsAppTemplate(
      @PathVariable("templateId")
      @Uuid(message = "[Path Variable] {templateId} must be UUID")
      @NotNull(message = "[Path Variable] {templateId} must be given") final String templateId,
      @PathVariable("language")
      @NotNull(message = "[Path Variable] {language} must be given") final String language,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("GET /api/v2/management/whatsapp/templates/{}/language/{}; requestBinding={}", templateId, language, requestBinding);

    return adminApiService.getWhatsAppTemplate(requestBinding.productId(), requestBinding.applicationId(), UUID.fromString(templateId), WhatsAppTemplateLanguage.fromCode(language));
  }

  @DeleteMapping("/{templateId}")
  @Operation(summary = "Delete WhatsApp template")
  public void deleteTemplate(
      @PathVariable("templateId")
      @Uuid(message = "[Path Variable] {templateId} must be UUID")
      @NotNull(message = "[Path Variable] {templateId} must be given") final String templateId,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("DELETE /api/v2/management/whatsapp/templates/{}", templateId);

    adminApiService.deleteWhatsAppTemplate(requestBinding.productId(), requestBinding.applicationId(), UUID.fromString(templateId));

    log.debug("WhatsApp template deleted successfully");
  }
}
