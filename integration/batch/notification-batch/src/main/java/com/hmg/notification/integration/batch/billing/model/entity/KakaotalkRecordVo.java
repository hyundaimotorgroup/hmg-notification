package com.hmg.notification.integration.batch.billing.model.entity;

import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkRecordStatusType;
import com.hmg.notification.integration.batch.billing.model.communicate.GetHistoryResponse;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(toBuilder = true, access = AccessLevel.PRIVATE)
public record KakaotalkRecordVo(
    UUID productId,
    UUID applicationId,
    UUID recordEntryId,
    Long recordId,
    String cspMessageId,
    Long cspRecipientSeq,
    KakaotalkRecordStatusType status,
    String cspResultCode,
    ZonedDateTime deliveredAt,
    ZonedDateTime failedAt,
    String failedReason,
    String createdAt) {

  public KakaotalkRecordVo updateAsDelivered(final GetHistoryResponse history) {
    return toBuilder().status(KakaotalkRecordStatusType.DELIVERED)
        .deliveredAt(LocalDateTime.parse(history.resultDate(),
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S")).atZone(ZoneId.of("Asia/Seoul")))
        .cspResultCode(history.resultCode())
        .build();
  }

  public KakaotalkRecordVo updateAsDeliveryFailed(final GetHistoryResponse history) {
    return toBuilder().status(KakaotalkRecordStatusType.DELIVERY_FAILED)
        .cspResultCode(history.resultCode())
        .failedAt(ZonedDateTime.now())
        .failedReason(history.resultCodeName())
        .build();
  }

}
