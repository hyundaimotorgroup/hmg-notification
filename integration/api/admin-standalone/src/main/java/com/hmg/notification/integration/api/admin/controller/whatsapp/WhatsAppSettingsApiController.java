package com.hmg.notification.integration.api.admin.controller.whatsapp;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppWebhookEventType;
import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.admin.model.communication.webhook.RegisterEndpointRequest;
import com.hmg.notification.integration.api.admin.model.communication.webhook.WebhookEndpointResponse;
import com.hmg.notification.integration.api.admin.service.WhatsAppAdminApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// TODO: delete - migrated to kakaotalk-standalone
@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v2/management/whatsapp/settings")
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER)})
public class WhatsAppSettingsApiController {

  private final WhatsAppAdminApiService service;

  @Tag(name = "webhook")
  @Operation(summary = "Register webhook endpoint")
  @PostMapping(value = "/webhook/endpoints", consumes = APPLICATION_JSON_VALUE +
      ";charset=UTF-8", produces = APPLICATION_JSON_VALUE)
  public WebhookEndpointResponse registerWebhookEndpoint(
      @RequestBody @Valid @NotNull final RegisterEndpointRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v2/management/whatsapp/settings/webhook/endpoints requestBinding={} body={}",
        requestBinding,
        body);
    final var response = service.registerWebhookEndpoint(
        requestBinding.productId(),
        EnumUtils.getEnum(WhatsAppWebhookEventType.class, body.eventType()),
        body.url());

    log.debug("Register webhook endpoint succeeded; {}", response);

    return response;
  }

  @Tag(name = "webhook")
  @Operation(summary = "Get webhook endpoints")
  @GetMapping(value = "/webhook/endpoints", produces = APPLICATION_JSON_VALUE)
  public List<WebhookEndpointResponse> getWebhookEndpoints(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("GET /api/v2/management/whatsapp/settings/webhook/endpoints requestBinding={}", requestBinding);
    final var response = service.getWebhookEndpoints(requestBinding.productId());

    log.debug("Get webhook endpoints succeeded; {}", response);

    return response;
  }

  @Tag(name = "webhook")
  @Operation(summary = "Delete webhook endpoint")
  @DeleteMapping(value = "/webhook/endpoints/{endpointId}", produces = APPLICATION_JSON_VALUE)
  public void deleteWebhookEndpoint(
      @PathVariable @NotNull final Integer endpointId,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "DELETE /api/v2/management/whatsapp/settings/webhook/endpoints/{} requestBinding={}",
        endpointId,
        requestBinding);
    service.deleteWebhookEndpoint(requestBinding.productId(), endpointId);

    log.debug("Delete webhook endpoint succeeded");
  }

  @Tag(name = "webhook")
  @Operation(summary = "Enable webhook endpoint")
  @PutMapping(value = "/webhook/endpoints/{endpointId}/enable", produces = APPLICATION_JSON_VALUE)
  public void enableWebhookEndpoint(
      @PathVariable @NotNull final Integer endpointId,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "PUT /api/v2/management/whatsapp/settings/webhook/endpoints/{}/enable requestBinding={}",
        endpointId,
        requestBinding);
    service.enableWebhookEndpoint(requestBinding.productId(), endpointId);

    log.debug("Enable webhook endpoint succeeded");
  }

  @Tag(name = "webhook")
  @Operation(summary = "Disable webhook endpoint")
  @PutMapping(value = "/webhook/endpoints/{endpointId}/disable", produces = APPLICATION_JSON_VALUE)
  public void disableWebhookEndpoint(
      @PathVariable @NotNull final Integer endpointId,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "PUT /api/v2/management/whatsapp/settings/webhook/endpoints/{}/disable requestBinding={}",
        endpointId,
        requestBinding);
    service.disableWebhookEndpoint(requestBinding.productId(), endpointId);

    log.debug("Disable webhook endpoint succeeded");
  }

  @Tag(name = "webhook")
  @Operation(summary = "Validate webhook endpoint")
  @PostMapping(value = "/webhook/endpoint/validate", produces = APPLICATION_JSON_VALUE)
  public void validateWebhookEndpoint(
      @RequestBody @Valid @NotNull final RegisterEndpointRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v2/management/whatsapp/settings/webhook/endpoint/validate requestBinding={} body={}",
        requestBinding,
        body);
    service.validateWebhookEndpoint(requestBinding.productId(), EnumUtils.getEnum(WhatsAppWebhookEventType.class, body.eventType()), body.url());

    log.debug("Validate webhook endpoint succeeded");
  }

}
