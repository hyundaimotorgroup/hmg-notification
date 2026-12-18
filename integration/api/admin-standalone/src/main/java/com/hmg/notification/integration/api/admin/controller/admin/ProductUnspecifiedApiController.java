package com.hmg.notification.integration.api.admin.controller.admin;

import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.admin.model.communication.vendor.VendorPayerListResponse;
import com.hmg.notification.integration.api.admin.model.communication.vendor.VendorPayerRequest;
import com.hmg.notification.integration.api.admin.model.communication.vendor.VendorPayerResponse;
import com.hmg.notification.integration.api.admin.service.AdminApiService;
import jakarta.validation.Valid;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/admin/unchecked")
public class ProductUnspecifiedApiController {

  private final AdminApiService adminApiService;

  @GetMapping("/vendor-payers")
  public VendorPayerListResponse getVendorTypes(
      @RequestParam(value = "notificationType", required = false)
      @Enum(message = "[Query Parameter] {notificationType} must be one of @NotificationType", clazz = NotificationType.class, setDefaultValue = true) final String notificationType,
      @RequestParam(value = "applicationRegion", required = false)
      @Enum(message = "[Query Parameter] {applicationRegion} must be one of @ApplicationRegion", clazz = ApplicationRegion.class, setDefaultValue = true) final String applicationRegion,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("GET /api/v1/admin/unchecked/vendor-payers?notificationType={}&applicationRegion={}; requestBinding={}",
        notificationType,
        applicationRegion,
        requestBinding);

    if (requestBinding.isApi()) {
      throw AdminException.of(ErrorType.ADMIN_HMG_NOT_SUPPORTED_ERROR);
    }

    final var response = adminApiService.getVendorPayers(notificationType, applicationRegion);

    log.debug("Get all vendor payers succeeded; {}", response);

    return response;
  }

  @GetMapping("/vendor-payers/{payerId}")
  public VendorPayerResponse getVendorType(
      @PathVariable("payerId") final Long payerId,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("GET /api/v1/admin/unchecked/vendor-payers/{}; requestBinding={}",
        payerId,
        requestBinding);

    if (requestBinding.isApi()) {
      throw AdminException.of(ErrorType.ADMIN_HMG_NOT_SUPPORTED_ERROR);
    }

    final var response = adminApiService.getVendorPayer(payerId);

    log.debug("Get all vendor payers succeeded; {}", response);

    return response;
  }

  @PostMapping("/vendor-payers")
  public VendorPayerResponse addVendorType(
      @RequestBody @Valid VendorPayerRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("POST /api/v1/admin/unchecked/vendor-payers; requestBinding={}", requestBinding);

    if (requestBinding.isApi()) {
      throw AdminException.of(ErrorType.ADMIN_HMG_NOT_SUPPORTED_ERROR);
    }

    final var response = adminApiService.insertVendorPayer(body);

    log.debug("Insert vendor payer succeeded; {}", response);

    return response;
  }

  @PutMapping("/vendor-payers/{payerId}")
  public VendorPayerResponse updateVendorType(
      @PathVariable("payerId") final Long payerId,
      @RequestBody @Valid final VendorPayerRequest body,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("PUT /api/v1/admin/unchecked/vendor-payers/{}; requestBinding={} body={}",
        payerId,
        requestBinding,
        body);

    if (requestBinding.isApi()) {
      throw AdminException.of(ErrorType.ADMIN_HMG_NOT_SUPPORTED_ERROR);
    }

    final var response = adminApiService.updateVendorPayer(payerId, body);

    log.debug("Update vendor payer succeeded; {}", response);

    return response;
  }

  @DeleteMapping("/vendor-payers/{payerId}")
  public void deleteVendorType(
      @PathVariable("payerId") final Long payerId,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug("DELETE /api/v1/admin/unchecked/vendor-payers/{}; requestBinding={}",
        payerId,
        requestBinding);

    if (requestBinding.isApi()) {
      throw AdminException.of(ErrorType.ADMIN_HMG_NOT_SUPPORTED_ERROR);
    }

    adminApiService.deleteVendorPayer(payerId);

    log.debug("Delete vendor payer succeeded; {}", payerId);
  }

}
