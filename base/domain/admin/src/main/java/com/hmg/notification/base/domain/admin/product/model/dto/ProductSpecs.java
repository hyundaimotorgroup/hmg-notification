package com.hmg.notification.base.domain.admin.product.model.dto;

import com.hmg.notification.base.domain.admin.product.ProductEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public final class ProductSpecs {

  private ProductSpecs() {
  }

  public static Specification<ProductEntity> equalProductIds(final List<UUID> productIds) {
    return ((root, query, cb) -> root.get("id").in(productIds));
  }

  public static Specification<ProductEntity> equalCorpNo(final String corpNo) {
    return ((root, query, cb) -> cb.equal(root.get("corpNo"), corpNo));
  }

  public static Specification<ProductEntity> equalEnabled(final boolean enabled) {
    return ((root, query, cb) -> cb.equal(root.get("enabled"), enabled));
  }

}
