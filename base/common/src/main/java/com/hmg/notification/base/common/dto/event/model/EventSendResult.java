package com.hmg.notification.base.common.dto.event.model;

import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.event.enumerate.EventSubscriptionType;
import java.time.ZonedDateTime;
import java.util.UUID;

public interface EventSendResult {

  EventSubscriptionType eventType();

  UUID productId();

  UUID applicationId();

  NotificationType notificationType();

  ZonedDateTime eventTime();

  RecordStatusChangedResult recordDetail();


}
