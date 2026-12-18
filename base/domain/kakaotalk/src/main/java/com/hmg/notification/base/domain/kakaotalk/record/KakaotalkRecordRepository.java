package com.hmg.notification.base.domain.kakaotalk.record;

import com.hmg.notification.base.domain.kakaotalk.record.model.entity.KakaotalkRecordEntity;
import java.time.ZonedDateTime;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KakaotalkRecordRepository extends
    JpaRepository<KakaotalkRecordEntity, Integer>, KakaotalkRecordCustomRepository {

  KakaotalkRecordEntity findByIdAndApplicationIdAndUniqueKey_EntryIdAndCreatedAtBetween(
      Integer id,
      UUID applicationId,
      UUID entryId,
      ZonedDateTime from, ZonedDateTime to);

  KakaotalkRecordEntity findByIdAndProductIdAndUniqueKey_EntryIdAndCreatedAtBetween(
      Integer id,
      UUID productId,
      UUID entryId,
      ZonedDateTime from, ZonedDateTime to);

  KakaotalkRecordEntity findByRequestIdAndRecipientSeqAndCreatedAtBetween(String requestId,
      Long recipientSeq,
      ZonedDateTime from, ZonedDateTime to);

  Slice<KakaotalkRecordEntity> findAllByApplicationIdAndUniqueKey_EntryIdAndCreatedAtBetween(
      UUID applicationId,
      UUID entryId,
      ZonedDateTime from,
      ZonedDateTime to,
      Pageable pageRequest);
}
