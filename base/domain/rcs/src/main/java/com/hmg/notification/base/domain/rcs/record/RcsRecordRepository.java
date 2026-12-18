package com.hmg.notification.base.domain.rcs.record;

import com.hmg.notification.base.domain.rcs.record.model.entity.RcsRecordEntity;
import java.time.ZonedDateTime;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
interface RcsRecordRepository extends JpaRepository<RcsRecordEntity, Long>, RcsRecordCustomRepository{

  RcsRecordEntity findByIdAndCreatedAtAfter(Long id, ZonedDateTime createdAt);
  RcsRecordEntity findByVendorMessageIdAndCreatedAtAfter(String vendorMessageId, ZonedDateTime createdAt);

  Long countByProductIdAndTrackingKeyLikeAndCreatedAtBetween(
      UUID productId,
      String trackingKeyLike,
      ZonedDateTime from,
      ZonedDateTime to
  );

  Long countByProductIdAndCreatedAtBetween(
      UUID productId,
      ZonedDateTime from,
      ZonedDateTime to
  );

  RcsRecordEntity findByProductIdAndEntryIdAndGlobalUniqueIdAndCreatedAtBetween(
      UUID productId,
      UUID entryId,
      Long globalUniqueId,
      ZonedDateTime from,
      ZonedDateTime to
  );

}
