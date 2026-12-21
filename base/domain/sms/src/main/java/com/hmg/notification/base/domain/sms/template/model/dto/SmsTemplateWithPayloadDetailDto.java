package com.hmg.notification.base.domain.sms.template.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import com.hmg.notification.base.common.dto.sector.SectoredResource;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsDeliveryType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import com.hmg.notification.base.common.dto.sms.model.template.SmsPayloadAttachmentResult;
import com.hmg.notification.base.common.dto.sms.model.template.SmsTemplateWithPayloadResult;
import com.hmg.notification.base.domain.sms.sector.model.dto.SectoredResourceDetailDto;
import com.hmg.notification.base.domain.sms.setting.advertisement.model.dto.SmsAdvertisementOptOutSettingDetailDto;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.Builder;

@Builder
public record SmsTemplateWithPayloadDetailDto(
    UUID productId,
    UUID entryId,
    Integer payloadId,
    String name,
    String description,
    Boolean enabled,
    SmsType type,
    String title,
    String body,
    Boolean archived,
    List<? extends SmsPayloadAttachmentResult> attachments,
    SmsDeliveryType deliveryType,
    SmsAdvertisementOptOutSettingDetailDto optOutSetting,
    Set<String> sectors,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy)
    implements SmsTemplateWithPayloadResult {

  public SectoredResource toResource() {
    return SectoredResourceDetailDto.builder()
        .productId(productId)
        .applicationType(ApplicationType.PUSH)
        .resourceType(SectoredResourceType.TEMPLATE)
        .resourceId(entryId)
        .build();
  }

}
