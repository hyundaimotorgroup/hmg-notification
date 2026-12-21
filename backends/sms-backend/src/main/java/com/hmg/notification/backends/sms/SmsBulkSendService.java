package com.hmg.notification.backends.sms;

import com.hmg.notification.base.common.ticket.metadata.sms.SmsRecordEntryMetadata;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsScheduledStatusType;
import com.hmg.notification.base.common.dto.sms.model.record.SmsRecordEntryResult;
import com.hmg.notification.base.domain.notifier.SendMetadataService;
import com.hmg.notification.base.domain.sms.record.SmsRecordService;
import com.hmg.notification.base.domain.sms.record.model.dto.SafeSearchBySingleRecordEntryDto;
import com.hmg.notification.base.domain.sms.record.model.dto.UpdateSmsRecordEntryClosedAtDto;
import com.hmg.notification.base.domain.sms.schedule.SmsScheduleService;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class SmsBulkSendService {

  private final SendMetadataService sendMetadataService;
  private final SmsRecordService recordService;
  private final SmsScheduleService smsScheduleService;

  public SmsBulkSendService(SendMetadataService sendMetadataService, SmsRecordService smsRecordService, SmsScheduleService smsScheduleService) {
    this.sendMetadataService = sendMetadataService;
    this.recordService = smsRecordService;
    this.smsScheduleService = smsScheduleService;
  }

  public SmsRecordEntryResult closeRequest(UUID productId, UUID applicationId, UUID recordEntryId) {
    var now = ZonedDateTime.now();
    var recordEntry = recordService.getEntry(SafeSearchBySingleRecordEntryDto.builder()
        .productId(productId)
        .recordEntryId(recordEntryId)
        .build());
    var newRequestClosedAt = recordEntry.requestClosedAt().isAfter(now) ? now : recordEntry.requestClosedAt();
    var newSubmitClosedAt = recordEntry.submitClosedAt().isAfter(now) ? now : recordEntry.submitClosedAt();
    var recordEntryMetadata = new SmsRecordEntryMetadata(productId, applicationId, recordEntryId, null, null, null, null, null, null, null);
    sendMetadataService.putRequestClosedAt(recordEntryMetadata, newRequestClosedAt);
    sendMetadataService.putSubmitClosedAt(recordEntryMetadata, newSubmitClosedAt);
    smsScheduleService.updateSmsScheduledMessageStatus(recordEntryId, SmsScheduledStatusType.SCHEDULE_WAITING, SmsScheduledStatusType.SCHEDULE_CANCELED);
    return recordService.updateEntry(
        UpdateSmsRecordEntryClosedAtDto.builder()
            .entryId(recordEntryId)
            .requestClosedAt(newRequestClosedAt)
            .submitClosedAt(newSubmitClosedAt)
            .canceledAt(ZonedDateTime.now())
            .build()
    );
  }
}
