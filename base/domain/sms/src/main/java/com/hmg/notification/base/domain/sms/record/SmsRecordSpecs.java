package com.hmg.notification.base.domain.sms.record;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import jakarta.persistence.criteria.CriteriaBuilder.In;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public class SmsRecordSpecs {

  static Specification<SmsRecordEntity> equalRecipientNumber(String recipientNumber) {
    return ((root, query, cb) -> cb.equal(root.get("recipientNumber"), recipientNumber));
  }

  static Specification<SmsRecordEntity> equalSenderNumber(String senderNumber) {
    return ((root, query, cb) -> cb.equal(root.get("senderNumber"), senderNumber));
  }

  static Specification<SmsRecordEntity> equalOptOutNumber(String optOutNumber) {
    return ((root, query, cb) -> cb.equal(root.get("optOutNumber"), optOutNumber));
  }

  static Specification<SmsRecordEntity> equalEntryId(UUID recordEntryId) {
    return ((root, query, cb) -> cb.equal(root.get("uniqueKey").get("entryId"), recordEntryId));
  }

  static Specification<SmsRecordEntity> equalId(Integer recordId) {
    return ((root, query, cb) -> cb.equal(root.get("id"), recordId));
  }

  static Specification<SmsRecordEntity> equalProductId(UUID productId) {
    return ((root, query, cb) -> cb.equal(root.get("productId"), productId));
  }

  static Specification<SmsRecordEntity> equalTemplateId(UUID templateId) {
    return ((root, query, cb) -> cb.equal(root.get("templateId"), templateId));
  }

  static Specification<SmsRecordEntity> equalStatus(String status) {
    return ((root, query, cb) -> cb.equal(root.get("status"), status));
  }

  static Specification<SmsRecordEntity> equalTemplateName(String templateName) {
    return ((root, query, cb) -> cb.equal(root.get("templateName"), templateName));
  }

  static Specification<SmsRecordEntity> inSmsTypes(List<SmsType> smsTypes) {
    return ((root, query, cb) -> {
      In<Object> inBuilder = cb.in(root.get("type"));
      for (SmsType type : smsTypes) {
        inBuilder.value(type.name());
      }
      return inBuilder;
    });
  }

  static Specification<SmsRecordEntity> betweenFromToCreatedAt(ZonedDateTime from, ZonedDateTime to) {
    return ((root, query, cb) -> cb.between(root.get("createdAt"), from, to));
  }

  public static Specification<SmsRecordEntity> equalBillingKey(String billingKey) {
    return ((root, query, cb) -> cb.equal(root.get("billingKey"), billingKey));
  }
}
