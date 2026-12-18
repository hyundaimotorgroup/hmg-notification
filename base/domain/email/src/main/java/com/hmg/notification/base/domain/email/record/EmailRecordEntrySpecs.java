package com.hmg.notification.base.domain.email.record;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordEntrySearchType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordEntryStatusType;
import java.time.ZonedDateTime;
import java.util.UUID;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.data.jpa.domain.Specification;

public class EmailRecordEntrySpecs {

  static Specification<EmailRecordEntryEntity> equalProductId(final UUID productId) {
    return ((root, query, cb) -> cb.equal(root.get("productId"), productId));
  }

  static Specification<EmailRecordEntryEntity> equalApplicationId(final UUID applicationId) {
    return ((root, query, cb) -> cb.equal(root.get("applicationId"), applicationId));
  }

  static Specification<EmailRecordEntryEntity> equalRecordId(final UUID recordId) {
    return ((root, query, cb) -> cb.equal(root.get("id"), recordId));
  }

  static Specification<EmailRecordEntryEntity> equalTemplateId(final UUID templateId) {
    return ((root, query, cb) -> cb.equal(root.get("templateId"), templateId));
  }

  static Specification<EmailRecordEntryEntity> equalTemplateName(final String templateName) {
    return ((root, query, cb) -> cb.equal(root.get("templateName"), templateName));
  }

  static Specification<EmailRecordEntryEntity> equalFromEmail(final String fromEmail) {
    return ((root, query, cb) -> cb.equal(root.get("fromEmail"), fromEmail));
  }

  static Specification<EmailRecordEntryEntity> equalSendType(final SendType sendType) {
    return ((root, query, cb) -> cb.equal(root.get("sendType"), sendType));
  }

  static Specification<EmailRecordEntryEntity> betweenFromToCreatedAt(final ZonedDateTime from, final ZonedDateTime to) {
    return ((root, query, cb) -> cb.between(root.get("createdAt"), from, to));
  }

  static Specification<EmailRecordEntryEntity> equalSearchKeywordBySearchField(final String keyword, final String field) {
    var searchField = EnumUtils.getEnumIgnoreCase(EmailRecordEntrySearchType.class, field);
    return switch (searchField) {
      case EmailRecordEntrySearchType.RECORD_ID -> equalRecordId(UUID.fromString(keyword));
      case EmailRecordEntrySearchType.TEMPLATE_ID -> equalTemplateId(UUID.fromString(keyword));
      case EmailRecordEntrySearchType.TEMPLATE_NAME -> equalTemplateName(keyword);
      case EmailRecordEntrySearchType.FROM_EMAIL -> equalFromEmail(keyword);
      default -> null;
    };
  }

  static Specification<EmailRecordEntryEntity> equalStatus(final EmailRecordEntryStatusType status) {
    return ((root, query, cb) -> {
      var now = ZonedDateTime.now();
      return switch (status) {
        case EmailRecordEntryStatusType.BULK_SEND_ACCEPTED -> cb.and(
            cb.isNull(root.get("canceledAt")),
            cb.greaterThan(root.get("scheduledAt"), now),
            cb.greaterThan(root.get("submitClosedAt"), now)
        );
        case EmailRecordEntryStatusType.BULK_SEND_SUBMITTING -> cb.or(
            cb.and(
                cb.isNull(root.get("canceledAt")),
                cb.lessThanOrEqualTo(root.get("scheduledAt"), now),
                cb.greaterThan(root.get("submitClosedAt"), now)
            ),
            cb.and(
                cb.isNull(root.get("canceledAt")),
                cb.isNull(root.get("scheduledAt")),
                cb.greaterThan(root.get("submitClosedAt"), now)
            )
        );
        case EmailRecordEntryStatusType.BULK_SEND_STOPPED -> cb.or(
            cb.and(
                cb.isNotNull(root.get("canceledAt")),
                cb.greaterThanOrEqualTo(root.get("canceledAt"), root.get("scheduledAt"))
            ),
            cb.and(
                cb.isNotNull(root.get("canceledAt")),
                cb.isNull(root.get("scheduledAt")),
                cb.lessThan(root.get("submitClosedAt"), now)
            )
        );
        case EmailRecordEntryStatusType.BULK_SEND_CANCELED -> cb.or(
            cb.and(
                cb.isNotNull(root.get("canceledAt")),
                cb.lessThan(root.get("canceledAt"), root.get("scheduledAt"))
            )
        );
        case EmailRecordEntryStatusType.BULK_SEND_FINISHED -> cb.and(
            cb.lessThan(root.get("submitClosedAt"), now),
            cb.isNull(root.get("canceledAt"))
        );
        default -> null;
      };
    });
  }
}
