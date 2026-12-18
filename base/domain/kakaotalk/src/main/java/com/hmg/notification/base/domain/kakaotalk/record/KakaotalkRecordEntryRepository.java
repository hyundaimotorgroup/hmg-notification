package com.hmg.notification.base.domain.kakaotalk.record;

import com.hmg.notification.base.domain.kakaotalk.record.model.entity.KakaotalkRecordEntryEntity;
import java.time.ZonedDateTime;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KakaotalkRecordEntryRepository extends
    JpaRepository<KakaotalkRecordEntryEntity, UUID> {

  Slice<KakaotalkRecordEntryEntity> findByApplicationIdAndCreatedAtBetween(UUID applicationId, ZonedDateTime from, ZonedDateTime to, Pageable pageable);

  KakaotalkRecordEntryEntity findByIdAndApplicationId(UUID id, UUID applicationId);
}
