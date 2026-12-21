package com.hmg.notification.base.common.dto.admin.model.billing;

import java.util.UUID;

public interface BillingKey {

  UUID id();

  UUID productId();

  String billingKey();

  String description();

  Boolean deleted();
}
