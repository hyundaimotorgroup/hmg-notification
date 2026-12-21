package com.hmg.notification.integration.api.admin.controller.admin;

import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.admin.model.communication.billing.BillingHistoryResponse;
import com.hmg.notification.integration.api.admin.model.communication.billing.BillingKeyPlatformSearchRequest;
import com.hmg.notification.integration.api.admin.model.communication.billing.BillingKeyResponse;
import com.hmg.notification.integration.api.admin.model.communication.billing.BillingKeySearchRequest;
import com.hmg.notification.integration.api.admin.model.communication.billing.BillingKeysPlatformResponse;
import com.hmg.notification.integration.api.admin.model.communication.billing.BillingKeysResponse;
import com.hmg.notification.integration.api.admin.model.communication.billing.DeleteBillingKeyRequest;
import com.hmg.notification.integration.api.admin.model.communication.billing.RegisterBillingKeyRequest;
import com.hmg.notification.integration.api.admin.model.enumerate.BillingHistorySearchType;
import com.hmg.notification.integration.api.admin.service.BillingApiService;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.io.IOException;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@Tag(name = "Billing")
@RequestMapping("/api/v1/admin/billing")
@SecurityRequirements(
    {
        @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
        @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER),
        @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_SECTORS_HEADER)})
public class BillingApiController {

  private final BillingApiService billingService;

  public BillingApiController(
      @NonNull final BillingApiService billingService) {
    this.billingService = billingService;
  }

  @GetMapping
  public BillingKeysResponse getBillingKeys(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding,
      @NotNull @Valid final BillingKeySearchRequest searchRequest
  ) {
    log.debug(
        "GET /api/v1/admin/billing; requestBinding={} searchRequest={}",
        requestBinding,
        searchRequest);

    return billingService.getBillingKeys(requestBinding.productId(), searchRequest);
  }

  @Hidden
  @GetMapping("/platform")
  public BillingKeysPlatformResponse getBillingKeysPlatform(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding,
      @Valid final BillingKeyPlatformSearchRequest searchRequest
  ) {
    log.debug(
        "GET /api/v1/admin/billing/platform; requestBinding={}; searchRequest={}",
        requestBinding,
        searchRequest);

    if (requestBinding.isApi()) {
      throw AdminException.of(
          "This API is not allowed for API keys",
          ErrorType.BILLING_KEY_API_IS_NOT_ALLOWED);
    }

    return billingService.getBillingKeysPlatform(searchRequest);
  }

  @Hidden
  @PostMapping
  public BillingKeyResponse registerBillingKeys(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding,
      @RequestBody @Valid final RegisterBillingKeyRequest body
  ) {
    log.debug("POST /api/v1/admin/billing; requestBinding={} body={}", requestBinding, body);

    if (requestBinding.isApi()) {
      throw AdminException.of(
          "This API is not allowed for API keys",
          ErrorType.BILLING_KEY_API_IS_NOT_ALLOWED);
    }

    return billingService.registerBillingKeys(requestBinding.productId(), body);
  }

  @Hidden
  @DeleteMapping
  public void deleteBillingKeys(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding,
      @RequestBody @Valid final DeleteBillingKeyRequest body) {
    log.debug("DELETE /api/v1/admin/billing; requestBinding={}; body={}", requestBinding, body);

    if (requestBinding.isApi()) {
      throw AdminException.of(
          "This API is not allowed for API keys",
          ErrorType.BILLING_KEY_API_IS_NOT_ALLOWED);
    }

    billingService.deleteBillingKeys(requestBinding.productId(), body);
  }

  @Hidden
  @GetMapping(value = "/history/all", produces = MediaType.APPLICATION_JSON_VALUE)
  public BillingHistoryResponse getBillsOfAllProducts(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding,
      @RequestParam("kind") final BillingHistorySearchType kind,
      @RequestParam(value = "value", required = false) final String value,
      @RequestParam("month") final String month) {
    log.debug(
        "GET /api/v1/admin/billing/history/all?kind={}&value={}&month={}; requestBinding={}", kind,
        value, month, requestBinding);

    if (requestBinding.isApi()) {
      throw AdminException.of(
          "This API is not allowed for API keys",
          ErrorType.BILLING_KEY_API_IS_NOT_ALLOWED);
    }

    return billingService.getBills(kind, value, month);
  }

  @Hidden
  @GetMapping("/history")
  public BillingHistoryResponse getBills(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding,
      @RequestParam("month") final String month) {
    log.debug("GET /api/v1/admin/billing/history; requestBinding={}", requestBinding);

    return billingService.getBills(requestBinding.productId(), month);
  }

  @Hidden
  @GetMapping(value = "/history/all", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
  public void getBillsExcel(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding,
      @RequestParam("month") final String month,
      final HttpServletResponse response) {
    log.debug("GET /api/v1/admin/billing/history/all/excel; requestBinding={}", requestBinding);

    if (requestBinding.isApi()) {
      throw AdminException.of(
          "This API is not allowed for API keys",
          ErrorType.BILLING_KEY_API_IS_NOT_ALLOWED);
    }

    response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    response.setHeader("Content-Disposition", "attachment; filename=hmg-notification-bills-" + month + ".xlsx");
    response.setHeader("Set-Cookie", "fileDownload=true; path=/");
    try (final var xssfWorkbook = billingService.getBillsExcel(month);
        final var os = response.getOutputStream()) {
      xssfWorkbook.write(os);
      os.flush();
    } catch (final IOException e) {
      throw AdminException.of(
          "Failed to get excel of billing", ErrorType.BILLING_GET_HISTORY_ERROR, e);
    }

  }
}
