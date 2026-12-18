package com.hmg.notification.integration.api.kakaotalk.mapper;

import com.hmg.notification.base.common.dto.admin.model.applications.rcs.RcsApplicationResult;
import com.hmg.notification.base.common.dto.rcs.model.record.RcsRecordResult;
import com.hmg.notification.base.common.dto.rcs.model.setting.RcsWebhookEndpointResult;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsTemplateResult;
import com.hmg.notification.base.domain.rcs.template.model.dto.RcsTemplateDetailDto;
import com.hmg.notification.integration.api.kakaotalk.model.management.rcs.record.GetRcsRecordMaskedSingleResponse;
import com.hmg.notification.integration.api.kakaotalk.model.management.rcs.record.GetRcsRecordUnmaskedSingleResponse;
import com.hmg.notification.integration.api.kakaotalk.model.management.rcs.sender.RcsSenderResponse;
import com.hmg.notification.integration.api.kakaotalk.model.management.rcs.template.RcsTemplateDetailResponse;
import com.hmg.notification.integration.api.kakaotalk.model.management.rcs.template.RcsTemplateResponse;
import com.hmg.notification.integration.api.kakaotalk.model.management.webhook.WebhookEndpointResponse;
import java.util.Objects;

public final class RcsCommunicationMapper {

  private RcsCommunicationMapper() {
  }

  public static RcsTemplateResponse toResponse(final RcsTemplateResult result) {
    return RcsTemplateResponse.builder()
        .templateId(result.entryId())
        .productId(result.productId())
        .name(result.name())
        .label(result.label())
        .description(result.description())
        .content(result.content())
        .createdAt(result.createdAt())
        .createdBy(result.createdBy())
        .updatedAt(result.updatedAt())
        .updatedBy(result.updatedBy())
        .build();
  }

  public static RcsTemplateDetailResponse toDetailResponse(final RcsTemplateDetailDto dto) {
    return RcsTemplateDetailResponse.builder()
        .templateId(dto.entryId())
        .productId(dto.productId())
        .name(dto.name())
        .label(dto.label())
        .description(dto.description())
        .content(dto.content())
        .createdAt(dto.createdAt())
        .createdBy(dto.createdBy())
        .updatedAt(dto.updatedAt())
        .updatedBy(dto.updatedBy())
        .build();
  }

  public static RcsSenderResponse toSenderResponse(final RcsApplicationResult application) {
    return RcsSenderResponse.builder()
        .productId(Objects.toString(application.productId(), null))
        .applicationId(Objects.toString(application.applicationId(), null))
        .region(application.applicationRegion())
        .name(application.name())
        .description(application.description())
        .senderNumber(application.sender())
        .brand(application.brand())
        .useCase(application.useCase())
        .createdAt(application.createdAt())
        .createdBy(application.createdBy())
        .updatedAt(application.updatedAt())
        .updatedBy(application.updatedBy())
        .build();
  }

  public static WebhookEndpointResponse toWebhookResponse(final RcsWebhookEndpointResult endpoint) {
    return WebhookEndpointResponse.builder()
        .endpointId(endpoint.endpointId())
        .productId(Objects.toString(endpoint.productId(), null))
        .eventType(Objects.toString(endpoint.eventType(), null))
        .url(endpoint.url())
        .enabled(endpoint.enabled())
        .createdAt(endpoint.createdAt())
        .createdBy(endpoint.createdBy())
        .updateAt(endpoint.updatedAt())
        .updatedBy(endpoint.updatedBy())
        .build();
  }

  public static GetRcsRecordMaskedSingleResponse toMaskedResponse(final RcsRecordResult result) {
    return new GetRcsRecordMaskedSingleResponse(
        result.entryId(),
        result.globalUniqueId(),
        result.sender(),
        result.recipientNumber(),
        result.templateId(),
        result.templateName(),
        result.trackingKey(),
        result.idempotencyKey(),
        result.status(),
        result.submittedAt(),
        result.requestedAt(),
        result.deliveredAt(),
        result.failedAt(),
        result.seenAt(),
        result.createdAt(),
        result.createdBy(),
        result.failedReason());
  }

  public static GetRcsRecordUnmaskedSingleResponse toUnmaskedResponse(final RcsRecordResult result) {
    return new GetRcsRecordUnmaskedSingleResponse(
        result.entryId(),
        result.globalUniqueId(),
        result.sender(),
        result.recipientNumber(),
        result.templateId(),
        result.templateName(),
        result.trackingKey(),
        result.idempotencyKey(),
        result.status(),
        result.submittedAt(),
        result.requestedAt(),
        result.deliveredAt(),
        result.failedAt(),
        result.seenAt(),
        result.createdAt(),
        result.createdBy(),
        result.failedReason());
  }
}