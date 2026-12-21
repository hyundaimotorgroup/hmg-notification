package com.hmg.notification.base.web.auth.utils;

import com.hmg.notification.base.web.auth.model.RequestBinding;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.springframework.web.context.request.ServletRequestAttributes;

@Slf4j
public class RequestBindingUtils {

  public static RequestBinding extractRequestBinding(
      final JoinPoint joinPoint,
      final ServletRequestAttributes requestAttributes) {
    if (requestAttributes == null) {
      log.warn("requestAttributes is null");
      return null;
    }

    RequestBinding requestBinding = null;
    for (var parameter : joinPoint.getArgs()) {
      if (parameter instanceof RequestBinding) {
        requestBinding = (RequestBinding) parameter;
      }
    }

    return requestBinding;
  }
}
