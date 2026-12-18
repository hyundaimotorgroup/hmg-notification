package com.hmg.notification.integration.api.send.service;

import com.hmg.notification.backends.send.BulkSendService;
import com.hmg.notification.backends.send.RecipientGroupService;
import com.hmg.notification.base.common.ticket.event.RecipientGroupSendEvent;
import com.hmg.notification.base.common.ticket.event.ResendEvent;
import com.hmg.notification.base.common.ticket.event.ScheduleEvent;
import com.hmg.notification.base.common.ticket.event.SendEvent;
import com.hmg.notification.base.common.ticket.event.SendEventTarget;
import com.hmg.notification.base.common.ticket.metadata.RecordMetadata;
import com.hmg.notification.base.common.ticket.ticket.RecordTicket;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class BulkSendApiService {

  private final BulkSendService bulkSendService;
  private final RecipientGroupService recipientGroupService;
  private final RecordSequenceCounter recordSequenceCounter;

  public BulkSendApiService(
      BulkSendService bulkSendService,
      RecipientGroupService recipientGroupService,
      RecordSequenceCounter recordSequenceCounter) {
    this.bulkSendService = bulkSendService;
    this.recipientGroupService = recipientGroupService;
    this.recordSequenceCounter = recordSequenceCounter;
  }

  public Long getLastSequenceAndIncrement(UUID recordEntryId, long amount) {
    return recordSequenceCounter.getSequenceAndIncrement(recordEntryId, amount);
  }

  public Mono<Long> initialSend(SendEvent sendEvent) {
    return initialSend(sendEvent, List.of());
  }

  public Mono<Long> initialSend(SendEvent sendEvent, List<SendEventTarget> sendEventTargets) {
    var productId = sendEvent.productId();
    var applicationId = sendEvent.applicationId();
    var recordEntryId = sendEvent.recordEntryId();
    var recordEntryMetadata = sendEvent.toRecordEntryMetadata();
    var countKey = recordEntryMetadata.getCountKey();

    var sendEventTargetFlux = Flux.fromIterable(sendEventTargets).cache();
    return Mono.defer(() -> bulkSendService.cacheRecordEntryMetadata(recordEntryMetadata))
        .flatMap(unused -> bulkSendService.enqueueRecordEntryTicket(sendEvent.toRecordEntryTicket()))
        .onErrorResume(throwable ->
            bulkSendService.cleanUp(recordEntryMetadata)
                .then(Mono.error(throwable)))
        .flatMap(unused -> bulkSendService.enqueueRecordTicket(generateRecordTicketFlux(sendEventTargetFlux)))
        .flatMap(ticketCount -> bulkSendService.saveCountMetadata(countKey, ticketCount))
        .doOnSuccess(unused -> bulkSendService.cacheRecordMetadata(generateRecordMetadataFlux(sendEventTargetFlux))
            .subscribe(
                recordMetadataConsumer(productId, applicationId, recordEntryId),
                recordMetadataErrorConsumer(sendEventTargets.size(), productId, applicationId, recordEntryId)
            ))
        .doOnError(error -> log.error("Failed to execute initial send. productId={}, applicationId={}, recordEntryId={}",
            productId, applicationId, recordEntryId, error));
  }

  public Mono<Long> continuousSend(SendEvent sendEvent, List<SendEventTarget> sendEventTargets) {
    var productId = sendEvent.productId();
    var applicationId = sendEvent.applicationId();
    var recordEntryId = sendEvent.recordEntryId();
    var recordEntryMetadata = sendEvent.toRecordEntryMetadata();
    var countKey = recordEntryMetadata.getCountKey();

    var sendEventTargetFlux = Flux.fromIterable(sendEventTargets).cache();
    return Mono.defer(() -> bulkSendService.verifyRecordEntry(recordEntryMetadata))
        .flatMap(unused -> bulkSendService.enqueueRecordTicket(generateRecordTicketFlux(sendEventTargetFlux)))
        .flatMap(ticketCount -> bulkSendService.saveCountMetadata(countKey, ticketCount))
        .doOnSuccess(unused -> bulkSendService.cacheRecordMetadata(generateRecordMetadataFlux(sendEventTargetFlux))
            .subscribe(
                recordMetadataConsumer(productId, applicationId, recordEntryId),
                recordMetadataErrorConsumer(sendEventTargets.size(), productId, applicationId, recordEntryId)
            ))
        .doOnError(
            error -> log.error("Failed to execute continuous send. productId={}, applicationId={}, recordEntryId={}",
                productId, applicationId, recordEntryId, error));
  }

  public Mono<UUID> resend(final ResendEvent resendEvent) {
    return bulkSendService.enqueueRecordEntryResendTicket(resendEvent.toRecordEntryResendTicket())
        .doOnError(error -> log.error(
            "Failed to execute resend. resendEvent={}",
            resendEvent,
            error));
  }

  public Mono<UUID> scheduleSend(final ScheduleEvent scheduleEvent) {
    return bulkSendService.enqueueScheduleTicket(scheduleEvent.toRecordEntryScheduleTicket());
  }

  public Mono<UUID> recipientGroupSend(final RecipientGroupSendEvent recipientGroupSendEvent) {
    UUID groupId = recipientGroupSendEvent.groupId();
    String receiverTypeKey = recipientGroupSendEvent.getReceiverTypeKey();
    UUID productId = recipientGroupSendEvent.productId();
    UUID applicationId = recipientGroupSendEvent.applicationId();
    UUID recordEntryId = recipientGroupSendEvent.recordEntryId();
    return recipientGroupService.lockRecipientGroup(groupId, receiverTypeKey, productId, applicationId, recordEntryId)
        .flatMap(unused -> recipientGroupService.persistOrCleanUp(groupId, receiverTypeKey))
        .flatMap(unused -> bulkSendService.cacheRecordEntryMetadata(recipientGroupSendEvent.toRecordEntryMetadata()))
        .flatMap(unused -> bulkSendService.enqueueRecipientGroupSendTicket(recipientGroupSendEvent.toRecipientGroupSendTicket()));
  }

  private Flux<RecordMetadata> generateRecordMetadataFlux(Flux<SendEventTarget> sendEventTargets) {
    return sendEventTargets.map(SendEventTarget::toRecordMetadata);
  }

  private Flux<RecordTicket> generateRecordTicketFlux(Flux<SendEventTarget> sendEventTargets) {
    return sendEventTargets.map(SendEventTarget::toRecordTicket);
  }

  private static Consumer<Long> recordMetadataConsumer(UUID productId, UUID applicationId, UUID recordEntryId) {
    return recordMetadataAccepted -> log.debug("Record metadata cached. productId={}, applicationId={}, recordEntryId={}, accepted={}",
        productId, applicationId, recordEntryId, recordMetadataAccepted);
  }

  private static Consumer<Throwable> recordMetadataErrorConsumer(
      int eventTargetSize,
      UUID productId,
      UUID applicationId,
      UUID recordEntryId) {
    return error -> log.error("Failed to cache record metadata. productId={}, applicationId={}, recordEntryId={}, tried={}",
        productId, applicationId, recordEntryId, eventTargetSize, error);
  }
}
