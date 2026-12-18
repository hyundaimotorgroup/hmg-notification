package com.hmg.notification.base.common.config;

import org.springframework.core.Ordered;

public class FilterOrder {
  public static final int ACCESS_LOG_FILTER = Ordered.HIGHEST_PRECEDENCE + 4;
  public static final int ADMIN_TOKEN_COOKIE_FILTER = Ordered.HIGHEST_PRECEDENCE + 5;
  public static final int USER_TOKEN_CHECK_FILTER = Ordered.HIGHEST_PRECEDENCE + 6;
  public static final int API_KEY_CHECK_FILTER = Ordered.HIGHEST_PRECEDENCE + 6;
  public static final int PROJECT_DETAIL_CHECK_FILTER = Ordered.HIGHEST_PRECEDENCE + 7;
  public static final int REQUEST_BINDING_CHECK_FILTER = Ordered.HIGHEST_PRECEDENCE + 8;
}
