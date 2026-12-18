package com.hmg.notification.integration.api.sms.controller;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsOptOutType;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.SmsException;
import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.sms.model.communication.setting.advertisement.AdvertisementOptOutSettingRequest;
import com.hmg.notification.integration.api.sms.model.communication.setting.advertisement.AdvertisementOptOutSettingResponse;
import com.hmg.notification.integration.api.sms.model.communication.setting.advertisement.AdvertisementSettingResponse;
import com.hmg.notification.integration.api.sms.model.communication.setting.webhook.RegisterEndpointRequest;
import com.hmg.notification.integration.api.sms.model.communication.setting.webhook.WebhookEndpointResponse;
import com.hmg.notification.integration.api.sms.service.SmsApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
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

@Slf4j
@RestController
@RequestMapping("/api/v1/sms/settings")
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER)})
public class SettingsApiController {

  private final SmsApiService service;

  SettingsApiController(final SmsApiService service) {
    this.service = service;
  }

  @Tag(name = "webhook")
  @Operation(summary = "Register webhook endpoint")
  @PostMapping(value = "/webhook/endpoints", consumes = APPLICATION_JSON_VALUE +
      ";charset=UTF-8", produces = APPLICATION_JSON_VALUE)
  public WebhookEndpointResponse registerWebhookEndpoint(
      @RequestBody @Valid @NotNull final RegisterEndpointRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v1/sms/settings/webhook/endpoints requestBinding={} body={}",
        requestBinding,
        body);
    final var response = service.registerWebhookEndpoint(
        requestBinding.productId(),
        body.eventType(),
        body.url());

    log.debug("Register webhook endpoint succeeded; {}", response);

    return response;
  }

  @Tag(name = "webhook")
  @Operation(summary = "Get webhook endpoints")
  @GetMapping(value = "/webhook/endpoints", produces = APPLICATION_JSON_VALUE)
  public List<WebhookEndpointResponse> getWebhookEndpoints(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("GET /api/v1/sms/settings/webhook/endpoints requestBinding={}", requestBinding);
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
        "DELETE /api/v1/sms/settings/webhook/endpoints/{} requestBinding={}",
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
        "PUT /api/v1/sms/settings/webhook/endpoints/{}/enable requestBinding={}",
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
        "PUT /api/v1/sms/settings/webhook/endpoints/{}/disable requestBinding={}",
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
        "POST /api/v1/sms/settings/webhook/endpoint/validate requestBinding={} body={}",
        requestBinding,
        body);
    service.validateWebhookEndpoint(requestBinding.productId(), body.eventType(), body.url());

    log.debug("Validate webhook endpoint succeeded");
  }

  @Tag(name = "advertisement")
  @Operation(summary = "Enable advertisement setting")
  @PostMapping(value = "/advertisement")
  public AdvertisementSettingResponse enableAdvertisement(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v1/sms/settings/advertisement requestBinding={}",
        requestBinding);
    final var response = service.enableAdvertisementSetting(requestBinding.productId());

    log.debug("Enable advertisement setting succeeded; {}", response);

    return response;
  }

  @Tag(name = "advertisement")
  @Operation(summary = "Disable advertisement setting")
  @DeleteMapping(value = "/advertisement")
  public AdvertisementSettingResponse disableAdvertisement(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "DELETE /api/v1/sms/settings/advertisement requestBinding={}",
        requestBinding);
    final var response = service.disableAdvertisementSetting(requestBinding.productId());

    log.debug("Disable advertisement setting succeeded; {}", response);

    return response;
  }

  @Tag(name = "advertisement")
  @Operation(summary = "Add opt-out number")
  @PostMapping(value = "/advertisement/opt-out")
  public AdvertisementOptOutSettingResponse addOptOut(
      @RequestBody @Valid @NotNull final AdvertisementOptOutSettingRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v1/sms/settings/advertisement/opt-out requestBinding={} body={}",
        requestBinding,
        body);

    if (!body.number().startsWith("080")) {
      throw SmsException.of(
          "Opt-out number must be starting with 080",
          ErrorType.SMS_SETTINGS_ADVERTISEMENT_OPT_OUT_INVALID_KR_ERROR);
    }

    final var response = service.registerAdvertisementOptOutSetting(
        requestBinding.productId(),
        body.advertisementSettingId(),
        body.type(),
        body.number());

    log.debug("Add opt-out setting succeeded; {}", response);

    return response;
  }

  @Tag(name = "advertisement")
  @Operation(summary = "Delete opt-out number")
  @DeleteMapping(value = "/advertisement/opt-out/{advertisementOptOutSettingId}")
  public void deleteOptOut(
      @PathVariable("advertisementOptOutSettingId") @NotNull final Long advertisementOptOutSettingId,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "DELETE /api/v1/sms/settings/advertisement/opt-out/{} requestBinding={}",
        advertisementOptOutSettingId,
        requestBinding);
    service.deleteAdvertisementOptOutSetting(
        requestBinding.productId(),
        advertisementOptOutSettingId);

    log.debug("Delete opt-out setting succeeded");
  }

  @Tag(name = "advertisement")
  @Operation(summary = "Get advertisement setting")
  @GetMapping(value = "/advertisement")
  public AdvertisementSettingResponse getAdvertisement(
      @RequestParam(value = "type", required = false) @Enum(message = "[Query parameter] {type} must be one of EXTERNAL, NHN", setDefaultValue = true, clazz = SmsOptOutType.class) final String type,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("GET /api/v1/sms/settings/advertisement requestBinding={}", requestBinding);
    final var response = service.getAdvertisementSetting(requestBinding.productId(), type);

    log.debug("Get advertisement setting succeeded; {}", response);

    return response;
  }

}
