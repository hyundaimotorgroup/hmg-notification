package com.hmg.notification.base.common.constant;

import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;

public final class TemplateKey {

  public static final String TEMPLATE_FORMAT = "templates:%s:{%s}:%s";

  public static String getTemplateKey(NotificationType notificationType, String productId,
      String entryId) {
    return String.format(TEMPLATE_FORMAT, notificationType.getName(), productId, entryId);
  }
}
