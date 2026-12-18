package com.hmg.notification.integration.consumer.email.model;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.email.model.record.EmailRecordEntryResult;
import com.hmg.notification.base.domain.email.record.model.dto.SafeSearchByProductRecordEntryDto;
import com.hmg.notification.integration.consumer.email.model.enumerate.RecordEntryFetchStatus;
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
    String senderEmail,
    ZonedDateTime publishedAt,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    RecordEntryFetchStatus recordEntryFetchStatus
) {

  public static RecordEntryFetchDto of(
      final EmailRecordEntryResult entry,
      final RecordEntryFetchStatus failedReason
  ) {
    return RecordEntryFetchDto.builder()
        .productId(entry.productId())
        .applicationId(entry.applicationId())
        .entryId(entry.entryId())
        .sendType(entry.sendType())
        .templateId(entry.templateId())
        .templateName(entry.templateName())
        .senderEmail(entry.senderEmail())
        .publishedAt(entry.publishedAt())
        .requestClosedAt(entry.requestClosedAt())
        .requestClosedAt(entry.requestClosedAt())
        .submitClosedAt(entry.submitClosedAt())
        .recordEntryFetchStatus(failedReason)
        .build();
  }

  public static RecordEntryFetchDto of(
      final SafeSearchByProductRecordEntryDto safeSearch,
      final RecordEntryFetchStatus failedReason
  ) {
    return RecordEntryFetchDto.builder()
        .productId(safeSearch.productId())
        .entryId(safeSearch.entryId())
        .recordEntryFetchStatus(failedReason)
        .build();
  }

}
