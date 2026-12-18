package com.hmg.notification.base.domain.kakaotalk.record;

import com.hmg.notification.base.domain.kakaotalk.record.model.entity.KakaotalkRecordEntity;
import java.time.ZonedDateTime;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public class KakaotalkRecordSpecs {

  static Specification<KakaotalkRecordEntity> equalProductId(UUID productId) {
    return (((root, query, cb) -> cb.equal(root.get("productId"), productId)));
  }

  static Specification<KakaotalkRecordEntity> equalEntryId(UUID recordEntryId) {
    return (((root, query, cb) -> cb.equal(root.get("uniqueKey").get("entryId"), recordEntryId)));
  }

  static Specification<KakaotalkRecordEntity> equalId(Integer recordId) {
    return (((root, query, cb) -> cb.equal(root.get("id"), recordId)));
  }

  static Specification<KakaotalkRecordEntity> betweenFromToCreatedAt(ZonedDateTime from, ZonedDateTime to) {
    return (((root, query, cb) -> cb.between(root.get("createdAt"), from, to)));
  }
}
