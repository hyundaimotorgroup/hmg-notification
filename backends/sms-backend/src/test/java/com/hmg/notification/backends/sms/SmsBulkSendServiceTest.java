package com.hmg.notification.backends.sms;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsScheduledStatusType;
import com.hmg.notification.base.domain.notifier.SendMetadataService;
import com.hmg.notification.base.domain.sms.record.SmsRecordService;
import com.hmg.notification.base.domain.sms.record.model.dto.SmsRecordEntryDetailDto;
import com.hmg.notification.base.domain.sms.record.model.dto.UpdateSmsRecordEntryClosedAtDto;
import com.hmg.notification.base.domain.sms.schedule.SmsScheduleService;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Slf4j
public class SmsBulkSendServiceTest {

  private final SendMetadataService sendMetadataService;
  private final SmsRecordService recordService;
  private final SmsScheduleService smsScheduleService;

  private final SmsBulkSendService smsBulkSendService;

  public SmsBulkSendServiceTest() {
    this.sendMetadataService = mock(SendMetadataService.class);
    this.recordService = mock(SmsRecordService.class);
    this.smsScheduleService = mock(SmsScheduleService.class);

    this.smsBulkSendService = new SmsBulkSendService(sendMetadataService, recordService, smsScheduleService);
  }

  @Test
  @DisplayName(value = "Close SMS bulk request, requestClosedAt, submitClosedAt will be modified to now; success")
  public void closeRequestTest_all_closedAt_modified_success() {
    // given
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var recordEntryId = UUID.randomUUID();

    var tomorrow = ZonedDateTime.now().plusDays(1);

    var recordEntry = SmsRecordEntryDetailDto.builder()
        .applicationId(applicationId)
        .entryId(recordEntryId)
        .requestClosedAt(tomorrow)
        .submitClosedAt(tomorrow)
        .build();
    when(recordService.getEntry(any())).thenReturn(recordEntry);
    doNothing().when(sendMetadataService).putRequestClosedAt(any(), any());
    doNothing().when(sendMetadataService).putSubmitClosedAt(any(), any());
    when(recordService.updateEntry(any())).thenAnswer(i -> {
      var updateEntry = (UpdateSmsRecordEntryClosedAtDto) i.getArguments()[0];
      return SmsRecordEntryDetailDto.builder()
          .applicationId(applicationId)
          .entryId(recordEntryId)
          .requestClosedAt(updateEntry.requestClosedAt())
          .submitClosedAt(updateEntry.submitClosedAt())
          .build();
    });
    // when
    var result = smsBulkSendService.closeRequest(productId, applicationId, recordEntryId);

    // then
    var now = ZonedDateTime.now();
    assertThat(result).isNotNull();
    assertThat(result.requestClosedAt()).isCloseTo(now, within(1, ChronoUnit.MINUTES));
    assertThat(result.submitClosedAt()).isCloseTo(now, within(1, ChronoUnit.MINUTES));

    verify(recordService).getEntry(any());
    verify(sendMetadataService).putRequestClosedAt(any(), any());
    verify(sendMetadataService).putSubmitClosedAt(any(), any());
    verify(recordService).updateEntry(any());
  }

  @Test
  @DisplayName(value = "Close SMS bulk request, only submitClosedAt will be modified to now; success")
  public void closeRequestTest_requestClosedAt_modified_success() {
    // given
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var recordEntryId = UUID.randomUUID();

    var yesterday = ZonedDateTime.now().minusDays(1);
    var tomorrow = ZonedDateTime.now().plusDays(1);

    var recordEntry = SmsRecordEntryDetailDto.builder()
        .applicationId(applicationId)
        .entryId(recordEntryId)
        .requestClosedAt(yesterday)
        .submitClosedAt(tomorrow)
        .build();
    when(recordService.getEntry(any())).thenReturn(recordEntry);
    doNothing().when(sendMetadataService).putRequestClosedAt(any(), any());
    doNothing().when(sendMetadataService).putSubmitClosedAt(any(), any());
    when(recordService.updateEntry(any())).thenAnswer(i -> {
      var updateEntry = (UpdateSmsRecordEntryClosedAtDto) i.getArguments()[0];
      return SmsRecordEntryDetailDto.builder()
          .applicationId(applicationId)
          .entryId(recordEntryId)
          .requestClosedAt(updateEntry.requestClosedAt())
          .submitClosedAt(updateEntry.submitClosedAt())
          .build();
    });
    // when
    var result = smsBulkSendService.closeRequest(productId, applicationId, recordEntryId);

    // then
    var now = ZonedDateTime.now();
    assertThat(result).isNotNull();
    assertThat(result.requestClosedAt()).isEqualTo(yesterday);
    assertThat(result.submitClosedAt()).isCloseTo(now, within(1, ChronoUnit.MINUTES));

    verify(recordService).getEntry(any());
    verify(sendMetadataService).putRequestClosedAt(any(), any());
    verify(sendMetadataService).putSubmitClosedAt(any(), any());
    verify(recordService).updateEntry(any());
  }

  @Test
  @DisplayName(value = "Close SMS bulk request, scheduled case; success")
  void closeRequestTest_scheduled_case() {
    // given
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var recordEntryId = UUID.randomUUID();

    var yesterday = ZonedDateTime.now().minusDays(1);
    var tomorrow = ZonedDateTime.now().plusDays(1);

    var recordEntry = SmsRecordEntryDetailDto.builder()
        .applicationId(applicationId)
        .entryId(recordEntryId)
        .requestClosedAt(yesterday)
        .submitClosedAt(tomorrow)
        .build();
    when(recordService.getEntry(any())).thenReturn(recordEntry);
    doNothing().when(sendMetadataService).putRequestClosedAt(any(), any());
    doNothing().when(sendMetadataService).putSubmitClosedAt(any(), any());
    when(recordService.updateEntry(any())).thenAnswer(i -> {
      var updateEntry = (UpdateSmsRecordEntryClosedAtDto) i.getArguments()[0];
      return SmsRecordEntryDetailDto.builder()
          .applicationId(applicationId)
          .entryId(recordEntryId)
          .requestClosedAt(updateEntry.requestClosedAt())
          .submitClosedAt(updateEntry.submitClosedAt())
          .build();
    });
    // when
    var result = smsBulkSendService.closeRequest(productId, applicationId, recordEntryId);

    // then
    var now = ZonedDateTime.now();
    assertThat(result).isNotNull();
    assertThat(result.requestClosedAt()).isEqualTo(yesterday);
    assertThat(result.submitClosedAt()).isCloseTo(now, within(1, ChronoUnit.MINUTES));

    verify(recordService).getEntry(any());
    verify(sendMetadataService).putRequestClosedAt(any(), any());
    verify(sendMetadataService).putSubmitClosedAt(any(), any());
    verify(recordService).updateEntry(any());
    verify(smsScheduleService).updateSmsScheduledMessageStatus(recordEntryId, SmsScheduledStatusType.SCHEDULE_WAITING, SmsScheduledStatusType.SCHEDULE_CANCELED);
  }
}