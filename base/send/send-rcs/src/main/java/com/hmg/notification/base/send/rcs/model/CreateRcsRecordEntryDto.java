package com.hmg.notification.base.send.rcs.model;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.admin.model.applications.rcs.RcsApplication;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsMessageMode;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsVendorTarget;
import com.hmg.notification.base.common.dto.rcs.model.record.crud.CreateRcsRecordEntry;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsTemplateResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record CreateRcsRecordEntryDto(
    UUID productId,

    UUID applicationId,

    UUID templateId,

    String templateName,

    String trackingKey,

    SendType sendType,

    RcsMessageMode messageMode,

    RcsVendorTarget vendorTarget,

    ZonedDateTime requestClosedAt,

    ZonedDateTime submitClosedAt,

    ZonedDateTime scheduledAt
) implements CreateRcsRecordEntry {

  public static CreateRcsRecordEntryDto ofSingle(
      final RcsApplication rcsApplication,
      final RcsTemplateResult rcsTemplate,
      final String trackingKey) {
    return CreateRcsRecordEntryDto.builder()
        .productId(rcsApplication.productId())
        .applicationId(rcsApplication.applicationId())
        .templateId(rcsTemplate.entryId())
        .templateName(rcsTemplate.name())
        .trackingKey(trackingKey)
        .sendType(SendType.SINGLE)
        .messageMode(RcsMessageMode.TEMPLATE)
        .vendorTarget(RcsVendorTarget.INFOBIP)
        .build();
  }

}
