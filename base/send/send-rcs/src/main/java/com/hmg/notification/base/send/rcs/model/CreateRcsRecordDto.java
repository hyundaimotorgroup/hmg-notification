package com.hmg.notification.base.send.rcs.model;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.admin.model.applications.rcs.RcsApplication;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsMessageMode;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsVendorTarget;
import com.hmg.notification.base.common.dto.rcs.model.record.RcsRecordEntryResult;
import com.hmg.notification.base.common.dto.rcs.model.record.crud.CreateRcsRecord;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsTemplateResult;
import java.util.Map;
import java.util.UUID;
import lombok.Builder;

@Builder(toBuilder = true)
public record CreateRcsRecordDto(
    UUID productId,

    UUID applicationId,

    UUID entryId,

    Long globalUniqueId,

    UUID templateId,

    String templateName,

    Long payloadId,

    Map<String, String> parameter,

    SendType sendType,

    RcsMessageMode messageMode,

    String sender,

    String trackingKey,

    String idempotencyKey,

    String recipientNumber,

    Integer countryCode,

    RcsVendorTarget vendorTarget
) implements CreateRcsRecord {

  public static CreateRcsRecordDto of(
      final RcsApplication rcsApplication,
      final RcsTemplateResult rcsTemplate,
      final RcsRecordEntryResult recordEntry,
      final Long globalUniqueId,
      final String recipientNumber,
      final String trackingKey,
      final String idempotencyKey,
      final Map<String, String> parameter
  ) {
    return CreateRcsRecordDto.builder()
        .productId(rcsApplication.productId())
        .applicationId(rcsApplication.applicationId())
        .entryId(recordEntry.entryId())
        .templateId(rcsTemplate.entryId())
        .templateName(rcsTemplate.name())
        .payloadId(rcsTemplate.id())
        .parameter(parameter)
        .sendType(SendType.SINGLE)
        .messageMode(RcsMessageMode.TEMPLATE)
        .sender(rcsApplication.sender())
        .trackingKey(trackingKey)
        .idempotencyKey(idempotencyKey)
        .recipientNumber(recipientNumber)
        .globalUniqueId(globalUniqueId)
        .vendorTarget(RcsVendorTarget.INFOBIP)
        .build();
  }

}
