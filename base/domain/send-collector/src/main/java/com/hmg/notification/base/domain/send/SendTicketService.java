package com.hmg.notification.base.domain.send;

import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.SendTicketException;
import com.hmg.notification.base.common.ticket.ticket.RecipientGroupSendTicket;
import com.hmg.notification.base.common.ticket.ticket.RecordEntryResendTicket;
import com.hmg.notification.base.common.ticket.ticket.RecordEntryScheduleTicket;
import com.hmg.notification.base.common.ticket.ticket.RecordEntryTicket;
import com.hmg.notification.base.common.ticket.ticket.RecordTicket;
import com.hmg.notification.base.common.ticket.ticket.enumerate.DlqStepType;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Scheduler;
import reactor.core.scheduler.Schedulers;
import reactor.kafka.sender.KafkaSender;
import reactor.kafka.sender.SenderRecord;

@Slf4j
@Service
public class SendTicketService {

  private final KafkaSender<String, Object> kafkaSender;
  private static final Scheduler SCHEDULER =
      Schedulers.newBoundedElastic(10, 100, "boundedElastic-SendTicketService");

  public SendTicketService(KafkaSender<String, Object> kafkaSender) {
    this.kafkaSender = kafkaSender;
  }

  public Mono<Boolean> enqueue(RecordEntryTicket recordEntryTicket) {
    log.debug("Enqueue record entry ticket. recordEntryTicket={}", recordEntryTicket);
    return kafkaSender.send(Mono.just(SenderRecord.create(
            new ProducerRecord<>(recordEntryTicket.getTopic(), recordEntryTicket.getKey(), recordEntryTicket), null)))
        .next()
        .publishOn(SCHEDULER)
        .onErrorMap(e -> SendTicketException.of("Failed to enqueue record entry ticket; " + recordEntryTicket,
            ErrorType.SEND_RECORD_ENTRY_TICKET_ERROR, e))
        .then(Mono.just(true));
  }

  public Mono<Long> enqueue(Flux<RecordTicket> recordTicketFlux) {
    log.debug("Enqueue record tickets.");
    return kafkaSender
        .send(
            recordTicketFlux.map(
                recordTicket -> SenderRecord.create(new ProducerRecord<>(recordTicket.getTopic(), recordTicket.getKey(), recordTicket), null)))
        .publishOn(SCHEDULER)
        .count();
  }

  public Mono<UUID> enqueue(final RecordEntryResendTicket recordEntryResendTicket) {
    log.debug("Enqueue record entry resend ticket.");
    return kafkaSender
        .send(Mono.just(SenderRecord.create(
            new ProducerRecord<>(recordEntryResendTicket.getTopic(DlqStepType.INITIAL), recordEntryResendTicket.getKey(), recordEntryResendTicket), null)))
        .next()
        .publishOn(SCHEDULER)
        .onErrorMap(e -> SendTicketException.of("Failed to enqueue record entry resend ticket; " + recordEntryResendTicket,
            ErrorType.SEND_RECORD_ENTRY_RESEND_TICKET_ERROR, e))
        .then(Mono.just(recordEntryResendTicket.newRecordEntryId()));
  }

  public Mono<UUID> enqueue(final RecordEntryScheduleTicket recordEntryScheduleTicket) {
    log.debug("Enqueue record entry schedule ticket.");
    return kafkaSender
        .send(Mono.just(SenderRecord.create(
            new ProducerRecord<>(recordEntryScheduleTicket.getTopic(DlqStepType.INITIAL), recordEntryScheduleTicket.getKey(), recordEntryScheduleTicket), null)))
        .next()
        .publishOn(SCHEDULER)
        .onErrorMap(e -> SendTicketException.of("Failed to enqueue record entry schedule ticket; " + recordEntryScheduleTicket,
            ErrorType.SEND_RECORD_ENTRY_SCHEDULE_TICKET_ERROR, e))
        .then(Mono.just(recordEntryScheduleTicket.recordEntryId()));
  }

  public Mono<UUID> enqueue(final RecipientGroupSendTicket recipientGroupSendTicket) {
    log.debug("Enqueue recipient group send ticket.");
    return kafkaSender
        .send(Mono.just(SenderRecord.create(
            new ProducerRecord<>(recipientGroupSendTicket.getTopic(DlqStepType.INITIAL), recipientGroupSendTicket.getKey(), recipientGroupSendTicket), null)))
        .next()
        .publishOn(SCHEDULER)
        .onErrorMap(e -> SendTicketException.of("Failed to enqueue recipient group send ticket; " + recipientGroupSendTicket,
            ErrorType.SEND_RECIPIENT_GROUP_SEND_TICKET_ERROR, e))
        .then(Mono.just(recipientGroupSendTicket.recordEntryId()));
  }
}