package com.hmg.notification.base.domain.admin.applications.whatsapp.model.entity;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public final class WhatsAppApplicationSpecs {

  private WhatsAppApplicationSpecs() {
  }

  public static Specification<WhatsAppApplicationEntity> equalBusinessAccountId(String businessAccountId) {
    return ((root, query, cb) -> cb.equal(root.get("businessAccountId"), businessAccountId));
  }

  public static Specification<WhatsAppApplicationEntity> equalRegion(ApplicationRegion region) {
    return ((root, query, cb) -> cb.equal(root.get("region"), region));
  }

  public static Specification<WhatsAppApplicationEntity> equalProductId(UUID productId) {
    return ((root, query, cb) -> cb.equal(root.get("productId"), productId));
  }

  public static Specification<WhatsAppApplicationEntity> equalEnabled(Boolean enabled) {
    return ((root, query, cb) -> cb.equal(root.get("enabled"), enabled));
  }

}
