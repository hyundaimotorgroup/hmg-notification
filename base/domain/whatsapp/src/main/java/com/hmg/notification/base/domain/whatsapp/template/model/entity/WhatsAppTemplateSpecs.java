package com.hmg.notification.base.domain.whatsapp.template.model.entity;

import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public final class WhatsAppTemplateSpecs {

  private WhatsAppTemplateSpecs() {
  }

  public static Specification<WhatsAppTemplatePayloadWithEntryEntity> equalBusinessAccountId(String businessAccountId) {
    return ((root, query, cb) -> cb.equal(root.get("businessAccountId"), businessAccountId));
  }

  public static Specification<WhatsAppTemplatePayloadWithEntryEntity> equalSender(String sender) {
    return ((root, query, cb) -> cb.equal(root.get("sender"), sender));
  }

  public static Specification<WhatsAppTemplatePayloadWithEntryEntity> equalName(String name) {
    return ((root, query, cb) -> cb.equal(root.get("name"), name));
  }

  public static Specification<WhatsAppTemplatePayloadWithEntryEntity> equalLabel(String label) {
    return ((root, query, cb) -> cb.equal(root.get("label"), label));
  }

  public static Specification<WhatsAppTemplatePayloadWithEntryEntity> equalStatus(String status) {
    return ((root, query, cb) -> cb.equal(root.get("status"), status));
  }

  public static Specification<WhatsAppTemplatePayloadWithEntryEntity> equalProductId(UUID productId) {
    return ((root, query, cb) -> cb.equal(root.get("productId"), productId));
  }

}
