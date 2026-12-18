package com.hmg.notification.integration.api.pipeline.controller;

import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStatus;
import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.IpCheck;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.pipeline.model.communication.PipelineRecordEntryPageResponse;
import com.hmg.notification.integration.api.pipeline.model.communication.PipelineRecordEntrySearchRequest;
import com.hmg.notification.integration.api.pipeline.model.communication.PipelineRecordResponse;
import com.hmg.notification.integration.api.pipeline.model.communication.PipelineSendRequest;
import com.hmg.notification.integration.api.pipeline.model.communication.PipelineSendResponse;
import com.hmg.notification.integration.api.pipeline.service.PipelineApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import java.util.UUID;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/pipeline")
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_SECTORS_HEADER)})
public class PipelineSendController {

  private final PipelineApiService service;

  PipelineSendController(@NonNull final PipelineApiService service) {
    this.service = service;
  }

  @Tag(name = "send")
  @Operation(summary = "Send single pipeline")
  @PostMapping("/{pipelineId}/send")
  public PipelineSendResponse send(
      @PathVariable("pipelineId") @Uuid(message = "[Path Variable] {pipelineId} must be UUID") @NotNull(message = "[Path Variable] {pipelineId} must be given") final String pipelineId,
      @Valid @RequestBody final PipelineSendRequest body,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding,
      @RequestHeader(value = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER, required = false) final String apiKey) {
    log.debug("POST /api/v1/pipeline/{}/send requestBinding={} body={}", pipelineId, requestBinding, body);

    final var pipelineRecordDto = service.send(
        requestBinding.productId(),
        Objects.nonNull(apiKey) ? UUID.fromString(apiKey) : null,
        UUID.fromString(pipelineId),
        body.billingKey(),
        body.receiver(),
        body.parameters()
    );

    return PipelineSendResponse.builder()
        .recordId(pipelineRecordDto.id().toString())
        .status(pipelineRecordDto.pipelineRecordStatus())
        .build();
  }

  @Tag(name = "record")
  @Operation(summary = "Get pipeline record")
  @GetMapping("/records/{recordId}")
  @IpCheck
  public PipelineRecordResponse getRecord(
      @PathVariable("recordId")
      @Uuid(message = "[Path Variable] {recordId} must be UUID")
      @NotNull(message = "[Path Variable] {recordId} must be given") final String pipelineId,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug("GET /api/v1/pipeline/records/{} requestBinding={}", pipelineId, requestBinding);

    return service.getRecord(
        requestBinding.productId(),
        UUID.fromString(pipelineId)
    );
  }

  @Tag(name = "record")
  @Operation(summary = "Get pipeline entry page")
  @GetMapping("/record-entries")
  @IpCheck
  public PipelineRecordEntryPageResponse getRecordEntries(
      @Valid @NotNull final PipelineRecordEntrySearchRequest searchRequest,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug("GET /api/v1/pipeline/record-entries? requestBinding={}", requestBinding);

    final int page = searchRequest.page() == null ? 0 : searchRequest.page();
    final int size = searchRequest.size() == null ? 20 : searchRequest.size();

    return service.getRecordEntries(
        requestBinding.productId(),
        searchRequest.from(),
        searchRequest.to(),
        EnumUtils.getEnumIgnoreCase(PipelineRecordStatus.class, searchRequest.status(), null),
        searchRequest.recordId() != null ? UUID.fromString(searchRequest.recordId()) : null,
        searchRequest.pipelineId() != null ? UUID.fromString(searchRequest.pipelineId()) : null,
        searchRequest.pipelineName(),
        searchRequest.phoneNumber(),
        searchRequest.billingKey(),
        page,
        size
    );
  }
}
