package com.hmg.notification.base.domain.email.record;

import com.hmg.notification.base.common.dto.webhook.enumerate.AwsSesNotificationType;
import java.time.ZonedDateTime;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public class EmailRecordSpecs {

  static Specification<EmailRecordEntity> equalRecipientEmail(String recipient) {
    return ((root, query, cb) -> cb.equal(root.get("recipientEmail"), recipient));
  }

  static Specification<EmailRecordEntity> equalSenderEmail(String sender) {
    return ((root, query, cb) -> cb.equal(root.get("senderEmail"), sender));
  }

  static Specification<EmailRecordEntity> equalEntryId(UUID recordEntryId) {
    return ((root, query, cb) -> cb.equal(root.get("uniqueKey").get("entryId"), recordEntryId));
  }

  static Specification<EmailRecordEntity> equalId(Integer recordId) {
    return ((root, query, cb) -> cb.equal(root.get("id"), recordId));
  }

  static Specification<EmailRecordEntity> equalProductId(UUID productId) {
    return ((root, query, cb) -> cb.equal(root.get("productId"), productId));
  }

  static Specification<EmailRecordEntity> equalTemplateId(UUID templateId) {
    return ((root, query, cb) -> cb.equal(root.get("templateId"), templateId));
  }

  static Specification<EmailRecordEntity> equalTemplateName(String templateName) {
    return ((root, query, cb) -> cb.equal(root.get("templateName"), templateName));
  }

  static Specification<EmailRecordEntity> betweenFromToCreatedAt(ZonedDateTime from, ZonedDateTime to) {
    return ((root, query, cb) -> cb.between(root.get("createdAt"), from, to));
  }

  static Specification<EmailRecordEntity> equalAwsMessageId(String awsMessageId) {
    return ((root, query, cb) -> cb.equal(root.get("awsMessageId"), awsMessageId));
  }

  static Specification<EmailRecordEntity> equalApplicationId(UUID applicationId) {
    return ((root, query, cb) -> cb.equal(root.get("applicationId"), applicationId));
  }

  static Specification<EmailRecordEntity> equalCollectorId(String collectorId) {
    return ((root, query, cb) -> cb.equal(root.get("uniqueKey").get("collectorId"), collectorId));
  }

  static Specification<EmailRecordEntity> equalRecordSequence(String recordSequence) {
    return ((root, query, cb) -> cb.equal(root.get("uniqueKey").get("recordSequence"), recordSequence));
  }

  static Specification<EmailRecordEntity> equalStatus(String status) {
    return ((root, query, cb) -> cb.equal(root.get("status"), status));
  }

  static Specification<EmailRecordEntity> equalEventType(AwsSesNotificationType eventType) {
    return ((root, query, cb) -> cb.equal(root.get("eventType"), eventType));
  }
}
