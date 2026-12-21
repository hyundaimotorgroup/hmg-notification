package com.hmg.notification.integration.api.admin.controller.whatsapp;

import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.admin.model.communication.applications.ApplicationResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.UpdateApplicationRequest;
import com.hmg.notification.integration.api.admin.model.communication.applications.whatsapp.RegisterWhatsAppApplicationRequest;
import com.hmg.notification.integration.api.admin.model.communication.applications.whatsapp.WhatsAppApplicationResponse;
import com.hmg.notification.integration.api.admin.service.WhatsAppAdminApiService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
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
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/admin/applications/whatsapp")
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_SECTORS_HEADER)})
public class WhatsAppApplicationApiController {

  private final WhatsAppAdminApiService adminApiService;

  @PostMapping
  public ApplicationResponse registerWhatsAppApplication(
      @RequestBody @Valid final RegisterWhatsAppApplicationRequest body) {
    log.debug("POST /api/v1/admin/applications/whatsapp; body={}", body);

    var response = adminApiService.registerWhatsAppApplication(
        body.productId(),
        body.payerId(),
        body.region(),
        body.vendorRegion(),
        body.name(),
        body.description(),
        body.businessAccountId(),
        body.sender(),
        body.sectors());

    log.debug("Register WhatsApp application succeeded; {}", response);

    return response;
  }

  @GetMapping
  public WhatsAppApplicationResponse getWhatsAppApplication(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("GET /api/v1/admin/applications/whatsapp; requestBinding={}", requestBinding);
    final var response = adminApiService.getWhatsAppApplication(
        requestBinding.applicationId(),
        requestBinding.sectors());

    log.debug("Get WhatsApp application succeeded; {}", response);

    return response;
  }

  @PatchMapping("/{applicationId}/meta")
  public ApplicationResponse updateWhatsAppApplication(
      @PathVariable("applicationId")
      @Uuid(message = "[Path Variable] {applicationId} must be UUID")
      @NotNull(message = "[Path Variable] {applicationId} must be given") final String applicationId,
      @RequestBody @Valid UpdateApplicationRequest body) {
    log.debug("PATCH /api/v1/admin/applications/whatsapp/{}/meta; body={}", applicationId, body);
    var response = adminApiService.updateWhatsAppApplication(
        applicationId,
        body.name(),
        body.description(),
        body.region(),
        body.sectors());

    log.debug("Update WhatsApp application succeeded; {}", response);

    return response;
  }

  @DeleteMapping("/{applicationId}")
  public void deleteApplication(
      @PathVariable("applicationId")
      @Uuid(message = "[Path Variable] {applicationId} must be UUID")
      @NotNull(message = "[Path Variable] {applicationId} must be given") final String applicationId) {
    log.debug("DELETE /api/v1/admin/applications/whatsapp/{}", applicationId);
    adminApiService.deleteWhatsAppApplication(applicationId);

    log.debug("Delete WhatsApp application succeeded");
  }
}
