package com.hmg.notification.integration.api.v2.rcs;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.v2.rcs.model.RcsSendResponse;
import com.hmg.notification.integration.api.v2.rcs.model.RcsSendSingleRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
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
@RequestMapping("/api/v2/send/rcs")
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER)})
public class RcsSendController {

  private final RcsApiService service;

  RcsSendController(@NonNull final RcsApiService service) {
    this.service = service;
  }

  @Tag(name = "send")
  @Operation(summary = "Send single RCS")
  @PostMapping(value = "/single/templates/{templateId}",
      consumes = APPLICATION_JSON_VALUE + ";charset=UTF-8",
      produces = APPLICATION_JSON_VALUE)
  public RcsSendResponse sendSingle(
      @PathVariable("templateId")
      @Uuid(message = "[Path Variable] {templateId} must be UUID")
      @NotNull(message = "[Path Variable] {templateId} must be given") final String templateId,
      @RequestBody @Valid final RcsSendSingleRequest body,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug("POST /api/v2/send/rcs/single/templates/{} requestBinding={} body={}", templateId, requestBinding, body);

    final var response = service.sendSingle(
        requestBinding.applicationId(),
        UUID.fromString(templateId),
        body.recipientNumber(),
        body.parameters(),
        body.trackingKey(),
        body.idempotencyKey());

    log.debug("Send single RCS succeeded; {}", response);

    return response;
  }
}
