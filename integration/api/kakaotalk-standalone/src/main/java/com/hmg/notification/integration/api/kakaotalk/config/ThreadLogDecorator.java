package com.hmg.notification.integration.api.kakaotalk.config;

import org.slf4j.MDC;
import org.springframework.core.task.TaskDecorator;

public class ThreadLogDecorator implements TaskDecorator {

  @Override
  public Runnable decorate(Runnable runnable) {
    var contextMap = MDC.getCopyOfContextMap();

    return () -> {
      try {
        if (contextMap != null){
          MDC.setContextMap(contextMap);
        }
        runnable.run();
      } finally {
        MDC.clear();
      }
    };
  }
}
