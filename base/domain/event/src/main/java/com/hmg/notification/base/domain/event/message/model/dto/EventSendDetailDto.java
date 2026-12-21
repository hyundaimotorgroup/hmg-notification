package com.hmg.notification.base.domain.event.message.model.dto;

import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.event.enumerate.EventSubscriptionType;
import com.hmg.notification.base.common.dto.event.model.EventSendResult;
import com.hmg.notification.base.common.dto.event.model.RecordStatusChangedResult;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.Builder;

@Builder
public record EventSendDetailDto(
    EventSubscriptionType eventType,
    UUID productId,
    UUID applicationId,
    NotificationType notificationType,
    ZonedDateTime eventTime,
    RecordStatusChangedResult recordDetail
) implements EventSendResult {

  public static RecordStatusChangedDetailDto recordStatusChangedOf(
      final UUID entryId,
      final String failedReason,
      final Long collectorId,
      final Long recordSequence
  ) {
    Long bulkRecordNumber = null;
    if (collectorId != null && recordSequence != null) {
      bulkRecordNumber = Long.valueOf(String.format("%d%d", collectorId, recordSequence));
    }
   return new RecordStatusChangedDetailDto(entryId, bulkRecordNumber, failedReason);
  }

  public record RecordStatusChangedDetailDto(
      UUID recordId,
      Long bulkRecordNumber,
      String failedReason
  ) implements RecordStatusChangedResult {

  }
}
