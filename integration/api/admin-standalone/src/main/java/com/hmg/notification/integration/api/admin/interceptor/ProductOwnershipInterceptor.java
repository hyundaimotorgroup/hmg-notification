package com.hmg.notification.integration.api.admin.interceptor;

import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
@RequiredArgsConstructor
public class ProductOwnershipInterceptor implements HandlerInterceptor {

  private final UUID adminProductId;

  @Override
  public boolean preHandle(
      HttpServletRequest request,
      HttpServletResponse response,
      Object handler) {

    RequestBinding requestBinding = (RequestBinding) request.getAttribute("RequestBinding");
    if (requestBinding == null || requestBinding.productId() == null) {
      log.debug("ProductOwnershipInterceptor: no RequestBinding found");
      throw AdminException.of(ErrorType.INVALID_API_ERROR);
    }

    UUID callerProductId = requestBinding.productId();
    if (!callerProductId.equals(adminProductId)) {
      log.debug("ProductOwnershipInterceptor: admin access required; callerProductId={}", callerProductId);
      throw AdminException.of(ErrorType.INVALID_API_ERROR);
    }

    return true;
  }
}