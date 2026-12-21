package com.hmg.notification.integration.batch.billing.model.entity;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordStatusType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import com.hmg.notification.integration.batch.billing.model.communicate.GetHistoryResponse;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(toBuilder = true, access = AccessLevel.PRIVATE)
public record SmsRecordVo(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    Long recordId,
    SmsTargetType requestTarget,
    SmsType type,
    String cspMessageId,
    Long cspRecipientSeq,
    SmsRecordStatusType status,
    String cspResultCode,
    String cspMessageStatus,
    ZonedDateTime deliveredAt,
    ZonedDateTime failedAt,
    String failedReason,
    String createdAt) {

  public SmsRecordVo updateAsDelivered(final GetHistoryResponse history) {
    return toBuilder().status(SmsRecordStatusType.DELIVERED)
        .deliveredAt(LocalDateTime.parse(history.resultDate(),
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S")).atZone(ZoneId.of("Asia/Seoul")))
        .cspResultCode(history.resultCode())
        .cspMessageStatus(history.resultCodeName())
        .build();
  }

  public SmsRecordVo updateAsDeliveryFailed(final GetHistoryResponse history) {
    return toBuilder().status(SmsRecordStatusType.DELIVERY_FAILED)
        .cspResultCode(history.resultCode())
        .cspMessageStatus(history.resultCodeName())
        .failedAt(ZonedDateTime.now())
        .failedReason(history.resultCodeName())
        .build();
  }

}
