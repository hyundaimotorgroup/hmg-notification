package com.hmg.notification.base.domain.push.record;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface PushRecordRepository extends JpaRepository<PushRecordEntity, Integer>, PushCustomRecordRepository {

  PushRecordEntity findByUniqueKey_EntryIdAndDeviceIdAndApplicationId(
      UUID entryId, UUID deviceId, UUID applicationId);

  PushRecordEntity findByIdAndApplicationIdAndCreatedAtBetween(Integer id, UUID applicationId, ZonedDateTime from, ZonedDateTime to);

  List<PushRecordEntity> findByDeviceIdAndUniqueKey_EntryIdInAndApplicationId(UUID deviceId, List<UUID> entryId, UUID applicationId);

  @Query(value = """
      SELECT COUNT(result.id) FROM 
      (SELECT id  FROM push_records WHERE application_id = :applicationId AND device_id = :deviceId AND status = :status AND created_at BETWEEN :from AND :to LIMIT 1000) AS result
      """,
      nativeQuery = true)
  Long countByApplicationIdAndDeviceIdAndCreatedAtBetweenAndStatus(
      UUID applicationId, UUID deviceId, ZonedDateTime from, ZonedDateTime to, String status);

  Slice<PushRecordEntity> findByUniqueKey_EntryIdAndApplicationIdAndCreatedAtBetween(
      UUID entryId, UUID applicationId, ZonedDateTime from, ZonedDateTime to, Pageable pageable);

  Slice<PushRecordEntity> findByUniqueKey_EntryIdAndApplicationIdAndCreatedAtBetweenAndUniqueKey_CollectorIdAndUniqueKey_RecordSequence(
      UUID entryId, UUID applicationId, ZonedDateTime from, ZonedDateTime to, Long collectorId, Long recordSequence, Pageable pageable);

  @Query("SELECT r "
      + "FROM PushRecordEntity r "
      + "WHERE r.applicationId = :applicationId AND r.deviceId = :deviceId AND r.submittedAt IS NOT NULL")
  Slice<PushRecordEntity> findByDeviceIdAndApplicationId(
      UUID deviceId,
      UUID applicationId,
      Pageable pageable);

  @Query("""
        SELECT record
        FROM PushRecordEntity record
        WHERE record.uniqueKey.entryId = :entryId
        AND record.id > :recordId
        AND record.status = :status
        AND record.createdAt BETWEEN :from AND :to
      ORDER BY record.id ASC
      """)
  Slice<PushRecordEntity> findAllByEntryIdAndStatusZeroOffset(
      @Param("entryId") UUID entryId,
      @Param("recordId") Integer recordId,
      @Param("status") String status,
      @Param("from") ZonedDateTime from,
      @Param("to") ZonedDateTime to,
      Pageable pageRequest);

  @Query("""
        SELECT record
        FROM PushRecordEntity record left join fetch record.tags
        WHERE record.uniqueKey.entryId = :entryId
        AND record.applicationId = :applicationId
        AND record.id > :recordId
        AND record.createdAt BETWEEN :from AND :to
      """)
  Slice<PushRecordEntity> findAllByEntryIdAndApplicationIdZeroOffset(
      @Param("entryId") UUID entryId,
      @Param("applicationId") UUID applicationId,
      @Param("recordId") Integer recordId,
      @Param("from") ZonedDateTime from,
      @Param("to") ZonedDateTime to,
      Pageable pageRequest);

  @Modifying
  @Query("""
        UPDATE PushRecordEntity record
        SET record.status = :afterStatus, record.updatedAt = NOW()
        WHERE record.id = :recordId
        AND record.status = :beforeStatus
      """)
  int updateStatusByEntryId(
      @Param("recordId") Integer recordId,
      @Param("beforeStatus") String beforeStatus,
      @Param("afterStatus") String afterStatus);

  PushRecordEntity findByIdAndUniqueKey_EntryIdAndCreatedAtBetween(
      Integer id,
      UUID entryId,
      ZonedDateTime from,
      ZonedDateTime to
  );

  @Query(value = """
      SELECT record.status AS status, COUNT(*) AS count
      FROM push_records record
      WHERE record.entry_id = :entryId
          AND record.application_id = :applicationId
          AND record.created_at between :from and :to
      GROUP BY record.status
      """
      , nativeQuery = true)
  Slice<PushRecordStatsEntity> findStatusCountByEntryId(
      @Param("applicationId") UUID applicationId,
      @Param("entryId") UUID recordEntryId,
      @Param("from") ZonedDateTime from,
      @Param("to") ZonedDateTime to);
}
