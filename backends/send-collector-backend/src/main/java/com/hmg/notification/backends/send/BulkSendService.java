package com.hmg.notification.backends.send;

import com.hmg.notification.base.common.ticket.metadata.RecordEntryMetadata;
import com.hmg.notification.base.common.ticket.metadata.RecordMetadata;
import com.hmg.notification.base.common.ticket.ticket.RecipientGroupSendTicket;
import com.hmg.notification.base.common.ticket.ticket.RecordEntryResendTicket;
import com.hmg.notification.base.common.ticket.ticket.RecordEntryScheduleTicket;
import com.hmg.notification.base.common.ticket.ticket.RecordEntryTicket;
import com.hmg.notification.base.common.ticket.ticket.RecordTicket;
import com.hmg.notification.base.domain.send.ReactiveSendMetadataService;
import com.hmg.notification.base.domain.send.SendTicketService;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class BulkSendService {

  private final ReactiveSendMetadataService reactiveSendMetadataService;
  private final SendTicketService sendTicketService;

  public BulkSendService(
      ReactiveSendMetadataService reactiveSendMetadataService,
      SendTicketService sendTicketService) {
    this.reactiveSendMetadataService = reactiveSendMetadataService;
    this.sendTicketService = sendTicketService;
  }

  public Mono<Boolean> cacheRecordEntryMetadata(RecordEntryMetadata recordEntryMetadata) {
    return Flux.merge(
            reactiveSendMetadataService.copyTemplateCache(recordEntryMetadata),
            reactiveSendMetadataService.putPublishedAt(recordEntryMetadata),
            reactiveSendMetadataService.putClosedAt(recordEntryMetadata),
            reactiveSendMetadataService.putScheduledAt(recordEntryMetadata),
            reactiveSendMetadataService.putDryRun(recordEntryMetadata))
        .then(Mono.just(true));
  }

  public Mono<Long> cacheRecordMetadata(Flux<RecordMetadata> recordMetadataFlux) {
    return reactiveSendMetadataService.putRecordMetadata(recordMetadataFlux);
  }

  public Mono<Boolean> cleanUp(RecordEntryMetadata recordEntryMetadata) {
    return reactiveSendMetadataService.cleanUp(recordEntryMetadata);
  }

  public Mono<Boolean> enqueueRecordEntryTicket(RecordEntryTicket recordEntryTicket) {
    return sendTicketService.enqueue(recordEntryTicket);
  }

  public Mono<Long> enqueueRecordTicket(Flux<RecordTicket> recordTicketFlux) {
    return sendTicketService.enqueue(recordTicketFlux);
  }

  public Mono<UUID> enqueueRecordEntryResendTicket(RecordEntryResendTicket recordEntryResendTicket) {
    return sendTicketService.enqueue(recordEntryResendTicket);
  }

  public Mono<Boolean> verifyRecordEntry(RecordEntryMetadata recordEntryMetadata) {
    return reactiveSendMetadataService.verifyRecordEntry(recordEntryMetadata);
  }

  public Mono<Long> saveCountMetadata(String countKey, Long ticketCount) {
    return reactiveSendMetadataService.countTicket(countKey, ticketCount);
  }

  public Mono<UUID> enqueueScheduleTicket(RecordEntryScheduleTicket recordEntryScheduleTicket) {
    return sendTicketService.enqueue(recordEntryScheduleTicket);
  }

  public Mono<UUID> enqueueRecipientGroupSendTicket(RecipientGroupSendTicket recipientGroupSendTicket) {
    return sendTicketService.enqueue(recipientGroupSendTicket);
  }
}
