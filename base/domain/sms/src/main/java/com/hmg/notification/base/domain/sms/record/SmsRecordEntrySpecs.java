package com.hmg.notification.base.domain.sms.record;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordEntrySearchType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordEntryStatusType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import jakarta.persistence.criteria.CriteriaBuilder.In;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.data.jpa.domain.Specification;

public class SmsRecordEntrySpecs {

  static Specification<SmsRecordEntryEntity> equalProductId(final UUID productId) {
    return ((root, query, cb) -> cb.equal(root.get("productId"), productId));
  }

  static Specification<SmsRecordEntryEntity> equalApplicationId(final UUID applicationId) {
    return ((root, query, cb) -> cb.equal(root.get("applicationId"), applicationId));
  }

  static Specification<SmsRecordEntryEntity> equalRecordId(final UUID recordId) {
    return ((root, query, cb) -> cb.equal(root.get("id"), recordId));
  }

  static Specification<SmsRecordEntryEntity> equalTemplateId(final UUID templateId) {
    return ((root, query, cb) -> cb.equal(root.get("templateId"), templateId));
  }

  static Specification<SmsRecordEntryEntity> equalTemplateName(final String templateName) {
    return ((root, query, cb) -> cb.equal(root.get("templateName"), templateName));
  }

  static Specification<SmsRecordEntryEntity> equalSenderNumber(final String senderNumber) {
    return ((root, query, cb) -> cb.equal(root.get("senderNumber"), senderNumber));
  }

  static Specification<SmsRecordEntryEntity> equalSendType(final SendType sendType) {
    return ((root, query, cb) -> cb.equal(root.get("sendType"), sendType));
  }

  static Specification<SmsRecordEntryEntity> inSmsTypes(List<SmsType> smsTypes) {
    return ((root, query, cb) ->  {
      In<Object> inBuilder = cb.in(root.get("type"));
      for (SmsType type : smsTypes) {
        inBuilder.value(type.name());
      }

      return inBuilder;
    });
  }

  static Specification<SmsRecordEntryEntity> betweenFromToCreatedAt(ZonedDateTime from, ZonedDateTime to) {
    return ((root, query, cb) -> cb.between(root.get("createdAt"), from, to));
  }

  static Specification<SmsRecordEntryEntity> equalSearchKeywordBySearchField(final String keyword, final String field) {
    var searchTypeField = EnumUtils.getEnumIgnoreCase(SmsRecordEntrySearchType.class, field);
    return switch (searchTypeField) {
      case SmsRecordEntrySearchType.RECORD_ID -> equalRecordId(UUID.fromString(keyword));
      case SmsRecordEntrySearchType.TEMPLATE_NAME -> equalTemplateName(keyword);
      case SmsRecordEntrySearchType.SENDER_NUMBER -> equalSenderNumber(keyword);
      case SmsRecordEntrySearchType.TEMPLATE_ID -> equalTemplateId(UUID.fromString(keyword));
      default -> null;
    };
  }

  static Specification<SmsRecordEntryEntity> equalStatus(final SmsRecordEntryStatusType status) {
    return ((root, query, cb) -> {
      var now = ZonedDateTime.now();
      return switch (status) {
        case SmsRecordEntryStatusType.BULK_SEND_ACCEPTED -> cb.and(
            cb.isNull(root.get("canceledAt")),
            cb.greaterThan(root.get("scheduledAt"), now),
            cb.greaterThan(root.get("submitClosedAt"), now)
        );
        case SmsRecordEntryStatusType.BULK_SEND_SUBMITTING -> cb.or(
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
        case SmsRecordEntryStatusType.BULK_SEND_STOPPED -> cb.or(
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
        case SmsRecordEntryStatusType.BULK_SEND_CANCELED -> cb.or(
            cb.and(
                cb.isNotNull(root.get("canceledAt")),
                cb.lessThan(root.get("canceledAt"), root.get("scheduledAt"))
            )
        );
        case SmsRecordEntryStatusType.BULK_SEND_FINISHED -> cb.and(
            cb.lessThan(root.get("submitClosedAt"), now),
            cb.isNull(root.get("canceledAt"))
        );
        default -> null;
      };
    });
  }
}
