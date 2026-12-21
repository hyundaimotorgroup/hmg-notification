package com.hmg.notification.base.domain.email.template.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailDeliveryType;
import com.hmg.notification.base.common.dto.email.model.template.EmailPayloadAttachment;
import com.hmg.notification.base.common.dto.email.model.template.EmailPayloadAttachmentResult;
import com.hmg.notification.base.common.dto.email.model.template.EmailTemplateEntryResult;
import com.hmg.notification.base.common.dto.email.model.template.EmailTemplatePayloadResult;
import com.hmg.notification.base.common.dto.email.model.template.EmailTemplateResult;
import com.hmg.notification.base.common.dto.sector.SectoredResource;
import com.hmg.notification.base.domain.email.sector.model.dto.SectoredResourceDetailDto;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.Builder;

@Builder
public record EmailTemplateDetailDto(
    UUID productId,
    UUID entryId,
    Integer payloadId,
    String name,
    String description,
    String subject,
    String html,
    String text,
    String locale,
    EmailDeliveryType deliveryType,
    Boolean confirmed,
    Boolean enabled,
    Boolean archived,
    Set<String> sectors,
    List<? extends EmailPayloadAttachment> attachments,
    List<? extends EmailPayloadAttachment> contents,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy
) implements EmailTemplateResult {

  public static EmailTemplateDetailDto of(final EmailTemplateEntryResult entry,
      final EmailTemplatePayloadResult payload,
      final List<? extends EmailPayloadAttachmentResult> attachments,
      final List<? extends EmailPayloadAttachmentResult> contents) {
    return EmailTemplateDetailDto.builder()
        .productId(payload.productId())
        .entryId(payload.entryId())
        .payloadId(payload.payloadId())
        .name(entry.name())
        .description(entry.description())
        .subject(payload.subject())
        .html(payload.html())
        .text(payload.text())
        .locale(payload.locale())
        .deliveryType(payload.deliveryType())
        .confirmed(payload.confirmed())
        .enabled(entry.enabled())
        .archived(payload.archived())
        .attachments(attachments)
        .contents(contents)
        .createdAt(payload.createdAt())
        .createdBy(payload.createdBy())
        .updatedAt(entry.updatedAt())
        .updatedBy(entry.updatedBy())
        .build();
  }

  public SectoredResource toResource() {
    return SectoredResourceDetailDto.builder()
        .productId(productId)
        .applicationType(ApplicationType.EMAIL)
        .resourceType(SectoredResourceType.TEMPLATE)
        .resourceId(entryId)
        .build();
  }
}
