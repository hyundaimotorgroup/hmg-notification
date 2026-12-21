package com.hmg.notification.base.domain.whatsapp.record;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppRecordStatusType;
import java.time.ZonedDateTime;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public class WhatsAppRecordSpecs {

  static Specification<WhatsAppRecordEntity> equalRecipientNumber(String recipientNumber) {
    return ((root, query, cb) -> cb.equal(root.get("recipientNumber"), recipientNumber));
  }

  static Specification<WhatsAppRecordEntity> equalSender(String sender) {
    return ((root, query, cb) -> cb.equal(root.get("sender"), sender));
  }

  static Specification<WhatsAppRecordEntity> equalEntryId(UUID recordEntryId) {
    return ((root, query, cb) -> cb.equal(root.get("entryId"), recordEntryId));
  }

  static Specification<WhatsAppRecordEntity> equalProductId(UUID productId) {
    return ((root, query, cb) -> cb.equal(root.get("productId"), productId));
  }

  static Specification<WhatsAppRecordEntity> equalTemplateId(UUID templateId) {
    return ((root, query, cb) -> cb.equal(root.get("templateId"), templateId));
  }

  static Specification<WhatsAppRecordEntity> equalStatus(WhatsAppRecordStatusType status) {
    return ((root, query, cb) -> cb.equal(root.get("status"), status));
  }

  static Specification<WhatsAppRecordEntity> equalTemplateName(String templateName) {
    return ((root, query, cb) -> cb.equal(root.get("templateName"), templateName));
  }

  static Specification<WhatsAppRecordEntity> betweenFromToCreatedAt(ZonedDateTime from, ZonedDateTime to) {
    return ((root, query, cb) -> cb.between(root.get("createdAt"), from, to));
  }
}
