package com.hmg.notification.integration.api.send.service;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class RecordSequenceCounter {

  private final ConcurrentMap<UUID, AtomicLong> sequenceMap;

  public RecordSequenceCounter() {
    this.sequenceMap = new ConcurrentHashMap<>();
  }

  public long getSequenceAndIncrement(UUID recordEntryId, long amount) {
    return sequenceMap.computeIfAbsent(recordEntryId, key -> new AtomicLong(0L))
        .getAndAdd(amount);
  }
}
