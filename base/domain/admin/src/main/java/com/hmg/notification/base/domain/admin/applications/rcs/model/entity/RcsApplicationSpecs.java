package com.hmg.notification.base.domain.admin.applications.rcs.model.entity;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public final class RcsApplicationSpecs {

  private RcsApplicationSpecs() {}

  public static Specification<RcsApplicationEntity>equalSender(String sender) {
    return ((root, query, cb) -> cb.equal(root.get("sender"), sender));
  }

  public static Specification<RcsApplicationEntity> equalRegion(ApplicationRegion region) {
    return ((root, query, cb) -> cb.equal(root.get("region"), region));
  }

  public static Specification<RcsApplicationEntity> equalProductId(UUID productId) {
    return ((root, query, cb) -> cb.equal(root.get("productId"), productId));
  }

  public static Specification<RcsApplicationEntity> equalBrand(String brand) {
    return ((root, query, cb) -> cb.equal(root.get("brand"), brand));
  }

  public static Specification<RcsApplicationEntity> equalEnabled(Boolean enabled) {
    return ((root, query, cb) -> cb.equal(root.get("enabled"), enabled));
  }
}
