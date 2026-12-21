package com.hmg.notification.backends.email;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.domain.email.record.EmailRecordService;
import com.hmg.notification.base.domain.email.record.model.dto.EmailRecordEntryDetailDto;
import com.hmg.notification.base.domain.email.record.model.dto.SafeSearchByRecordEntryDto;
import com.hmg.notification.base.domain.email.record.model.dto.UpdateEmailRecordEntryClosedAtDto;
import com.hmg.notification.base.domain.email.schedule.EmailScheduleService;
import com.hmg.notification.base.domain.notifier.SendMetadataService;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Slf4j
public class EmailBulkSendServiceTest {

  private final SendMetadataService sendMetadataService;
  private final EmailRecordService recordService;
  private final EmailScheduleService emailScheduleService;

  private final EmailBulkSendService emailBulkSendService;

  public EmailBulkSendServiceTest() {
    this.sendMetadataService = mock(SendMetadataService.class);
    this.recordService = mock(EmailRecordService.class);
    this.emailScheduleService = mock(EmailScheduleService.class);

    this.emailBulkSendService = new EmailBulkSendService(sendMetadataService, recordService, emailScheduleService);
  }

  @Test
  @DisplayName(value = "Close email bulk request, requestClosedAt, submitClosedAt will be modified to now; success")
  public void closeRequestTest_all_closedAt_modified_success() {
    // given
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var recordEntryId = UUID.randomUUID();

    var tomorrow = ZonedDateTime.now().plusDays(1);

    var recordEntry = EmailRecordEntryDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .entryId(recordEntryId)
        .requestClosedAt(tomorrow)
        .submitClosedAt(tomorrow)
        .build();
    when(recordService.getEntry(any(SafeSearchByRecordEntryDto.class))).thenReturn(recordEntry);
    doNothing().when(sendMetadataService).putRequestClosedAt(any(), any());
    doNothing().when(sendMetadataService).putSubmitClosedAt(any(), any());
    when(recordService.updateRecordEntry(any())).thenAnswer(i -> {
      var updateEntry = (UpdateEmailRecordEntryClosedAtDto) i.getArguments()[0];
      return EmailRecordEntryDetailDto.builder()
          .productId(productId)
          .applicationId(applicationId)
          .entryId(recordEntryId)
          .requestClosedAt(updateEntry.requestClosedAt())
          .submitClosedAt(updateEntry.submitClosedAt())
          .build();
    });
    // when
    var result = emailBulkSendService.closeRequest(productId, applicationId, recordEntryId);

    // then
    var now = ZonedDateTime.now();
    assertThat(result).isNotNull();
    assertThat(result.requestClosedAt()).isCloseTo(now, within(1, ChronoUnit.MINUTES));
    assertThat(result.submitClosedAt()).isCloseTo(now, within(1, ChronoUnit.MINUTES));

    verify(recordService).getEntry(any(SafeSearchByRecordEntryDto.class));
    verify(sendMetadataService).putRequestClosedAt(any(), any());
    verify(sendMetadataService).putSubmitClosedAt(any(), any());
    verify(recordService).updateRecordEntry(any());
  }

  @Test
  @DisplayName(value = "Close email bulk request, only submitClosedAt will be modified to now; success")
  public void closeRequestTest_requestClosedAt_modified_success() {
    // given
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var recordEntryId = UUID.randomUUID();

    var yesterday = ZonedDateTime.now().minusDays(1);
    var tomorrow = ZonedDateTime.now().plusDays(1);

    var recordEntry = EmailRecordEntryDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .entryId(recordEntryId)
        .requestClosedAt(yesterday)
        .submitClosedAt(tomorrow)
        .build();
    when(recordService.getEntry(any(SafeSearchByRecordEntryDto.class))).thenReturn(recordEntry);
    doNothing().when(sendMetadataService).putRequestClosedAt(any(), any());
    doNothing().when(sendMetadataService).putSubmitClosedAt(any(), any());
    when(recordService.updateRecordEntry(any())).thenAnswer(i -> {
      var updateEntry = (UpdateEmailRecordEntryClosedAtDto) i.getArguments()[0];
      return EmailRecordEntryDetailDto.builder()
          .productId(productId)
          .applicationId(applicationId)
          .entryId(recordEntryId)
          .requestClosedAt(updateEntry.requestClosedAt())
          .submitClosedAt(updateEntry.submitClosedAt())
          .build();
    });
    // when
    var result = emailBulkSendService.closeRequest(productId, applicationId, recordEntryId);

    // then
    var now = ZonedDateTime.now();
    assertThat(result).isNotNull();
    assertThat(result.requestClosedAt()).isEqualTo(yesterday);
    assertThat(result.submitClosedAt()).isCloseTo(now, within(1, ChronoUnit.MINUTES));

    verify(recordService).getEntry(any(SafeSearchByRecordEntryDto.class));
    verify(sendMetadataService).putRequestClosedAt(any(), any());
    verify(sendMetadataService).putSubmitClosedAt(any(), any());
    verify(recordService).updateRecordEntry(any());
  }
}