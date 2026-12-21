package com.hmg.notification.base.domain.event;

import com.hmg.notification.base.common.dto.event.model.EventSendResult;
import com.hmg.notification.base.domain.event.message.EventSubscriptionService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@EnableAsync
public class EventSubscriptionListener {

  private final EventSubscriptionService eventSubscriptionService;
  private final EventSubscriptionProducer eventSubscriptionProducer;

  public EventSubscriptionListener(
      final EventSubscriptionService eventSubscriptionService,
      final EventSubscriptionProducer eventSubscriptionProducer) {
    this.eventSubscriptionService = eventSubscriptionService;
    this.eventSubscriptionProducer = eventSubscriptionProducer;
  }


  @Async("eventSubscriptionThreadPool")
  @TransactionalEventListener(
      classes = {EventSendResult.class},
      phase = TransactionPhase.AFTER_COMMIT
    )
  public void handlePushRequestProduce(EventSendResult event) {
    final var subscription = eventSubscriptionService
        .getEnabledSubscribe(event.productId(), event.notificationType(), event.eventType());
    if (subscription == null)
      return;

    eventSubscriptionProducer.send(event.productId(), event);
  }

}
