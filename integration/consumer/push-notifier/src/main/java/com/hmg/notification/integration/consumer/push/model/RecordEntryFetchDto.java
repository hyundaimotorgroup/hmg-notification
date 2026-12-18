package com.hmg.notification.integration.consumer.push.model;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.push.model.record.PushRecordEntryResult;
import com.hmg.notification.base.domain.push.record.model.dto.SafeSearchBySingleRecordEntryDto;
import com.hmg.notification.integration.consumer.push.model.enumerate.RecordEntryFetchStatus;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record RecordEntryFetchDto(
    UUID productId,
    UUID applicationId,
    UUID entryId,
    SendType sendType,
    UUID templateId,
    String templateName,
    ZonedDateTime publishedAt,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    RecordEntryFetchStatus recordEntryFetchStatus) {

  public static RecordEntryFetchDto of(
      final PushRecordEntryResult entry,
      final RecordEntryFetchStatus failedReason
  ) {
    return RecordEntryFetchDto.builder()
        .productId(entry.productId())
        .applicationId(entry.applicationId())
        .entryId(entry.entryId())
        .sendType(entry.sendType())
        .templateId(entry.templateId())
        .templateName(entry.templateName())
        .publishedAt(entry.publishedAt())
        .requestClosedAt(entry.requestClosedAt())
        .submitClosedAt(entry.submitClosedAt())
        .recordEntryFetchStatus(failedReason)
        .build();
  }

  public static RecordEntryFetchDto of(
      final SafeSearchBySingleRecordEntryDto safeSearch,
      final RecordEntryFetchStatus failedReason
  ) {
    return RecordEntryFetchDto.builder()
        .applicationId(safeSearch.applicationId())
        .entryId(safeSearch.recordEntryId())
        .recordEntryFetchStatus(failedReason)
        .build();
  }

}
