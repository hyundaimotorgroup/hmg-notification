package com.hmg.notification.backends.email;

import com.hmg.notification.base.common.dto.email.enumerate.EmailScheduledStatusType;
import com.hmg.notification.base.common.dto.email.model.record.EmailRecordEntryResult;
import com.hmg.notification.base.common.ticket.metadata.email.EmailRecordEntryMetadata;
import com.hmg.notification.base.domain.email.record.EmailRecordService;
import com.hmg.notification.base.domain.email.record.model.dto.SafeSearchByRecordEntryDto;
import com.hmg.notification.base.domain.email.record.model.dto.UpdateEmailRecordEntryClosedAtDto;
import com.hmg.notification.base.domain.email.schedule.EmailScheduleService;
import com.hmg.notification.base.domain.notifier.SendMetadataService;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EmailBulkSendService {

  private final SendMetadataService sendMetadataService;
  private final EmailRecordService recordService;
  private final EmailScheduleService emailScheduleService;

  public EmailBulkSendService(
      final SendMetadataService sendMetadataService,
      final EmailRecordService emailRecordService,
      final EmailScheduleService emailScheduleService ) {
    this.sendMetadataService = sendMetadataService;
    this.recordService = emailRecordService;
    this.emailScheduleService = emailScheduleService;
  }

  public EmailRecordEntryResult closeRequest(UUID productId, UUID applicationId, UUID recordEntryId) {
    var now = ZonedDateTime.now();
    var recordEntry = recordService.getEntry(SafeSearchByRecordEntryDto.builder()
        .applicationId(applicationId)
        .entryId(recordEntryId)
        .build());
    var newRequestClosedAt = recordEntry.requestClosedAt().isAfter(now) ? now : recordEntry.requestClosedAt();
    var newSubmitClosedAt = recordEntry.submitClosedAt().isAfter(now) ? now : recordEntry.submitClosedAt();
    var recordEntryMetadata = new EmailRecordEntryMetadata(productId, applicationId, recordEntryId, null, null, null, null, null, null);
    sendMetadataService.putRequestClosedAt(recordEntryMetadata, newRequestClosedAt);
    sendMetadataService.putSubmitClosedAt(recordEntryMetadata, newSubmitClosedAt);
    emailScheduleService.updateEmailScheduledMessageStatus(recordEntryId, EmailScheduledStatusType.SCHEDULE_WAITING, EmailScheduledStatusType.SCHEDULE_CANCELED);
    return recordService.updateRecordEntry(
        UpdateEmailRecordEntryClosedAtDto.builder()
            .entryId(recordEntryId)
            .requestClosedAt(newRequestClosedAt)
            .submitClosedAt(newSubmitClosedAt)
            .canceledAt(ZonedDateTime.now())
            .build()
    );
  }
}
