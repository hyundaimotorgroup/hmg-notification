package com.hmg.notification.integration.consumer.email.listener;

import static com.hmg.notification.integration.consumer.email.service.EmailNotifierService.BULK_SUBMIT_CLOSED_EXCEPTION;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordStatusType;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.ticket.ticket.RecordDLQTicket;
import com.hmg.notification.base.common.ticket.ticket.email.EmailScheduleTicket;
import com.hmg.notification.base.common.ticket.ticket.enumerate.DlqStepType;
import com.hmg.notification.base.domain.email.record.model.dto.UpdateRecordStatusDto;
import com.hmg.notification.integration.consumer.email.service.BulkResendService;
import com.hmg.notification.integration.consumer.email.service.DeadLetterQueueService;
import com.hmg.notification.integration.consumer.email.service.EmailNotifierService;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import org.apache.commons.lang3.tuple.Pair;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class EmailSendTicketListenerTest {

  private final EmailNotifierService emailNotifierService;
  private final DeadLetterQueueService deadLetterQueueService;
  private final EmailSendTicketListener emailSendTicketListener;
  private final BulkResendService bulkResendService;

  public EmailSendTicketListenerTest() {
    this.emailNotifierService = mock(EmailNotifierService.class);
    this.deadLetterQueueService = mock(DeadLetterQueueService.class);
    this.bulkResendService = mock(BulkResendService.class);
    this.emailSendTicketListener = new EmailSendTicketListener(emailNotifierService, deadLetterQueueService, bulkResendService);
  }

  @Test
  void listenRecordSchedule() {
    var ticket = EmailScheduleTicket.builder()
        .recordId(1)
        .createdAt(ZonedDateTime.now())
        .build();
    var updateDto = UpdateRecordStatusDto.builder()
        .entryId(ticket.recordEntryId())
        .recordId(ticket.recordId())
        .awsMessageId("awsMessageId")
        .timestamp(ZonedDateTime.now())
        .status(EmailRecordStatusType.REQUEST_ACCEPTED)
        .build();

    when(emailNotifierService.sendScheduleTickets(List.of(ticket))).thenReturn(List.of(Pair.of(ticket, updateDto)));

    emailSendTicketListener.listenRecordSchedule(List.of(ticket));

    verify(emailNotifierService, times(1)).sendScheduleTickets(List.of(ticket));
    verify(emailNotifierService, times(1)).updateRecordStatus(updateDto);
    verify(deadLetterQueueService, times(0)).enqueue(any(RecordDLQTicket.class));
  }

  @Test
  @DisplayName("submitClosedAt 초과한 경우")
  void listenRecordScheduleOverSubmitClosedAt() {
    var ticket = EmailScheduleTicket.builder()
        .recordId(1)
        .createdAt(ZonedDateTime.now())
        .build();
    var updateDto = UpdateRecordStatusDto.builder()
        .entryId(ticket.recordEntryId())
        .recordId(ticket.recordId())
        .timestamp(ZonedDateTime.now())
        .status(EmailRecordStatusType.REQUEST_FAILED)
        .failedReason(BULK_SUBMIT_CLOSED_EXCEPTION.getMessage())
        .build();

    when(emailNotifierService.sendScheduleTickets(List.of(ticket))).thenReturn(List.of(Pair.of(ticket, updateDto)));

    emailSendTicketListener.listenRecordSchedule(List.of(ticket));

    verify(emailNotifierService, times(1)).sendScheduleTickets(List.of(ticket));
    verify(emailNotifierService, times(1)).updateRecordStatus(updateDto);
    verify(deadLetterQueueService, times(0)).enqueue(any(RecordDLQTicket.class));
  }

  @Test
  @DisplayName("REQUEST_SUBMITTING 상태로 실패한 경우 - DLQ case")
  void listenRecordScheduleRequestSubmitting() {
    var ticket = EmailScheduleTicket.builder()
        .recordId(1)
        .createdAt(ZonedDateTime.now())
        .build();
    var updateDto = UpdateRecordStatusDto.builder()
        .entryId(ticket.recordEntryId())
        .recordId(ticket.recordId())
        .timestamp(ZonedDateTime.now())
        .status(EmailRecordStatusType.REQUEST_SUBMITTING)
        .failedReason("CSP Error; ")
        .build();

    when(emailNotifierService.sendScheduleTickets(List.of(ticket))).thenReturn(List.of(Pair.of(ticket, updateDto)));

    emailSendTicketListener.listenRecordSchedule(List.of(ticket));

    verify(emailNotifierService, times(1)).sendScheduleTickets(List.of(ticket));
    verify(emailNotifierService, times(1)).updateRecordStatus(updateDto);
    verify(deadLetterQueueService, times(1)).enqueue(ticket.withIncreasedRetryCount(), DlqStepType.STEP1);
  }

  @Test
  @DisplayName("DLQ retryCount 초과")
  void listenRecordScheduleDLQExceedRetryCount() {
    var ticket = EmailScheduleTicket.builder()
        .recordEntryId(UUID.randomUUID())
        .recordId(1)
        .createdAt(ZonedDateTime.now())
        .retryCount(5L)
        .build();
    var updateDto = UpdateRecordStatusDto.builder()
        .entryId(ticket.recordEntryId())
        .recordId(ticket.recordId())
        .timestamp(ZonedDateTime.now())
        .status(EmailRecordStatusType.REQUEST_FAILED)
        .failedReason(ErrorType.BULK_SEND_RETRY_EXCEEDED_ERROR.getMessage())
        .build();

    when(emailNotifierService.sendScheduleTickets(List.of(ticket))).thenReturn(List.of(Pair.of(ticket, updateDto)));

    emailSendTicketListener.listenRecordSchedule(List.of(ticket));

    verify(emailNotifierService, times(0)).getRecord(anyInt(), any());
    verify(emailNotifierService, times(1)).sendScheduleTickets(List.of(ticket));
    verify(emailNotifierService, times(1)).updateRecordStatus(updateDto);
  }
}