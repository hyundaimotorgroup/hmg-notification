package com.hmg.notification.base.common.dto.event.model;

import com.hmg.notification.base.common.support.Creatable;
import com.hmg.notification.base.common.support.Updatable;
import java.util.UUID;

public interface EventSubscriptionResult extends EventSubscription, Creatable, Updatable {

  UUID productId();
}
