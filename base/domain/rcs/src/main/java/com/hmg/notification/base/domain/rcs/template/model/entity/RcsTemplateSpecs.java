package com.hmg.notification.base.domain.rcs.template.model.entity;

import com.hmg.notification.base.common.dto.rcs.enumerate.RcsContentType;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public final class RcsTemplateSpecs {

  private RcsTemplateSpecs() {
  }

  public static Specification<RcsTemplatePayloadEntity> equalProductId(UUID productId) {
    return (root, query, cb) -> cb.equal(root.get("entry").get("productId"), productId);
  }

  public static Specification<RcsTemplatePayloadEntity> equalName(String name) {
    return (root, query, cb) -> cb.equal(root.get("entry").get("name"), name);
  }

  public static Specification<RcsTemplatePayloadEntity> equalLabel(String label) {
    return (root, query, cb) -> cb.equal(root.get("entry").get("label"), label);
  }

  public static Specification<RcsTemplatePayloadEntity> equalContentType(RcsContentType contentType) {
    return (root, query, cb) -> cb.equal(root.get("contentType"), contentType);
  }

  public static Specification<RcsTemplatePayloadEntity> archivedIsFalse() {
    return (root, query, cb) -> cb.isFalse(root.get("archived"));
  }

  public static Specification<RcsTemplatePayloadEntity> enabledIsTrue() {
    return (root, query, cb) -> cb.isTrue(root.get("entry").get("enabled"));
  }
}