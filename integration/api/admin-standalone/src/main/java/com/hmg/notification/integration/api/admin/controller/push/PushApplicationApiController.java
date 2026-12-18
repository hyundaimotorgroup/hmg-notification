package com.hmg.notification.integration.api.admin.controller.push;

import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.admin.model.communication.applications.ApplicationResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.RegisterApplicationRequest;
import com.hmg.notification.integration.api.admin.model.communication.applications.UpdateApplicationRequest;
import com.hmg.notification.integration.api.admin.model.communication.applications.push.PushApplicationWithCertificateStatusResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.push.PushPlatformApplicationApnsRequest;
import com.hmg.notification.integration.api.admin.service.AdminApiService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.NonNull;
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
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequestMapping("/api/v1/admin/applications/push")
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_SECTORS_HEADER)})
public class PushApplicationApiController {

  private final AdminApiService adminApiService;

  public PushApplicationApiController(@NonNull final AdminApiService adminApiService) {
    this.adminApiService = adminApiService;
  }

  @PostMapping
  public ApplicationResponse registerPushApplication(
      @RequestPart("body") @Valid final RegisterApplicationRequest body,
      @RequestPart(value = "apns", required = false) final MultipartFile apns,
      @RequestPart(value = "fcm", required = false) final MultipartFile fcm) {
    log.debug("POST /api/v1/admin/applications/push; body={}", body);
    final var apnsBody = body.apns();
    final var response =
        adminApiService.registerPushApplication(
            body.productId(),
            body.payerId(),
            body.region(),
            body.vendorRegion(),
            body.name(),
            body.description(),
            apnsBody.teamId(),
            apnsBody.bundleId(),
            apnsBody.signingKeyId(),
            apnsBody.sandbox(),
            apns,
            fcm,
            body.sectors());

    log.debug("Register push application succeeded; {}", response);

    return response;
  }

  @GetMapping
  public PushApplicationWithCertificateStatusResponse getPushApplication(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("GET /api/v1/admin/applications/push; requestBinding={}", requestBinding);
    final var response = adminApiService.getPushApplication(
        requestBinding.applicationId());

    log.debug("Get push application succeeded; {}", response);

    return response;
  }


  @PatchMapping("/{applicationId}/meta")
  public ApplicationResponse updatePushApplication(
      @PathVariable("applicationId")
      @Uuid(message = "[Path Variable] {applicationId} must be UUID")
      @NotNull(message = "[Path Variable] {applicationId} must be given") final String applicationId,
      @RequestBody @Valid UpdateApplicationRequest body) {
    log.debug("PATCH /api/v1/admin/applications/push/{}/meta; body={}", applicationId, body);
    var response = adminApiService.updatePushApplication(
        applicationId,
        body.name(),
        body.description(),
        body.region(),
        body.sectors());

    log.debug("Update push application succeeded; {}", response);

    return response;
  }

  @DeleteMapping("/{applicationId}")
  public void deleteApplication(
      @PathVariable("applicationId")
      @Uuid(message = "[Path Variable] {applicationId} must be UUID")
      @NotNull(message = "[Path Variable] {applicationId} must be given") final String applicationId) {
    log.debug("DELETE /api/v1/admin/applications/push/{}", applicationId);
    adminApiService.deletePushApplication(applicationId);

    log.debug("Delete push application succeeded");
  }

  @PatchMapping("/{applicationId}/apns/aws")
  public ApplicationResponse updatePushApplicationApnsAws(
      @PathVariable("applicationId")
      @Uuid(message = "[Path Variable] {applicationId} must be UUID")
      @NotNull(message = "[Path Variable] {applicationId} must be given") final String applicationId,
      @RequestParam(value = "sandbox", defaultValue = "false") final Boolean sandbox,
      @RequestPart("body") @NotNull(message = "[Request Part] {body} must be given") @Valid final PushPlatformApplicationApnsRequest body,
      @RequestPart("apns") @NotNull(message = "[Request Part] {file} must be given") final MultipartFile apns) {
    log.debug("PATCH /api/v1/admin/applications/push/{}/apns/aws; body={}", applicationId, body);
    var response =
        adminApiService.updatePushApplicationApns(
            applicationId,
            body.sandbox(),
            body.teamId(),
            body.bundleId(),
            body.signingKeyId(),
            apns);

    log.debug("Update push application APNS PlatformApplicationArn; {}", response);

    return response;
  }

  @PatchMapping("/{applicationId}/fcm/aws")
  public ApplicationResponse updatePushApplicationFcmAws(
      @PathVariable("applicationId")
      @Uuid(message = "[Path Variable] {applicationId} must be UUID")
      @NotNull(message = "[Path Variable] {applicationId} must be given") final String applicationId,
      @RequestPart("fcm") @NotNull(message = "[Request Part] {fcm} must be given") final MultipartFile fcm) {
    log.debug("PATCH /api/v1/admin/applications/push/{}/fcm/aws", applicationId);
    var response =
        adminApiService.updatePushApplicationGcm(
            applicationId,
            fcm);

    log.debug("Update push application GCM PlatformApplicationArn; {}", response);

    return response;
  }
}
