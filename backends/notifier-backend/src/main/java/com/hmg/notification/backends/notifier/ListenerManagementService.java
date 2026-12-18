package com.hmg.notification.backends.notifier;

import com.hmg.notification.base.common.ticket.ticket.ListenerToggleTicket.Action;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.listener.ConcurrentMessageListenerContainer;
import org.springframework.kafka.listener.MessageListenerContainer;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ListenerManagementService {

  private final KafkaListenerEndpointRegistry registry;

  public ListenerManagementService(KafkaListenerEndpointRegistry registry) {
    this.registry = registry;
  }

  private MessageListenerContainer getMessageListenerContainer(String topic) {
    var listenerId = topic + "-listener";
    var listenerContainer = registry.getListenerContainer(listenerId);
    if (listenerContainer == null) {
      log.error("Cannot find kafka listener container with listenerId={}", listenerId);
      return null;
    }
    return listenerContainer;
  }

  public void toggleStatus(String topic, Action action) {
    var listenerContainer = getMessageListenerContainer(topic);
    if (listenerContainer == null) {
      return;
    }
    log.info("Toggle start. action={} topic={} listenerContainer={}", action, topic, listenerContainer);
    switch (action) {
      case STOP -> listenerContainer.stop();
      case START -> listenerContainer.start();
      case PAUSE -> listenerContainer.pause();
      case RESUME -> listenerContainer.resume();
    }
    log.info("Toggle done. action={} topic={} listenerContainer={}", action, topic, listenerContainer);
  }

  public void modifyIdleBetweenPolls(String topic, long pollingIntervalMillis) {
    var listenerContainer = getMessageListenerContainer(topic);
    if (listenerContainer == null) {
      return;
    }
    log.info("Modifying idleBetweenPolls for topic={} into pollingIntervalMillis={} listenerContainer={}", topic, pollingIntervalMillis, listenerContainer);
    if (listenerContainer instanceof ConcurrentMessageListenerContainer<?, ?> concurrentListenerContainer) {
      concurrentListenerContainer.getContainers()
          .forEach(container -> container.getContainerProperties().setIdleBetweenPolls(pollingIntervalMillis));
    } else {
      listenerContainer.getContainerProperties().setIdleBetweenPolls(pollingIntervalMillis);
    }
    log.info("Modifying idleBetweenPolls done for topic={} into pollingIntervalMillis={} listenerContainer={}", topic, pollingIntervalMillis, listenerContainer);
  }

  public void modifyConcurrency(String topic, int concurrency) {
    var listenerContainer = getMessageListenerContainer(topic);
    if (listenerContainer == null) {
      return;
    }
    log.info("Modifying concurrency for topic={} into concurrency={} listenerContainer={}", topic, concurrency, listenerContainer);
    if (listenerContainer instanceof ConcurrentMessageListenerContainer<?, ?> concurrentMessageListenerContainer) {
      if (concurrentMessageListenerContainer.isRunning()) {
        concurrentMessageListenerContainer.stop();
        concurrentMessageListenerContainer.setConcurrency(concurrency);
        concurrentMessageListenerContainer.start();
      } else {
        concurrentMessageListenerContainer.setConcurrency(concurrency);
      }
    } else {
      log.warn("Modifying concurrency only supports for ConcurrentMessageListenerContainer. listenerContainer={}", listenerContainer);
      return;
    }
    log.info("Modifying concurrency done for topic={} into concurrency={} listenerContainer={}", topic, concurrency, listenerContainer);
  }
}
