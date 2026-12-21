package com.hmg.notification.base.domain.kakaotalk.record.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.kakaotalk.model.record.KakaotalkRecordEntryResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PACKAGE)
public record KakaotalkRecordEntryDetailDto(
    UUID productId,
    UUID entryId,
    UUID applicationId,
    SendType sendType,
    ZonedDateTime publishedAt,
    String publishedBy,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt)
    implements KakaotalkRecordEntryResult {

  public static KakaotalkRecordEntryDetailDto of(
      UUID entryId,
      UUID productId,
      UUID applicationId,
      SendType sendType,
      ZonedDateTime publishedAt,
      String publishedBy,
      ZonedDateTime requestClosedAt,
      ZonedDateTime submitClosedAt) {
    return KakaotalkRecordEntryDetailDto.builder()
        .productId(productId)
        .entryId(entryId)
        .applicationId(applicationId)
        .sendType(sendType)
        .publishedAt(publishedAt)
        .publishedBy(publishedBy)
        .requestClosedAt(requestClosedAt)
        .submitClosedAt(submitClosedAt)
        .build();
  }
}
