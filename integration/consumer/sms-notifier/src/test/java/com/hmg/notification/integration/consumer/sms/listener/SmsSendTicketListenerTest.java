package com.hmg.notification.integration.consumer.sms.listener;

import static com.hmg.notification.integration.consumer.sms.service.SmsNotifierService.BULK_SUBMIT_CLOSED_EXCEPTION;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.integration.consumer.sms.model.PhoneNumberBasedRecordIdentifierDto;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.ticket.ticket.RecordDLQTicket;
import com.hmg.notification.base.common.ticket.ticket.enumerate.DlqStepType;
import com.hmg.notification.base.common.ticket.ticket.sms.SmsScheduleTicket;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordStatusType;
import com.hmg.notification.base.domain.sms.record.model.dto.UpdateRecordStatusDto;
import com.hmg.notification.integration.consumer.sms.service.BulkResendService;
import com.hmg.notification.integration.consumer.sms.service.DeadLetterQueueService;
import com.hmg.notification.integration.consumer.sms.service.SmsNotifierService;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import org.apache.commons.lang3.tuple.Pair;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SmsSendTicketListenerTest {

  private final SmsNotifierService smsNotifierService;
  private final BulkResendService bulkResendService;
  private final DeadLetterQueueService deadLetterQueueService;
  private final SmsSendTicketListener smsSendTicketListener;

  public SmsSendTicketListenerTest() {
    this.smsNotifierService = mock(SmsNotifierService.class);
    this.bulkResendService = mock(BulkResendService.class);
    this.deadLetterQueueService = mock(DeadLetterQueueService.class);
    this.smsSendTicketListener = new SmsSendTicketListener(smsNotifierService, bulkResendService, deadLetterQueueService);
  }

  @Test
  void listenRecordSchedule() {
    var ticket = SmsScheduleTicket.builder()
        .recordId(1)
        .createdAt(ZonedDateTime.now())
        .build();
    var identifier = PhoneNumberBasedRecordIdentifierDto.builder().build();
    var updateDto = UpdateRecordStatusDto.builder()
        .entryId(ticket.recordEntryId())
        .recordId(ticket.recordId())
        .identifier(identifier)
        .timestamp(ZonedDateTime.now())
        .status(SmsRecordStatusType.REQUEST_ACCEPTED)
        .build();

    when(smsNotifierService.sendScheduleTickets(List.of(ticket))).thenReturn(List.of(Pair.of(ticket, updateDto)));

    smsSendTicketListener.listenRecordSchedule(List.of(ticket));

    verify(smsNotifierService, times(1)).sendScheduleTickets(List.of(ticket));
    verify(smsNotifierService, times(1)).updateRecordStatus(updateDto);
    verify(deadLetterQueueService, times(0)).enqueue(any(RecordDLQTicket.class));
  }

  @Test
  @DisplayName("submitClosedAt 초과한 경우")
  void listenRecordScheduleOverSubmitClosedAt() {
    var ticket = SmsScheduleTicket.builder()
        .recordId(1)
        .createdAt(ZonedDateTime.now())
        .build();
    var updateDto = UpdateRecordStatusDto.builder()
        .entryId(ticket.recordEntryId())
        .recordId(ticket.recordId())
        .timestamp(ZonedDateTime.now())
        .status(SmsRecordStatusType.REQUEST_FAILED)
        .failedReason(BULK_SUBMIT_CLOSED_EXCEPTION.getMessage())
        .ableToResend(true)
        .build();

    when(smsNotifierService.sendScheduleTickets(List.of(ticket))).thenReturn(List.of(Pair.of(ticket, updateDto)));

    smsSendTicketListener.listenRecordSchedule(List.of(ticket));

    verify(smsNotifierService, times(1)).sendScheduleTickets(List.of(ticket));
    verify(smsNotifierService, times(1)).updateRecordStatus(updateDto);
    verify(deadLetterQueueService, times(0)).enqueue(any(RecordDLQTicket.class));
  }

  @Test
  @DisplayName("REQUEST_SUBMITTING 상태로 실패한 경우 - DLQ case")
  void listenRecordScheduleRequestSubmitting() {
    var ticket = SmsScheduleTicket.builder()
        .recordId(1)
        .createdAt(ZonedDateTime.now())
        .build();
    var updateDto = UpdateRecordStatusDto.builder()
        .entryId(ticket.recordEntryId())
        .recordId(ticket.recordId())
        .timestamp(ZonedDateTime.now())
        .status(SmsRecordStatusType.REQUEST_SUBMITTING)
        .failedReason("CSP Error; ")
        .ableToResend(true)
        .build();

    when(smsNotifierService.sendScheduleTickets(List.of(ticket))).thenReturn(List.of(Pair.of(ticket, updateDto)));

    smsSendTicketListener.listenRecordSchedule(List.of(ticket));

    verify(smsNotifierService, times(1)).sendScheduleTickets(List.of(ticket));
    verify(smsNotifierService, times(1)).updateRecordStatus(updateDto);
    verify(deadLetterQueueService, times(1)).enqueue(ticket.withIncreasedRetryCount(), DlqStepType.STEP1);
  }

  @Test
  @DisplayName("DLQ retryCount 초과")
  void listenRecordScheduleDLQExceedRetryCount() {
    var ticket = SmsScheduleTicket.builder()
        .recordEntryId(UUID.randomUUID())
        .recordId(1)
        .createdAt(ZonedDateTime.now())
        .retryCount(5L)
        .build();
    var updateDto = UpdateRecordStatusDto.builder()
        .entryId(ticket.recordEntryId())
        .recordId(ticket.recordId())
        .timestamp(ZonedDateTime.now())
        .status(SmsRecordStatusType.REQUEST_FAILED)
        .failedReason(ErrorType.BULK_SEND_RETRY_EXCEEDED_ERROR.getMessage())
        .ableToResend(true)
        .build();

    when(smsNotifierService.sendScheduleTickets(List.of(ticket))).thenReturn(List.of(Pair.of(ticket, updateDto)));

    smsSendTicketListener.listenRecordSchedule(List.of(ticket));

    verify(smsNotifierService, times(0)).getRecord(anyInt(), any());
    verify(smsNotifierService, times(1)).sendScheduleTickets(List.of(ticket));
    verify(smsNotifierService, times(1)).updateRecordStatus(updateDto);
  }
}