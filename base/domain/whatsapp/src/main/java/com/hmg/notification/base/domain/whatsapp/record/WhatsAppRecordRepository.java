package com.hmg.notification.base.domain.whatsapp.record;

import java.time.ZonedDateTime;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface WhatsAppRecordRepository extends JpaRepository<WhatsAppRecordEntity, Long>, WhatsAppRecordCustomRepository {

  WhatsAppRecordEntity findByIdAndCreatedAtAfter(Long id, ZonedDateTime createdAt);

  WhatsAppRecordEntity findByProductIdAndEntryIdAndGlobalUniqueIdAndCreatedAtBetween(
      UUID productId,
      UUID entryId,
      Long globalUniqueId,
      ZonedDateTime from,
      ZonedDateTime to);

  Long countByProductIdAndTrackingKeyLikeAndCreatedAtBetween(
      UUID productId,
      String trackingKeyLike,
      ZonedDateTime from,
      ZonedDateTime to);

  Long countByProductIdAndCreatedAtBetween(
      UUID productId,
      ZonedDateTime from,
      ZonedDateTime to);

  Optional<WhatsAppRecordEntity> findByVendorMessageIdAndCreatedAtAfter(String vendorMessageId, ZonedDateTime createdAt);
}
