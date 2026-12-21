package com.hmg.notification.base.domain.email.template.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import com.hmg.notification.base.common.dto.email.model.template.EmailTemplateEntryResult;
import com.hmg.notification.base.common.dto.email.model.template.EmailTemplatePayloadResult;
import com.hmg.notification.base.common.dto.email.model.template.EmailTemplatePayloadsResult;
import com.hmg.notification.base.common.dto.sector.SectoredResource;
import com.hmg.notification.base.domain.email.sector.model.dto.SectoredResourceDetailDto;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.Builder;

@Builder
public record EmailTemplateEntryPayloadsDetailDto(
    UUID productId,
    UUID entryId,
    String name,
    String description,
    String defaultLocale,
    Boolean enabled,
    Set<String> sectors,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy,
    Map<String, EmailTemplatePayloadDetailDto> payloads
)
    implements EmailTemplatePayloadsResult {

  public static EmailTemplateEntryPayloadsDetailDto of(EmailTemplateEntryResult entry,
      List<? extends EmailTemplatePayloadResult> payloads) {
    return EmailTemplateEntryPayloadsDetailDto.builder()
        .productId(entry.productId())
        .entryId(entry.entryId())
        .enabled(entry.enabled())
        .sectors(entry.sectors())
        .name(entry.name())
        .description(entry.description())
        .createdAt(entry.createdAt())
        .createdBy(entry.createdBy())
        .updatedAt(entry.updatedAt())
        .updatedBy(entry.updatedBy())
        .payloads(
            payloads.stream().collect(
                Collectors.toMap(EmailTemplatePayloadResult::locale,
                    payload -> (EmailTemplatePayloadDetailDto) payload))
        ).build();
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
