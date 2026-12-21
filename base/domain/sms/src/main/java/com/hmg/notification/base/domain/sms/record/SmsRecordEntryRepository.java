package com.hmg.notification.base.domain.sms.record;

import java.time.ZonedDateTime;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SmsRecordEntryRepository extends JpaRepository<SmsRecordEntryEntity, UUID>, SmsRecordEntryCustomRepository {

  Slice<SmsRecordEntryEntity> findByProductIdAndCreatedAtBetween(UUID productId, ZonedDateTime from, ZonedDateTime to, Pageable pageable);

  Slice<SmsRecordEntryEntity> findByApplicationIdAndCreatedAtBetween(UUID applicationId, ZonedDateTime from, ZonedDateTime to, Pageable pageable);

  SmsRecordEntryEntity findByIdAndProductId(UUID id, UUID productId);

  SmsRecordEntryEntity findByIdAndCreatedAtBetween(UUID id, ZonedDateTime from, ZonedDateTime to);
}
