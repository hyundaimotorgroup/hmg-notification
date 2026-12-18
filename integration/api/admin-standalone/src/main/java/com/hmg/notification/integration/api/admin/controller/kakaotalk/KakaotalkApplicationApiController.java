package com.hmg.notification.integration.api.admin.controller.kakaotalk;

import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.admin.model.communication.applications.ApplicationResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.UpdateApplicationRequest;
import com.hmg.notification.integration.api.admin.model.communication.applications.kakaotalk.KakaotalkApplicationWithChannelStatusResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.kakaotalk.RegisterKakaotalkApplicationRequest;
import com.hmg.notification.integration.api.admin.model.communication.applications.kakaotalk.UpdateKakaotalkApplicationChannelRequest;
import com.hmg.notification.integration.api.admin.service.AdminApiService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.Set;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/admin/applications/kakaotalk")
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_SECTORS_HEADER)})
public class KakaotalkApplicationApiController {

  private final AdminApiService adminApiService;

  public KakaotalkApplicationApiController(@NonNull final AdminApiService adminApiService) {
    this.adminApiService = adminApiService;
  }

  @PutMapping
  public ApplicationResponse registerKakaotalkApplication(
      @RequestBody @Valid final RegisterKakaotalkApplicationRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "PUT /api/v1/admin/applications/kakaotalk; requestBinding={} body={}",
        requestBinding,
        body);
    // TODO: Delete after fixing the sector bug
    final var sectors = CollectionUtils.isEmpty(body.sectors()) ? Set.of("ALL") : body.sectors();
    var response = adminApiService.registerKakaotalkApplication(
        body.productId(),
        body.payerId(),
        body.region(),
        body.vendorRegion(),
        body.name(),
        body.description(),
        body.channelId(),
        body.adminPhoneNumber(),
        body.categoryCode(),
        sectors);

    log.debug("Register kakaotalk application succeeded; {}", response);

    return response;
  }

  @GetMapping
  public KakaotalkApplicationWithChannelStatusResponse getKakaotalkApplication(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("GET /api/v1/admin/applications/kakaotalk requestBinding={}", requestBinding);

    final var response = adminApiService.getKakaotalkApplication(
        requestBinding.applicationId());

    log.debug("Get kakaotalk application with channel status succeeded; {}", response);

    return response;
  }

  @PostMapping("/{applicationId}/meta")
  public ApplicationResponse updateKakaotalkApplication(
      @PathVariable("applicationId") @Uuid(message = "[Path Variable] {applicationId} must be UUID") @NotNull(message = "[Path Variable] {applicationId} must be given") final String applicationId,
      @RequestBody @Valid UpdateApplicationRequest body) {
    log.debug("POST /api/v1/admin/applications/kakaotalk/{}/meta; body={}", applicationId, body);
    var response = adminApiService.updateKakaotalkApplication(
        applicationId,
        body.name(),
        body.description());

    log.debug("Update kakaotalk application succeeded; {}", response);

    return response;
  }

  @DeleteMapping("/{applicationId}")
  public void deleteApplication(
      @PathVariable("applicationId") @Uuid(message = "[Path Variable] {applicationId} must be UUID") @NotNull(message = "[Path Variable] {applicationId} must be given") final String applicationId) {
    log.debug("DELETE /api/v1/admin/applications/kakaotalk/{}", applicationId);
    adminApiService.deleteKakaotalkApplication(applicationId);

    log.debug("Delete kakaotalk application succeeded");
  }

  @PostMapping("/{applicationId}/channel")
  public ApplicationResponse updateApplicationChannel(
      @PathVariable("applicationId") @Uuid(message = "[Path Variable] {applicationId} must be UUID") @NotNull(message = "[Path Variable] {applicationId} must be given") final String applicationId,
      @RequestBody @Valid UpdateKakaotalkApplicationChannelRequest body) {
    log.debug("POST /api/v1/admin/applications/kakaotalk/{}/channel", applicationId);
    var response = adminApiService.updateKakaotalkApplicationChannel(
        applicationId,
        body.channelId(),
        body.adminPhoneNumber(),
        body.categoryCode());

    log.debug("Update kakaotalk application channel succeeded; {}", response);
    return response;
  }

  @PostMapping("/{applicationId}/channel/authenticate")
  public ApplicationResponse authenticateChannel(
      @PathVariable("applicationId") @Uuid(message = "[Path Variable] {applicationId} must be UUID") @NotNull(message = "[Path Variable] {applicationId} must be given") final String applicationId,
      @RequestBody @Valid String token) {
    log.debug("POST /api/v1/admin/applications/kakaotalk/{}/channel/token", applicationId);
    var response = adminApiService.authenticateKakaotalkApplicationChannel(applicationId, token);

    log.debug("Authenticate kakaotalk application channel token succeeded; {}", response);
    return response;
  }
}
