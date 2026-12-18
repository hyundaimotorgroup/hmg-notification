package com.hmg.notification.integration.api.kakaotalk.controller.event;

import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.kakaotalk.model.communication.event.RegisterSubscriptionRequest;
import com.hmg.notification.integration.api.kakaotalk.model.communication.event.SubscriptionResponse;
import com.hmg.notification.integration.api.kakaotalk.service.EventSubscriptionApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
@RequestMapping("/api/v2/management/subscription/settings")
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER)})
@RequiredArgsConstructor
public class EventSubscriptionController {

  private final EventSubscriptionApiService service;

  @Tag(name = "subscription")
  @Operation(summary = "Register subscription")
  @PostMapping
  public SubscriptionResponse registerSubscription(
      @RequestBody @Valid @NotNull final RegisterSubscriptionRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding
  ) {
    log.debug("POST /api/v2/management/subscription/settings requestBinding={}, body={}", requestBinding, body);

    final var response = service.registerSubscription(
        requestBinding.productId(),
        body
    );

    log.debug("Register subscription event succeeded; {}", response);
    return response;
  }

  @Tag(name = "subscription")
  @Operation(summary = "Get subscription")
  @GetMapping
  public List<SubscriptionResponse> getSubscriptions(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding
  ) {
    log.debug("GET /api/v2/management/subscription/settings requestBinding={}", requestBinding);

    final var response = service.getSubscriptions(requestBinding.productId());

    log.debug("Get subscription event succeeded: {}", response);
    return response;
  }

  @Tag(name = "subscription")
  @Operation(summary = "Delete subscription")
  @DeleteMapping("/{subscriptionId}")
  public void deleteSubscription(
      @PathVariable @NotNull final Integer subscriptionId,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding
  ) {
    log.debug("DELETE /api/v2/management/subscription/settings/{} requestBinding={}", subscriptionId, requestBinding);

    service.deleteSubscription(requestBinding.productId(), subscriptionId);

    log.debug("Delete subscription succeeded;");
  }

  @Tag(name = "subscription")
  @Operation(summary = "Unsubscribe")
  @PutMapping(value = "/{subscriptionId}/unsubscribe")
  public void unsubscribe(
      @PathVariable @NotNull final Integer subscriptionId,
      @RequestAttribute("RequestBinding")  final RequestBinding requestBinding
  ) {
    log.debug("PUT /api/v2/management/subscription/settings/{}/unsubscribe requestBinding={}", subscriptionId, requestBinding);

    service.unsubscribe(requestBinding.productId(), subscriptionId);

    log.debug("Unsubscribe succeeded;");
  }

  @Tag(name = "subscription")
  @Operation(summary = "Subscribe")
  @PutMapping(value = "/{subscriptionId}/subscribe")
  public void subscribe(
      @PathVariable @NotNull final Integer subscriptionId,
      @RequestAttribute("RequestBinding")  final RequestBinding requestBinding
  ) {
    log.debug("PUT /api/v2/management/subscription/settings/{}/subscribe requestBinding={}", subscriptionId, requestBinding);

    service.subscribe(requestBinding.productId(), subscriptionId);

    log.debug("Subscribe succeeded;");
  }
}
