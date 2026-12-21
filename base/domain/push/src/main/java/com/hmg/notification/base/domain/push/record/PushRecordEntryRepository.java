package com.hmg.notification.base.domain.push.record;

import java.time.ZonedDateTime;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

interface PushRecordEntryRepository extends JpaRepository<PushRecordEntryEntity, UUID>, PushCustomRecordEntryRepository {

  Slice<PushRecordEntryEntity> findByApplicationIdAndCreatedAtBetween(UUID applicationId,
      ZonedDateTime from, ZonedDateTime to, Pageable pageable);

  PushRecordEntryEntity findByIdAndApplicationIdAndCreatedAtBetween(
      UUID recordEntryId,
      UUID applicationId,
      ZonedDateTime from,
      ZonedDateTime to
  );
}
