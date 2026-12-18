package com.hmg.notification.base.web.auth.apitype;

import static com.hmg.notification.base.web.auth.utils.RequestBindingUtils.extractRequestBinding;

import com.hmg.notification.base.common.error.ApiException;
import com.hmg.notification.base.common.error.ErrorType;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
@Slf4j
@Aspect
public class ConsoleApiAspect {

  @Pointcut("(within(@com.hmg.notification.base.web.auth.apitype.ConsoleApi *) && execution(* *(..))) || @annotation(com.hmg.notification.base.web.auth.apitype.ConsoleApi)")
  public void consoleApi() {}

  @Before("consoleApi()")
  public void before(final JoinPoint joinPoint) {
    final var requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
    final var requestBinding = extractRequestBinding(joinPoint, requestAttributes);
    if (requestBinding == null || requestBinding.isApi()) {
      throw ApiException.of(
          "API Not Supported",
          ErrorType.INVALID_API_ERROR);
    }
  }
}
