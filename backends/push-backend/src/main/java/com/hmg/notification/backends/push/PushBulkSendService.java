package com.hmg.notification.backends.push;

import com.hmg.notification.base.common.dto.push.enumerate.PushScheduledStatusType;
import com.hmg.notification.base.common.dto.push.model.record.PushRecordEntryResult;
import com.hmg.notification.base.common.ticket.metadata.push.PushRecordEntryMetadata;
import com.hmg.notification.base.domain.notifier.SendMetadataService;
import com.hmg.notification.base.domain.push.record.PushRecordService;
import com.hmg.notification.base.domain.push.record.model.dto.SafeSearchBySingleRecordEntryDto;
import com.hmg.notification.base.domain.push.record.model.dto.UpdatePushRecordEntryClosedAtDto;
import com.hmg.notification.base.domain.push.schedule.PushScheduleService;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PushBulkSendService {

  private final SendMetadataService sendMetadataService;
  private final PushRecordService pushRecordService;
  private final PushScheduleService pushScheduleService;

  public PushRecordEntryResult closeRequest(UUID productId, UUID applicationId, UUID recordEntryId) {
    var now = ZonedDateTime.now();
    var safeSearch = SafeSearchBySingleRecordEntryDto.builder()
        .applicationId(applicationId)
        .recordEntryId(recordEntryId)
        .build();
    var recordEntry = pushRecordService.getEntry(safeSearch);
    var newRequestClosedAt = recordEntry.requestClosedAt().isAfter(now) ? now : recordEntry.requestClosedAt();
    var newSubmitClosedAt = recordEntry.submitClosedAt().isAfter(now) ? now : recordEntry.submitClosedAt();
    var recordEntryMetadata = new PushRecordEntryMetadata(productId, applicationId, recordEntryId, null, null, null, null, null, null);
    sendMetadataService.putRequestClosedAt(recordEntryMetadata, newRequestClosedAt);
    sendMetadataService.putSubmitClosedAt(recordEntryMetadata, newSubmitClosedAt);

    pushScheduleService.updatePushScheduledMessageStatus(recordEntryId, List.of(PushScheduledStatusType.SCHEDULE_WAITING), PushScheduledStatusType.SCHEDULE_CANCELED);
    var updatePushRecordEntryClosedAtDto = UpdatePushRecordEntryClosedAtDto.builder()
        .entryId(recordEntryId)
        .requestClosedAt(newRequestClosedAt)
        .submitClosedAt(newSubmitClosedAt)
        .canceledAt(ZonedDateTime.now())
        .build();
    return pushRecordService.updateEntry(updatePushRecordEntryClosedAtDto);
  }

}
