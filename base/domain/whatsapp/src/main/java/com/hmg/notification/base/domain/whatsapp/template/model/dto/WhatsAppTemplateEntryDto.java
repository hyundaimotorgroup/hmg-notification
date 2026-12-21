package com.hmg.notification.base.domain.whatsapp.template.model.dto;

import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.sector.SectoredResource;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateCategory;
import com.hmg.notification.base.common.dto.whatsapp.model.template.WhatsAppTemplateEntry;
import com.hmg.notification.base.domain.whatsapp.sector.model.dto.SectoredResourceDetailDto;
import java.time.ZonedDateTime;
import java.util.Set;
import java.util.UUID;
import lombok.Builder;

@Builder(toBuilder = true)
public record WhatsAppTemplateEntryDto(
    UUID id,
    UUID productId,
    UUID applicationId,
    String sender,
    String name,
    WhatsAppTemplateCategory category,
    Long businessAccountId,
    Set<String> sectors,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) implements WhatsAppTemplateEntry {

  public SectoredResource toResource() {
    return SectoredResourceDetailDto.builder()
        .productId(productId)
        .applicationType(ApplicationType.WHATSAPP)
        .resourceType(SectoredResourceType.TEMPLATE)
        .resourceId(id)
        .build();
  }

}
