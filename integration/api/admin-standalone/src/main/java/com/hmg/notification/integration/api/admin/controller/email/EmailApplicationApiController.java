package com.hmg.notification.integration.api.admin.controller.email;

import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.admin.model.communication.applications.ApplicationResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.UpdateApplicationRequest;
import com.hmg.notification.integration.api.admin.model.communication.applications.email.EmailApplicationWithSecurityAttributesResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.email.EmailLocalPartResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.email.RegisterEmailApplicationRequest;
import com.hmg.notification.integration.api.admin.model.communication.applications.email.RegisterLocalPartRequest;
import com.hmg.notification.integration.api.admin.model.communication.applications.email.UpdateEmailApplicationArnRequest;
import com.hmg.notification.integration.api.admin.service.AdminApiService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import java.util.Set;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/admin/applications/email")
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_SECTORS_HEADER)})
public class EmailApplicationApiController {

  private final AdminApiService adminApiService;

  public EmailApplicationApiController(@NonNull final AdminApiService adminApiService) {
    this.adminApiService = adminApiService;
  }

  @PostMapping
  public ApplicationResponse registerEmailApplication(
      @RequestBody @Valid final RegisterEmailApplicationRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v1/admin/applications/email; requestBinding={} body={}",
        requestBinding,
        body);
    // TODO: Delete after fixing the sector bug
    final var sectors = CollectionUtils.isEmpty(body.sectors()) ? Set.of("ALL") : body.sectors();
    var response =
        adminApiService.registerEmailApplication(
            body.productId(),
            body.payerId(),
            body.region(),
            body.vendorRegion(),
            body.name(),
            body.description(),
            body.fromEmail(),
            body.fromName(),
            body.isDomainOnly(),
            sectors);

    log.debug("Register email application succeeded; {}", response);

    return response;
  }

  @GetMapping
  public EmailApplicationWithSecurityAttributesResponse getEmailApplicationWithSecurityAttributes(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("GET /api/v1/admin/applications/email; requestBinding={}", requestBinding);
    final var response = adminApiService.getEmailApplication(
        requestBinding.applicationId());

    log.debug("Get email application with security attributes succeeded; {}", response);

    return response;
  }

  @PatchMapping("/meta")
  public ApplicationResponse updateEmailApplicationMeta(
      @RequestBody @Valid final UpdateApplicationRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "PATCH /api/v1/admin/applications/email/meta; requestBinding={} body={}",
        requestBinding,
        body);
    var response = adminApiService.updateEmailApplication(
        requestBinding.applicationId(),
        body.name(),
        body.description(),
        body.region(),
        body.sectors(),
        body.payerId(),
        body.vendorRegion());

    log.debug("Update email application succeeded; {}", response);

    return response;
  }

  @DeleteMapping
  public void deleteEmailApplication(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("DELETE /api/v1/admin/applications/email requestBinding={}", requestBinding);
    adminApiService.deleteEmailApplication(requestBinding.applicationId());

    log.debug("Delete email application succeeded");
  }

  @PatchMapping("/from")
  public ApplicationResponse updateEmailApplicationFrom(
      @RequestBody @Valid final UpdateEmailApplicationArnRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "PATCH /api/v1/admin/applications/email/from; requestBinding={} body={}",
        requestBinding,
        body);
    var response =
        adminApiService.updateEmailApplicationFrom(
            requestBinding.applicationId(), body.email(), body.name(), body.isDomainOnly());

    log.debug("Update email application from arn succeeded; {}", response);

    return response;
  }

  @PostMapping("/local-part")
  public EmailLocalPartResponse registerLocalPart(
      @RequestBody @Valid final RegisterLocalPartRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("POST /api/v1/admin/applications/email/local-part requestBinding={}, body={}", requestBinding, body);
    var response =
        adminApiService.registerLocalPart(
            requestBinding.applicationId(),
            body.localPart(),
            body.fromName());

    log.debug("Register email local part succeeded; {}", response);

    return response;
  }

}
