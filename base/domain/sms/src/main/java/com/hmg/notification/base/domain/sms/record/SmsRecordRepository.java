package com.hmg.notification.base.domain.sms.record;

import com.hmg.notification.base.common.dto.admin.model.billing.BillingKeySmsRecordProjection;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordStatusType;
import java.time.ZonedDateTime;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SmsRecordRepository extends JpaRepository<SmsRecordEntity, Integer>,
    SmsRecordCustomRepository {

  SmsRecordEntity findByIdAndApplicationIdAndCreatedAtBetween(Integer id, UUID applicationId,
      ZonedDateTime from, ZonedDateTime to);

  SmsRecordEntity findByRequestIdAndRecipientSeqAndCreatedAtBetween(String requestId,
      Long recipientSeq,
      ZonedDateTime from, ZonedDateTime to);

  SmsRecordEntity findByCspMessageIdAndCspRecipientSeqAndCreatedAtBetween(String cspMessageId,
      Long cspRecipientSeq,
      ZonedDateTime from, ZonedDateTime to);

  Slice<SmsRecordEntity> findByUniqueKey_EntryIdAndApplicationIdAndCreatedAtBetween(UUID entryId,
      UUID applicationId, ZonedDateTime from, ZonedDateTime to, Pageable pageable);

  Slice<SmsRecordEntity> findByUniqueKey_EntryIdAndApplicationIdAndStatusAndCreatedAtBetween(UUID entryId,
      UUID applicationId, SmsRecordStatusType status, ZonedDateTime from, ZonedDateTime to, Pageable pageable);

  SmsRecordEntity findByIdAndProductIdAndUniqueKey_EntryIdAndCreatedAtBetween(Integer recordId,
      UUID productId, UUID entryId, ZonedDateTime from, ZonedDateTime to);

  SmsRecordEntity findByIdAndUniqueKey_EntryIdAndCreatedAtBetween(Integer recordId, UUID entryId, ZonedDateTime from, ZonedDateTime to);

  SmsRecordEntity findByCspMessageIdAndTypeAndCspRecipientSeqAndCreatedAtBetween(
      String cspMessageId, String type, Long cspRecipientSeq, ZonedDateTime from, ZonedDateTime to);

  @Query(value = """
        SELECT DISTINCT s.product_id as productId, s.billing_key as billingKey, s.type as sendType
        FROM sms_records s
        WHERE s.created_at BETWEEN :from AND :to and s.billing_key is not null
      """, nativeQuery = true)
  Slice<BillingKeySmsRecordProjection> findAllBillingKeyOnSms(
      @Param("from") ZonedDateTime from,
      @Param("to") ZonedDateTime to, Pageable pageable);


  @Query(value = """
        SELECT DISTINCT s.product_id as productId, s.billing_key as billingKey, s.type as sendType
        FROM sms_records s
        WHERE s.created_at BETWEEN :from AND :to and s.product_id = :productId and s.billing_key is not null
      """, nativeQuery = true)
  Slice<BillingKeySmsRecordProjection> findAllBillingKeyOnSmsWithProductId(@Param("productId") UUID productId,
      @Param("from") ZonedDateTime from, @Param("to") ZonedDateTime zonedDateTime, Pageable pageable);

  @Query("""
        SELECT record 
        FROM SmsRecordEntity record 
        WHERE record.uniqueKey.entryId = :entryId 
          AND record.id > :recordId  
          AND record.status = :status 
          AND record.createdAt BETWEEN :from AND :to  
      ORDER BY record.id ASC
      """)
  Slice<SmsRecordEntity> findAllByEntryIdAndStatusZeroOffset(
      @Param("entryId") UUID entryId,
      @Param("recordId") Integer recordId,
      @Param("status") String status,
      @Param("from") ZonedDateTime from,
      @Param("to") ZonedDateTime to,
      Pageable pageable
  );

  @Modifying
  @Query("UPDATE SmsRecordEntity record "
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
        FROM sms_records record 
        WHERE record.entry_id= :entryId
          AND record.product_id = :productId
              AND record.created_at between :from and :to
        GROUP BY record.status 
      """, nativeQuery = true)
  Slice<SmsRecordStatsEntity> findStatusCountByEntryId(
      @Param("productId") UUID productId,
      @Param("entryId") UUID entryId,
      @Param("from") ZonedDateTime from,
      @Param("to") ZonedDateTime to
  );


  /*
explain
select sre1_0.id,
       sre1_0.able_to_resend,
       sre1_0.application_id,
       sre1_0.billing_key,
       sre1_0.body,
       sre1_0.country_code,
       sre1_0.created_at,
       sre1_0.created_by,
       sre1_0.csp_message_id,
       sre1_0.csp_message_status,
       sre1_0.csp_recipient_seq,
       sre1_0.csp_result_code,
       sre1_0.delivered_at,
       sre1_0.delivery_type,
       sre1_0.failed_at,
       sre1_0.failed_reason,
       sre1_0.opt_out_number,
       sre1_0.payload_id,
       sre1_0.product_id,
       sre1_0.recipient_number,
       sre1_0.nhn_recipient_seq,
       sre1_0.nhn_request_id,
       sre1_0.request_target,
       sre1_0.requested_at,
       sre1_0.nhn_result_code,
       sre1_0.nhn_message_status,
       sre1_0.sender_number,
       sre1_0.status,
       sre1_0.submitted_at,
       sre1_0.template_id,
       sre1_0.template_name,
       sre1_0.title,
       sre1_0.total_carrier_fee,
       sre1_0.total_message_parts,
       sre1_0.total_message_price,
       sre1_0.type,
       sre1_0.collector_id,
       sre1_0.entry_id,
       sre1_0.record_sequence,
       sre1_0.updated_at,
       sre1_0.updated_by
from sms_records sre1_0
where
  # 필수 조건
    sre1_0.product_id = uuid_to_bin('cb1fd185-5e57-41aa-ada9-8c5bd066a336')
  and sre1_0.created_at between '2025-09-01 00:00:00' and '2025-10-25 00:00:00'
# 선택 조건 1 - SMS, LMS, MMS 중 선택적으로 포함
#   and sre1_0.type in ('SMS', 'LMS', 'MMS')
# 선택 조건 2 - 아래 컬럼 중 하나만 포함
#   and entry_id = uuid_to_bin('347a22b0-79c3-4797-ba29-ad0137831996')
#   and recipient_number = 0x1A1A1AC15D6980AB1894DB451E5CC51901D12F0F7A10C131914DD6A7F1BD77D571C6F8
#   and opt_out_number = '08011112222'
#   and template_name = 'SMS 템플릿 예제2'
#   and sender_number = '01033017847'
#   and billing_key = 'dev-test'
order by sre1_0.created_at desc
limit 10 offset 0;
*/
}
