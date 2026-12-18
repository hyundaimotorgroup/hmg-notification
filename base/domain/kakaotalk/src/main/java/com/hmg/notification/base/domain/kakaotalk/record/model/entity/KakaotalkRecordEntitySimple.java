package com.hmg.notification.base.domain.kakaotalk.record.model.entity;

import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkRecordStatusType;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.KakaotalkRecordDetailDto;
import java.time.ZonedDateTime;
import java.util.UUID;

public interface KakaotalkRecordEntitySimple {

  Integer getId();

  UUID getProductId();

  UUID getApplicationId();

  UUID getEntryId();

  UUID getTemplateId();

  String getTemplateName();

  String getReceiverNumber();

  String getBillingKey();

  String getTemplateCode();

  String getChannelId();

  String getMessageType();

  String getEmphasizeType();

  KakaotalkRecordStatusType getStatus();

  ZonedDateTime getRequestedAt();

  ZonedDateTime getSubmittedAt();

  ZonedDateTime getDeliveredAt();

  ZonedDateTime getFailedAt();

  String getFailedReason();

  String getCspResultCode();

  ZonedDateTime getCreatedAt();

  ZonedDateTime getUpdatedAt();

  default KakaotalkRecordDetailDto toDetailDto() {
    return KakaotalkRecordDetailDto.simple(
        getEntryId(),
        getTemplateId(),
        getTemplateName(),
        getId(),
        getReceiverNumber(),
        getBillingKey(),
        getTemplateCode(),
        getChannelId(),
        getMessageType(),
        getEmphasizeType(),
        getStatus(),
        getRequestedAt(),
        getSubmittedAt(),
        getDeliveredAt(),
        getFailedAt(),
        getFailedReason(),
        getCspResultCode(),
        getCreatedAt(),
        getUpdatedAt()
    );
  }
}
