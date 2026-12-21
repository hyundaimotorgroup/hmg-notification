package com.hmg.notification.base.domain.rcs.record;

import com.hmg.notification.base.common.dto.rcs.enumerate.RcsRecordStatusType;
import com.hmg.notification.base.domain.rcs.record.model.entity.RcsRecordEntity;
import java.time.ZonedDateTime;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public final class RcsRecordSpecs {

  private RcsRecordSpecs() {}

  static Specification<RcsRecordEntity> equalRecipientNumber(final String recipientNumber) {
    return (((root, query, cb) -> cb.equal(root.get("recipientNumber"), recipientNumber)));
  }

  static Specification<RcsRecordEntity> equalSender(final String sender) {
    return (((root, query, cb) -> cb.equal(root.get("sender"), sender)));
  }

  static Specification<RcsRecordEntity> equalEntryId(final UUID entryId) {
    return (((root, query, cb) -> cb.equal(root.get("entryId"), entryId)));
  }

  static Specification<RcsRecordEntity> equalProductId(final UUID productId) {
    return (((root, query, cb) -> cb.equal(root.get("productId"), productId)));
  }

  static Specification<RcsRecordEntity> equalTemplateId(final UUID templateId) {
    return (((root, query, cb) -> cb.equal(root.get("templateId"), templateId)));
  }

  static Specification<RcsRecordEntity> equalTemplateName(final String templateName) {
    return (((root, query, cb) -> cb.equal(root.get("templateName"), templateName)));
  }

  static Specification<RcsRecordEntity> equalStatus(final RcsRecordStatusType status) {
    return (((root, query, cb) -> cb.equal(root.get("status"), status)));
  }

  static Specification<RcsRecordEntity> betweenFromToCreatedAt(final ZonedDateTime from, final ZonedDateTime to) {
    return (((root, query, cb) -> cb.between(root.get("createdAt"), from, to)));
  }
}
