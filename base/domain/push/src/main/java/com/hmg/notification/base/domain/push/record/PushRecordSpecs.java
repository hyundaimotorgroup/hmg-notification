package com.hmg.notification.base.domain.push.record;

import java.time.ZonedDateTime;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public class PushRecordSpecs {

  static Specification<PushRecordEntity> equalId(Integer id) {
    return ((root, query, cb) -> cb.equal(root.get("id"), id));
  }

  static Specification<PushRecordEntity> equalApplicationId(UUID applicationId) {
    return ((root, query, cb) -> cb.equal(root.get("applicationId"), applicationId));
  }

  static Specification<PushRecordEntity> equalProductId(UUID productId) {
    return ((root, query, cb) -> cb.equal(root.get("productId"), productId));
  }

  static Specification<PushRecordEntity> equalTemplateId(UUID templateId) {
    return ((root, query, cb) -> cb.equal(root.get("templateId"), templateId));
  }

  static Specification<PushRecordEntity> equalTemplateName(String templateName) {
    return ((root, query, cb) -> cb.equal(root.get("templateName"), templateName));
  }

  static Specification<PushRecordEntity> equalDeviceId(UUID deviceId) {
    return ((root, query, cb) -> cb.equal(root.get("deviceId"), deviceId));
  }

  static Specification<PushRecordEntity> equalAlias(String alias) {
    return ((root, query, cb) -> cb.equal(root.get("alias"), alias));
  }

  static Specification<PushRecordEntity> equalStatus(String status) {
    return ((root, query, cb) -> cb.equal(root.get("status"), status));
  }

  static Specification<PushRecordEntity> equalEntryId(UUID entryId) {
    return ((root, query, cb) -> cb.equal(root.get("uniqueKey").get("entryId"), entryId));
  }

  static Specification<PushRecordEntity> equalBulkRecordNumber(Long bulkRecordNumber) {
    if (bulkRecordNumber == null)
      return null;

    final String collectorId = Long.toString(bulkRecordNumber).substring(0, 13);
    final String recordSequence = Long.toString(bulkRecordNumber).substring(13);

    return ((root, query, cb) -> cb
        .and(
            cb.equal(root.get("uniqueKey").get("collectorId"), Long.valueOf(collectorId)),
            cb.equal(root.get("uniqueKey").get("recordSequence"), Long.valueOf(recordSequence))
        ));
  }

  static Specification<PushRecordEntity> betweenFromToCreatedAt(ZonedDateTime from, ZonedDateTime to) {
    return ((root, query, cb) -> cb.between(root.get("createdAt"), from, to));
  }

  static Specification<PushRecordEntity> equalQueryByQueryTarget(final String query, final String queryTarget) {
    return switch (queryTarget) {
      case "templateId" -> equalTemplateId(UUID.fromString(query));
      case "deviceId" -> equalDeviceId(UUID.fromString(query));
      case "alias" -> equalAlias(query);
      case "status" -> equalStatus(query);
      case "templateName" -> equalTemplateName(query);
      case "recordId" -> equalEntryId(UUID.fromString(query));
      default -> null;
    };
  }
}