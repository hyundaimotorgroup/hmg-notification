package com.hmg.notification.base.domain.email.record;

import java.time.ZonedDateTime;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

interface EmailRecordEntryRepository extends JpaRepository<EmailRecordEntryEntity, UUID>, EmailRecordEntryCustomRepository {

  Slice<EmailRecordEntryEntity> findByApplicationIdAndCreatedAtBetween(UUID applicationId,
      ZonedDateTime from, ZonedDateTime to, Pageable pageable);

  EmailRecordEntryEntity findByIdAndApplicationIdAndCreatedAtBetween(UUID id, UUID applicationId, ZonedDateTime from, ZonedDateTime to);

  EmailRecordEntryEntity findByIdAndProductIdAndCreatedAtBetween(UUID id, UUID productId, ZonedDateTime from, ZonedDateTime to);

  Slice<EmailRecordEntryEntity> findByProductIdAndCreatedAtBetween(UUID productId,
      ZonedDateTime from, ZonedDateTime to, Pageable pageable);
}
