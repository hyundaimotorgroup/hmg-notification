package com.hmg.notification.backends.notifier;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReentrantLock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DynamicForkJoinPoolManager {

  private final AtomicReference<ForkJoinPool> currentPool = new AtomicReference<>();
  private final ReentrantLock lock = new ReentrantLock();
  private int poolSize;

  public DynamicForkJoinPoolManager(ParallelismProperties parallelismProperties) {
    if (parallelismProperties.forkJoin() == null ||
        parallelismProperties.forkJoin().poolSize() == null) {
      this.poolSize = Runtime.getRuntime().availableProcessors();
    } else {
      this.poolSize = parallelismProperties.forkJoin().poolSize();
    }
    this.currentPool.set(new ForkJoinPool(poolSize));
  }

  public ForkJoinPool getForkJoinPool() {
    if (currentPool.get().isShutdown()) {
      lock.lock();
      try {
        if (currentPool.get().isShutdown()) {
          currentPool.set(new ForkJoinPool(poolSize));
          log.info("ForkJoinPool initialized with poolSize={}", poolSize);
        }
      } finally {
        lock.unlock();
      }
    }
    log.debug("Current ForkJoinPool size: {}", currentPool.get().getParallelism());
    return currentPool.get();
  }

  public void updateParallelism(int poolSize) {
    log.info("Modifying ForkJoinPool parallelism to {}", poolSize);
    this.poolSize = poolSize;
    currentPool.get().shutdown();
    log.info("ForkJoinPool shutdown called");
  }
}
