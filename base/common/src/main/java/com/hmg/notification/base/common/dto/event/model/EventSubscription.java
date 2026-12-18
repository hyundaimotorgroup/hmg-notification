package com.hmg.notification.base.common.dto.event.model;

import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.event.enumerate.EventSubscriptionType;

public interface EventSubscription {

  Integer id();

  NotificationType notificationType();

  EventSubscriptionType eventType();

  String groupId();

  Boolean enabled();
}
