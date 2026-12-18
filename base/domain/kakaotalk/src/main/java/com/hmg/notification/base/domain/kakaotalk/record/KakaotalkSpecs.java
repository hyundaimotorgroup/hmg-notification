package com.hmg.notification.base.domain.kakaotalk.record;

import com.hmg.notification.base.domain.kakaotalk.record.model.entity.KakaotalkRecordEntitySimpleImpl;
import java.time.ZonedDateTime;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public class KakaotalkSpecs {

  static Specification<KakaotalkRecordEntitySimpleImpl> equalRecipientNumber(String recipientNumber) {
    return (((root, query, cb) -> cb.equal(root.get("receiverNumber"), recipientNumber)));
  }

  static Specification<KakaotalkRecordEntitySimpleImpl> equalChannelId(String channelId) {
    return (((root, query, cb) -> cb.equal(root.get("channelId"), channelId)));
  }

  static Specification<KakaotalkRecordEntitySimpleImpl> equalEntryId(UUID recordEntryId) {
    return (((root, query, cb) -> cb.equal(root.get("entryId"), recordEntryId)));
  }

  static Specification<KakaotalkRecordEntitySimpleImpl> equalProductId(UUID productId) {
    return (((root, query, cb) -> cb.equal(root.get("productId"), productId)));
  }

  static Specification<KakaotalkRecordEntitySimpleImpl> equalTemplateId(UUID templateId) {
    return (((root, query, cb) -> cb.equal(root.get("templateId"), templateId)));
  }

  static Specification<KakaotalkRecordEntitySimpleImpl> equalTemplateName(String templateName) {
    return (((root, query, cb) -> cb.equal(root.get("templateName"), templateName)));
  }

  static Specification<KakaotalkRecordEntitySimpleImpl> betweenFromToCreatedAt(ZonedDateTime from, ZonedDateTime to) {
    return (((root, query, cb) -> cb.between(root.get("createdAt"), from, to)));
  }

  public static Specification<KakaotalkRecordEntitySimpleImpl> equalStatus(String status) {
    return (((root, query, cb) -> cb.equal(root.get("status"), status)));
  }
}
