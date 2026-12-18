package com.hmg.notification.base.domain.email.record;

import com.hmg.notification.base.domain.email.record.model.EmailRecordStatsEntity;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface EmailRecordRepository extends JpaRepository<EmailRecordEntity, Integer>, EmailRecordCustomRepository {

  EmailRecordEntity findByIdAndUniqueKey_EntryIdAndApplicationIdAndCreatedAtBetween(Integer id, UUID entryId, UUID applicationId, ZonedDateTime from, ZonedDateTime to);

  EmailRecordEntity findByIdAndUniqueKey_EntryIdAndProductIdAndCreatedAtBetween(Integer id, UUID entryId, UUID productId, ZonedDateTime from, ZonedDateTime to);

  List<EmailRecordEntity> findByUniqueKey_EntryIdAndApplicationIdAndCreatedAtBetween(UUID entryId, UUID applicationId, ZonedDateTime from, ZonedDateTime to);

  Slice<EmailRecordEntity> findByUniqueKey_EntryIdAndApplicationIdAndCreatedAtBetween(UUID entryId, UUID applicationId, ZonedDateTime from, ZonedDateTime to, Pageable pageable);

  @Query("""
        SELECT record 
        FROM EmailRecordEntity record 
        WHERE record.uniqueKey.entryId = :entryId 
          AND record.id > :recordId  
          AND record.status = :status 
          AND record.createdAt BETWEEN :from AND :to
      ORDER BY record.id ASC
      """)
  Slice<EmailRecordEntity> findAllByEntryIdAndStatusZeroOffset(
      @Param("entryId") UUID entryId,
      @Param("recordId") Integer recordId,
      @Param("status") String status,
      @Param("from") ZonedDateTime from,
      @Param("to") ZonedDateTime to,
      Pageable pageable
  );

  @Modifying
  @Query("UPDATE EmailRecordEntity record "
      + " SET record.status = :afterStatus,"
      + "     record.updatedAt = NOW() "
      + " WHERE record.id = :id "
      + " AND record.status = :beforeStatus ")
  int updateStatusByEntryId(
      @Param("id") Integer id,
      @Param("beforeStatus") String beforeStatus,
      @Param("afterStatus") String afterStatus);


  @Query(value = """
        SELECT record.status AS status, COUNT(*) AS count
        FROM email_records record
        WHERE record.entry_id = :entryId 
        AND record.product_id = :productId
          AND record.created_at between :from and :to
        GROUP BY record.status
      """, nativeQuery = true)
  Slice<EmailRecordStatsEntity> findStatusCountByEntryId(
      @Param("productId") UUID productId,
      @Param("entryId") UUID entryId,
      @Param("from") ZonedDateTime from,
      @Param("to") ZonedDateTime to
  );
}
