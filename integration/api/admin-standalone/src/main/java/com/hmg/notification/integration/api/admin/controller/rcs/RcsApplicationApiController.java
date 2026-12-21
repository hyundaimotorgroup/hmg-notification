package com.hmg.notification.integration.api.admin.controller.rcs;

import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsSenderUseCase;
import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.admin.model.communication.applications.ApplicationResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.UpdateApplicationRequest;
import com.hmg.notification.integration.api.admin.model.communication.applications.rcs.RcsApplicationResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.rcs.RegisterRcsApplicationRequest;
import com.hmg.notification.integration.api.admin.service.RcsAdminApiService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;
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
@RequestMapping("/api/v1/admin/applications/rcs")
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_SECTORS_HEADER),
})
public class RcsApplicationApiController {

  private final RcsAdminApiService adminApiService;

  @PostMapping
  public ApplicationResponse registerRcsApplication(
      @RequestBody @Valid final RegisterRcsApplicationRequest body
  ) {
    log.debug("POST /api/v1/admin/applications/rcs; body={}", body);

    var response = adminApiService.registerRcsApplication(
        body.productId(),
        body.payerId(),
        body.region(),
        body.vendorRegion(),
        body.name(),
        body.description(),
        body.sender(),
        body.brand(),
        EnumUtils.getEnumIgnoreCase(RcsSenderUseCase.class, body.useCase()),
        body.sectors()
    );

    log.debug("Register RCS application succeeded; {}", response);

    return response;
  }

  @GetMapping
  public RcsApplicationResponse getRcsApplication(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding
  ) {
    log.debug("GET /api/v1/admin/applications/rcs;");
    final var response = adminApiService.getRcsApplication(
        requestBinding.applicationId(),
        requestBinding.sectors()
    );

    log.debug("Get RCS application succeeded; {}", response);
    return response;
  }

  @PatchMapping("/{applicationId}/meta")
  public ApplicationResponse updateRcsApplication(
      @PathVariable("applicationId")
      @Uuid(message = "[Path Variable] {applicationId} must be UUID")
      @NotNull(message = "[Path Variable] {applicationId} must be given") final String applicationId,
      @RequestBody @Valid final UpdateApplicationRequest body
  ) {
    log.debug("PATCH /api/v1/admin/applications/rcs/{}/meta; body={}", applicationId, body);
    final var response = adminApiService.updateRcsApplication(
        applicationId,
        body.name(),
        body.description(),
        body.region(),
        body.sectors()
    );

    log.debug("Update RCS application succeeded; {}", response);

    return response;
  }

  @DeleteMapping("/{applicationId}")
  public void deleteApplication(
      @PathVariable("applicationId")
      @Uuid(message = "[Path Variable] {applicationId} must be UUID")
      @NotNull(message = "[Path Variable] {applicationId} must be given") final String applicationId) {
    log.debug("DELETE /api/v1/admin/applications/rcs/{};", applicationId);
    adminApiService.deleteRcsApplication(applicationId);

    log.debug("Delete RCS application succeeded");
  }

}
