package com.hmg.notification.base.common.dto.admin.model.billing;

public interface BillingKeyPlatformResult {

  String id();

  String productId();

  String productName();

  String billingKey();

  String cspBillingKey();

  String description();

  String sendType();
}
