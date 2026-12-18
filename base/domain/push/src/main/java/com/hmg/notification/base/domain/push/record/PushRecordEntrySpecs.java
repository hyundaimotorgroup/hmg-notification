package com.hmg.notification.base.domain.push.record;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.push.enumerate.PushRecordEntrySearchType;
import com.hmg.notification.base.common.dto.push.enumerate.PushRecordEntryStatusType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordEntrySearchType;
import java.time.ZonedDateTime;
import java.util.UUID;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.data.jpa.domain.Specification;

public class PushRecordEntrySpecs {

  static Specification<PushRecordEntryEntity> equalApplicationId(final UUID applicationId) {
    return ((root, query, cb) -> cb.equal(root.get("applicationId"), applicationId));
  }

  static Specification<PushRecordEntryEntity> equalRecordId(final UUID recordId) {
    return ((root, query, cb) -> cb.equal(root.get("id"), recordId));
  }

  static Specification<PushRecordEntryEntity> equalTemplateId(final UUID templateId) {
    return ((root, query, cb) -> cb.equal(root.get("templateId"), templateId));
  }

  static Specification<PushRecordEntryEntity> equalTemplateName(final String templateName) {
    return ((root, query, cb) -> cb.equal(root.get("templateName"), templateName));
  }

  static Specification<PushRecordEntryEntity> equalSendType(final SendType sendType) {
    return ((root, query, cb) -> cb.equal(root.get("sendType"), sendType));
  }

  static Specification<PushRecordEntryEntity> betweenFromToCreatedAt(ZonedDateTime from, ZonedDateTime to) {
    return ((root, query, cb) -> cb.between(root.get("createdAt"), from, to));
  }

  static Specification<PushRecordEntryEntity> equalSearchKeywordBySearchField(final String keyword, final String field) {
    var searchTypeField = EnumUtils.getEnumIgnoreCase(PushRecordEntrySearchType.class, field);
    return switch (searchTypeField) {
      case PushRecordEntrySearchType.RECORD_ID -> equalRecordId(UUID.fromString(keyword));
      case PushRecordEntrySearchType.TEMPLATE_NAME -> equalTemplateName(keyword);
      case PushRecordEntrySearchType.TEMPLATE_ID -> equalTemplateId(UUID.fromString(keyword));
      default -> null;
    };
  }

  static Specification<PushRecordEntryEntity> equalStatus(final PushRecordEntryStatusType status) {
    return ((root, query, cb) -> {
      var now = ZonedDateTime.now();
      return switch (status) {
        case PushRecordEntryStatusType.BULK_SEND_ACCEPTED -> cb.and(
            cb.isNull(root.get("canceledAt")),
            cb.greaterThan(root.get("scheduledAt"), now),
            cb.greaterThan(root.get("submitClosedAt"), now)
        );
        case PushRecordEntryStatusType.BULK_SEND_SUBMITTING -> cb.or(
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
        case PushRecordEntryStatusType.BULK_SEND_STOPPED -> cb.or(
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
        case PushRecordEntryStatusType.BULK_SEND_CANCELED -> cb.or(
            cb.and(
                cb.isNotNull(root.get("canceledAt")),
                cb.lessThan(root.get("canceledAt"), root.get("scheduledAt"))
            )
        );
        case PushRecordEntryStatusType.BULK_SEND_FINISHED -> cb.and(
            cb.lessThan(root.get("submitClosedAt"), now),
            cb.isNull(root.get("canceledAt"))
        );
        default -> null;
      };
    });
  }
}
