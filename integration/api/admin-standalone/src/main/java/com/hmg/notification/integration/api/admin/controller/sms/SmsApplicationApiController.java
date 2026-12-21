package com.hmg.notification.integration.api.admin.controller.sms;

import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.admin.model.communication.applications.ApplicationResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.UpdateApplicationRequest;
import com.hmg.notification.integration.api.admin.model.communication.applications.sms.RegisterSmsApplicationRequest;
import com.hmg.notification.integration.api.admin.model.communication.applications.sms.SmsApplicationAwsCandidateResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.sms.SmsApplicationWithStatusResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.sms.UpdateSmsApplicationSenderNumberRequest;
import com.hmg.notification.integration.api.admin.service.AdminApiService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Objects;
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
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/admin/applications/sms")
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_SECTORS_HEADER)})
public class SmsApplicationApiController {

  private final AdminApiService adminApiService;

  public SmsApplicationApiController(@NonNull final AdminApiService adminApiService) {
    this.adminApiService = adminApiService;
  }

  @PostMapping
  public ApplicationResponse registerSmsApplication(
      @RequestBody @Valid final RegisterSmsApplicationRequest body) {
    log.debug("POST /api/v1/admin/applications/sms; body={}", body);

    final var smsTargetType = Objects.isNull(body.smsTargetType()) ?
        SmsTargetType.NHN :
        body.smsTargetType();

    var response = adminApiService.registerSmsApplication(
        body.productId(),
        body.payerId(),
        body.region(),
        body.vendorRegion(),
        body.name(),
        body.description(),
        body.senderNumber(),
        body.awsResourceName(),
        body.internationalSendingEnabled(),
        smsTargetType,
        body.smsTargetPropertyType(),
        body.sectors());

    log.debug("Register sms application succeeded; {}", response);

    return response;
  }

  @GetMapping("/aws/candidates")
  public List<SmsApplicationAwsCandidateResponse> getAwsCandidates() {
    log.debug("GET /api/v1/admin/applications/aws/candidates");
    final var response = adminApiService.getSmsApplicationAwsCandidates();

    log.debug("Get sms application aws candidates succeeded; " + response);

    return response;
  }

  @GetMapping
  public SmsApplicationWithStatusResponse getSmsApplicationWithSenderNumberValidation(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("GET /api/v1/admin/applications/sms; requestBinding={}", requestBinding);
    final var response = adminApiService.getSmsApplication(
        requestBinding.applicationId(),
        requestBinding.sectors());

    log.debug("Get sms application succeeded; {}", response);

    return response;
  }

  @PatchMapping("/{applicationId}/meta")
  public ApplicationResponse updateSmsApplication(
      @PathVariable("applicationId")
      @Uuid(message = "[Path Variable] {applicationId} must be UUID")
      @NotNull(message = "[Path Variable] {applicationId} must be given") final String applicationId,
      @RequestBody @Valid UpdateApplicationRequest body) {
    log.debug("PATCH /api/v1/admin/applications/sms/{}/meta; body={}", applicationId, body);
    var response = adminApiService.updateSmsApplication(
        applicationId,
        body.name(),
        body.description(),
        body.region(),
        body.sectors(),
        body.payerId(),
        body.vendorRegion());

    log.debug("Update sms application succeeded; {}", response);

    return response;
  }

  @DeleteMapping("/{applicationId}")
  public void deleteApplication(
      @PathVariable("applicationId")
      @Uuid(message = "[Path Variable] {applicationId} must be UUID")
      @NotNull(message = "[Path Variable] {applicationId} must be given") final String applicationId) {
    log.debug("DELETE /api/v1/admin/applications/sms/{}", applicationId);
    adminApiService.deleteSmsApplication(applicationId);

    log.debug("Delete sms application succeeded");
  }

  @PatchMapping("/{applicationId}/sender-number")
  public ApplicationResponse updateSmsApplication(
      @PathVariable("applicationId")
      @Uuid(message = "[Path Variable] {applicationId} must be UUID")
      @NotNull(message = "[Path Variable] {applicationId} must be given") final String applicationId,
      @RequestBody @Valid UpdateSmsApplicationSenderNumberRequest body) {
    log.debug(
        "PATCH /api/v1/admin/applications/sms/{}/apns-sandbox/aws; body={}", applicationId, body);

    final var smsTargetType = Objects.isNull(body.smsTargetType()) ?
        SmsTargetType.NHN :
        body.smsTargetType();
    var response =
        adminApiService.updateSmsApplicationSenderNumber(
            applicationId,
            body.senderNumber(),
            smsTargetType,
            body.smsTargetPropertyType(),
            body.internationalSendingEnabled());

    log.debug("Update sms application APNS_SANDBOX PlatformApplicationArn; {}", response);

    return response;
  }
}
