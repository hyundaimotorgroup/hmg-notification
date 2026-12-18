package com.hmg.notification.base.common.dto.admin.model.billing;

import java.time.ZonedDateTime;

public interface BillingKeyProductProjection extends BillingKeyPlatform {

  byte[] getId();
  String getName();
  String getDescription();
  Boolean getDeleted();
  ZonedDateTime getCreatedAt();
  String getCreatedBy();
  ZonedDateTime getDeletedAt();
  String getDeletedBy();
}
