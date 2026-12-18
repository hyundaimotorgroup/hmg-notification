package com.hmg.notification.base.domain.push.template.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import com.hmg.notification.base.common.dto.push.model.template.PushTemplateWithPayloadsResult;
import com.hmg.notification.base.common.dto.sector.SectoredResource;
import com.hmg.notification.base.domain.push.sector.model.dto.SectoredResourceDetailDto;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PushTemplateDetailDto(
    UUID entryId,
    UUID productId,
    UUID applicationId,
    String name,
    String description,
    String defaultLocale,
    Boolean isBasicMode,
    Boolean enabled,
    Map<String, PushTemplatePayloadDetailDto> localizedPayloads,
    Set<String> tags,
    Set<String> sectors,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy)
    implements PushTemplateWithPayloadsResult {

  public SectoredResource toResource() {
    return SectoredResourceDetailDto.builder()
        .productId(productId)
        .applicationType(ApplicationType.PUSH)
        .resourceType(SectoredResourceType.TEMPLATE)
        .resourceId(entryId)
        .build();
  }

}
