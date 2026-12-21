package com.hmg.notification.integration.api.admin.controller.admin;

import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.admin.model.communication.applications.TypedApplicationResponse;
import com.hmg.notification.integration.api.admin.model.communication.product.ProductListResponse;
import com.hmg.notification.integration.api.admin.model.communication.product.ProductResponse;
import com.hmg.notification.integration.api.admin.model.communication.product.RegisterProductRequest;
import com.hmg.notification.integration.api.admin.model.communication.product.UpdateProductRequest;
import com.hmg.notification.integration.api.admin.service.AdminApiService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/admin/products")
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_SECTORS_HEADER)})
public class ProductApiController {

  private final AdminApiService adminApiService;

  public ProductApiController(@NonNull final AdminApiService adminApiService) {
    this.adminApiService = adminApiService;
  }

  @PostMapping
  public ProductResponse registerProduct(@RequestBody @Valid final RegisterProductRequest body) {
    log.debug("PUT /api/v1/admin/products; body={}", body);
    var response = adminApiService.registerProduct(body.name(), body.description(), body.phase(), body.corpNo(), body.gmdmCode());

    log.debug("Registration succeeded; {}", response);

    return response;
  }

  @PatchMapping("/{productId}/meta")
  public ProductResponse updateProduct(
      @PathVariable("productId")
      @Uuid(message = "[Path Variable] {productId} must be UUID")
      @NotNull(message = "[Path Variable] {productId} must be given") final String productId,
      @RequestBody @Valid final UpdateProductRequest body) {
    log.debug("POST /api/v1/admin/products/{}/meta; body={}", productId, body);
    var response = adminApiService.updateProductMeta(productId, body.name(), body.description(), body.corpNo(), body.gmdmCode());

    log.debug("Update product succeeded; {}", response);

    return response;
  }

  @DeleteMapping("/{productId}")
  public ProductResponse deleteProduct(
      @PathVariable("productId")
      @Uuid(message = "[Path Variable] {productId} must be UUID")
      @NotNull(message = "[Path Variable {productId} must be given") final String productId) {
    log.debug("DELETE /api/v1/admin/products/{}", productId);
    var response = adminApiService.deleteProduct(productId);

    log.debug("Delete product succeeded; {}", productId);

    return response;
  }

  @GetMapping
  public ProductListResponse getProducts(
      @RequestParam(value = "productIds", required = false) final List<@Uuid(message = "[Request Param] {productIds} must be UUID") String> productIds,
      @RequestParam(value = "corpNo", required = false) final String corpNo) {
    log.debug("GET /api/v1/admin/products?productIds={}&corpNp={}", productIds, corpNo);
    var response = adminApiService.getAllProducts(productIds, corpNo);

    log.debug("Get all products succeeded; {}", response);

    return response;
  }

  @GetMapping("/applications")
  public List<TypedApplicationResponse> getExpensiveApplications(
      @RequestParam("productId")
      @Uuid(message = "[Request Param] {productId} must be UUID")
      @NotNull(message = "[Request Param] {productId} must be given") final String productId,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "GET /api/v1/admin/applications?productId={} requestBinding={}",
        productId,
        requestBinding);
    var response = adminApiService.getAllApplications(productId);

    log.debug("Get all applications expensively; {}", response);

    return response;
  }

  @PostMapping("/{productId}/applications/{applicationId}/api-keys")
  public String generateProductApiKeys(
      @PathVariable("productId")
      @Uuid(message = "[Path Variable] {productId} must be UUID")
      @NotNull(message = "[Path Variable] {productId} must be given") final String productId,
      @PathVariable("applicationId")
      @Uuid(message = "[Path Variable] {applicationId} must be UUID")
      @NotNull(message = "[Path Variable] {applicationId} must be given") final String applicationId) {
    log.debug("PUT /api/v1/admin/products/{}/applications/{}api-keys", productId, applicationId);
    var response = adminApiService.generateApiKey(productId, applicationId);

    log.debug("Generate api key succeeded; {}", response);

    return response;
  }

  @PatchMapping("/{productId}/api-keys/{apiKey}/activate")
  public void activateProductApiKey(
      @PathVariable("productId")
      @Uuid(message = "[Path Variable] {productId} must be UUID")
      @NotNull(message = "[Path Variable] {productId} must be given") final String productId,
      @PathVariable("apiKey")
      @Uuid(message = "[Path Variable] {apiKey} must be UUID")
      @NotNull(message = "[Path Variable] {apiKey} must be given") final String apiKey) {
    log.debug("POST /api/v1/admin/products/{}/api-keys/{}/activate", productId, apiKey);
    adminApiService.activateApiKey(productId, apiKey);

    log.debug("Activate api key succeeded");
  }

  @PatchMapping("/{productId}/api-keys/{apiKey}/deactivate")
  public void deactivateProductApiKey(
      @PathVariable("productId")
      @Uuid(message = "[Path Variable] {productId} must be UUID")
      @NotNull(message = "[Path Variable] {productId} must be given") final String productId,
      @PathVariable("apiKey")
      @Uuid(message = "[Path Variable] {apiKey} must be UUID")
      @NotNull(message = "[Path Variable] {apiKey} must be given") final String apiKey) {
    log.debug("POST /api/v1/admin/products/{}/api-keys/{}/activate", productId, apiKey);
    adminApiService.deactivateApiKey(productId, apiKey);

    log.debug("Activate api key succeeded");
  }
}
