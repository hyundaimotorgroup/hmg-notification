package com.hmg.notification.base.domain.sms.template.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import com.hmg.notification.base.common.dto.sector.SectoredResource;
import com.hmg.notification.base.common.dto.sms.model.template.SmsTemplateEntryResult;
import com.hmg.notification.base.domain.sms.sector.model.dto.SectoredResourceDetailDto;
import java.time.ZonedDateTime;
import java.util.Set;
import java.util.UUID;
import lombok.Builder;

@Builder(toBuilder = true)
public record SmsTemplateEntryDetailDto(
    UUID productId,
    UUID entryId,
    String name,
    String description,
    Boolean enabled,
    Set<String> sectors,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy)
    implements SmsTemplateEntryResult {

  public SectoredResource toResource() {
    return SectoredResourceDetailDto.builder()
        .productId(productId)
        .applicationType(ApplicationType.SMS)
        .resourceType(SectoredResourceType.TEMPLATE)
        .resourceId(entryId)
        .build();
  }

}
