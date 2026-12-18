package com.hmg.notification.integration.api.push.interceptor;

import com.hmg.notification.backends.admin.AdminService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.UUID;
import lombok.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class ApiKeyInterceptor implements HandlerInterceptor {

  public static final String X_HMG_NOTIFICATION_API_KEY_HEADER = "X-HMG-NOTIFICATION-API-KEY";
  public static final String X_HMG_NOTIFICATION_SECRET_HEADER = "X-HMG-NOTIFICATION-PRODUCT-ID";
  private final AdminService adminService;

  public ApiKeyInterceptor(@NonNull final AdminService adminService) {
    this.adminService = adminService;
  }

  public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) {
    var apiKey = req.getHeader(X_HMG_NOTIFICATION_API_KEY_HEADER);
    var productId = req.getHeader(X_HMG_NOTIFICATION_SECRET_HEADER);

    return adminService.validate(UUID.fromString(productId), UUID.fromString(apiKey));
  }
}
