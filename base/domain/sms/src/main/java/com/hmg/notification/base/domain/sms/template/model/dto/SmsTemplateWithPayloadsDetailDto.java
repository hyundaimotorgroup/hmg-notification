package com.hmg.notification.base.domain.sms.template.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import com.hmg.notification.base.common.dto.sector.SectoredResource;
import com.hmg.notification.base.common.dto.sms.model.template.SmsTemplateEntryResult;
import com.hmg.notification.base.common.dto.sms.model.template.SmsTemplatePayloadResult;
import com.hmg.notification.base.common.dto.sms.model.template.SmsTemplateWithPayloadsResult;
import com.hmg.notification.base.domain.sms.sector.model.dto.SectoredResourceDetailDto;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.Builder;

@Builder
public record SmsTemplateWithPayloadsDetailDto(
    UUID productId,
    UUID entryId,
    String name,
    String description,
    Boolean enabled,
    ZonedDateTime createdAt,
    Set<String> sectors,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy,
    Map<Integer, SmsTemplatePayloadDetailDto> payloads)
    implements SmsTemplateWithPayloadsResult {

  public static SmsTemplateWithPayloadsDetailDto of(SmsTemplateEntryResult entry,
      List<SmsTemplatePayloadDetailDto> payloads) {
    return SmsTemplateWithPayloadsDetailDto.builder()
        .productId(entry.productId())
        .entryId(entry.entryId())
        .name(entry.name())
        .description(entry.description())
        .enabled(entry.enabled())
        .payloads(payloads.stream()
            .collect(Collectors.toMap(SmsTemplatePayloadResult::payloadId, payload -> payload)))
        .createdAt(entry.createdAt())
        .createdBy(entry.createdBy())
        .updatedAt(entry.updatedAt())
        .updatedBy(entry.updatedBy())
        .build();
  }

  public SectoredResource toResource() {
    return SectoredResourceDetailDto.builder()
        .productId(productId)
        .applicationType(ApplicationType.PUSH)
        .resourceType(SectoredResourceType.TEMPLATE)
        .resourceId(entryId)
        .build();
  }

}
