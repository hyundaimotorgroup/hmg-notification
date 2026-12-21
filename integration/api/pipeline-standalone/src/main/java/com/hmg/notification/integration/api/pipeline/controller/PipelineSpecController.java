package com.hmg.notification.integration.api.pipeline.controller;

import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.pipeline.model.communication.PipelineSpecPageResponse;
import com.hmg.notification.integration.api.pipeline.model.communication.PipelineSpecRequest;
import com.hmg.notification.integration.api.pipeline.model.communication.PipelineSpecResponse;
import com.hmg.notification.integration.api.pipeline.service.PipelineApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@Tag(name = "spec")
@RequestMapping("/api/v1/pipeline/spec")
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_SECTORS_HEADER)})
public class PipelineSpecController {

  private final PipelineApiService service;

  PipelineSpecController(@NonNull final PipelineApiService service) {
    this.service = service;
  }

  @Operation(summary = "Create single pipeline specification")
  @PostMapping
  public PipelineSpecResponse create(
      @Valid @RequestBody final PipelineSpecRequest body,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug("POST /api/v1/pipeline/spec requestBinding={} body={}", requestBinding, body);
    final var response = service.createSpec(requestBinding.productId(), body);

    log.debug("Create pipeline spec succeeded; {}", response);

    return response;
  }

  @Operation(summary = "Get single pipeline specification")
  @GetMapping("/{pipelineId}")
  public PipelineSpecResponse get(
      @PathVariable("pipelineId") @Uuid(message = "[Path Variable] {pipelineId} must be UUID") @NotNull(message = "[Path Variable] {pipelineId} must be given") final String pipelineId,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug("GET /api/v1/pipeline/spec/{} requestBinding={}", pipelineId, requestBinding);
    final var response = service.getSpec(requestBinding.productId(), pipelineId);

    log.debug("Get pipeline spec succeeded; {}", response);

    return response;
  }

  @Operation(summary = "Get pipeline specification meta list")
  @GetMapping
  public PipelineSpecPageResponse getPipelineMetaList(
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding,
      @RequestParam(name = "page", defaultValue = "0") int page,
      @RequestParam(name = "size", defaultValue = "20") int size) {
    log.debug("GET /api/v1/pipeline/spec requestBinding={} ", requestBinding);
    final var response = service.getSpecMetaList(requestBinding.productId(), page, size);

    log.debug("Get pipeline spec meta list succeeded");

    return response;
  }

  @Operation(summary = "Update single pipeline specification")
  @PostMapping("/{pipelineId}")
  public PipelineSpecResponse update(
      @PathVariable("pipelineId") @Uuid(message = "[Path Variable] {pipelineId} must be UUID") @NotNull(message = "[Path Variable] {pipelineId} must be given") final String pipelineId,
      @Valid @RequestBody final PipelineSpecRequest body,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v1/pipeline/spec/{} requestBinding={} body={}",
        pipelineId,
        requestBinding,
        body);
    final var response = service.updateSpec(requestBinding.productId(), pipelineId, body);

    log.debug("Update pipeline spec succeeded; {}", response);

    return response;
  }

  @Operation(summary = "Delete single pipeline specification")
  @DeleteMapping("/{pipelineId}")
  public void delete(
      @PathVariable("pipelineId") @Uuid(message = "[Path Variable] {pipelineId} must be UUID") @NotNull(message = "[Path Variable] {pipelineId} must be given") final String pipelineId,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug("DELETE /api/v1/pipeline/spec/{} requestBinding={}", pipelineId, requestBinding);
    service.deleteSpec(requestBinding.productId(), pipelineId);

    log.debug("Delete pipeline spec succeeded");
  }
}
