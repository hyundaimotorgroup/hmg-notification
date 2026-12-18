package com.hmg.notification.base.domain.admin.billings;

import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public final class BillingKeySpecs {

  static Specification<BillingKeyEntity> equalProductId(UUID productId) {
    return (root, query, cb) -> cb.equal(root.get("productId"), productId);
  }

  static Specification<BillingKeyEntity> likeBillingKey(String billingKey) {
    return (root, query, cb) -> cb.like(root.get("billingKey"), billingKey + "%");
  }

  public static Specification<BillingKeyEntity> equalDeleted(Boolean deleted) {
    return ((root, query, cb) -> cb.equal(root.get("deleted"), deleted));
  }
}
