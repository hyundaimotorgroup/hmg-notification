package com.hmg.notification.base.domain.sms.record;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.common.dto.sms.enumerate.AwsEumSmsMessageStatus;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordStatusType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import com.hmg.notification.base.domain.sms.record.model.dto.CreateSmsRecordDto;
import com.hmg.notification.base.domain.sms.record.model.dto.SafeSearchByRecordDto;
import com.hmg.notification.base.domain.sms.record.model.dto.SafeSearchByRequestDto;
import com.hmg.notification.base.domain.sms.record.model.dto.SafeSearchBySingleRecordEntryDto;
import com.hmg.notification.base.domain.sms.record.model.dto.SmsRecordDetailDto;
import com.hmg.notification.base.domain.sms.record.model.dto.SmsRecordEntryDetailDto;
import com.hmg.notification.base.domain.sms.record.model.dto.UpdateAwsRecordStatusDto;
import com.hmg.notification.infra.datasource.rdbms.privacy.EncryptedColumnConverter;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.SliceImpl;

class SmsRecordServiceTest {

  private final SmsRecordEntryRepository entryRepository;
  private final SmsRecordRepository recordRepository;
  private final SmsRecordPreEncryptedRepository preEncryptedRecordRepository;
  private final EncryptedColumnConverter encryptedColumnConverter;
  private final SmsRecordService smsRecordService;

  public SmsRecordServiceTest() {
    this.entryRepository = mock(SmsRecordEntryRepository.class);
    this.recordRepository = mock(SmsRecordRepository.class);
    this.preEncryptedRecordRepository = mock(SmsRecordPreEncryptedRepository.class);
    this.encryptedColumnConverter = mock(EncryptedColumnConverter.class);

    this.smsRecordService = new SmsRecordService(entryRepository, recordRepository, preEncryptedRecordRepository, encryptedColumnConverter);
  }

  @Test
  void test_updateRecordStatusAsRequestSubmitted() {
    // given
    final var safeSearch = new SafeSearchByRecordDto(1, UUID.randomUUID());
    final var phoneNumberBasedRecordIdentifier = CreateSmsRecordDto.builder()
        .requestId(UUID.randomUUID().toString())
        .recipientSeq(1L)
        .build();
    final var recordUniqueKey = new RecordUniqueKey();
    recordUniqueKey.setEntryId(UUID.randomUUID());

    final SmsRecordEntity smsRecordEntity = SmsRecordEntity.builder()
        .productId(UUID.randomUUID())
        .applicationId(safeSearch.applicationId())
        .uniqueKey(recordUniqueKey)
        .payloadId(1)
        .templateName("templateName")
        .id(1)
        .senderNumber("15771577")
        .recipientNumber("821012341234")
        .type(SmsType.SMS.name())
        .status(SmsRecordStatusType.REQUEST_ACCEPTED.name())
        .body("body")
        .build();

    // when
    when(recordRepository.findByIdAndApplicationIdAndCreatedAtBetween(eq(safeSearch.recordId()), eq(safeSearch.applicationId()), any(), any())).thenReturn(smsRecordEntity);
    when(recordRepository.save(smsRecordEntity)).thenReturn(smsRecordEntity);

    final SmsRecordDetailDto smsRecordDetailDto = smsRecordService.updateRecordStatusAsRequestSubmitted(safeSearch, phoneNumberBasedRecordIdentifier);

    // then
    Assertions.assertThat(smsRecordDetailDto)
        .usingRecursiveComparison()
        .ignoringFields("entryId", "recordId", "attachmentIds", "status", "type", "collectorId", "recordSequence")
        .satisfies(record -> {
          var result = (SmsRecordDetailDto) record;
          Assertions.assertThat(result.entryId()).isEqualTo(recordUniqueKey.getEntryId());
          Assertions.assertThat(result.recordId()).isEqualTo(smsRecordEntity.getId());
          Assertions.assertThat(result.attachmentIds()).isNull(); // Todo: Why empty?
          Assertions.assertThat(result.status().name()).isEqualTo(smsRecordEntity.getStatus());
          Assertions.assertThat(result.type().name()).isEqualTo(smsRecordEntity.getType());
        })
        .isEqualTo(smsRecordEntity);

    var smsRecordEntityCaptor = ArgumentCaptor.forClass(SmsRecordEntity.class);

    verify(recordRepository, times(1)).findByIdAndApplicationIdAndCreatedAtBetween(eq(safeSearch.recordId()), eq(safeSearch.applicationId()), any(), any());
    verify(recordRepository, times(1)).save(smsRecordEntityCaptor.capture());

    Assertions.assertThat(smsRecordEntityCaptor.getValue().getStatus()).isEqualTo(SmsRecordStatusType.REQUEST_SUBMITTED.toString());
    Assertions.assertThat(smsRecordEntityCaptor.getValue().getRequestId()).isEqualTo(phoneNumberBasedRecordIdentifier.requestId());
    Assertions.assertThat(smsRecordEntityCaptor.getValue().getRecipientSeq()).isEqualTo(phoneNumberBasedRecordIdentifier.recipientSeq());
    Assertions.assertThat(smsRecordEntityCaptor.getValue().getCspMessageId()).isEqualTo(phoneNumberBasedRecordIdentifier.requestId());
    Assertions.assertThat(smsRecordEntityCaptor.getValue().getCspRecipientSeq()).isEqualTo(phoneNumberBasedRecordIdentifier.recipientSeq());
    Assertions.assertThat(smsRecordEntityCaptor.getValue().getSubmittedAt()).isNotNull();
  }

  @Test
  void test_updateRecordStatusAsRequestSubmitting() {
    // given
    final var safeSearch = new SafeSearchByRecordDto(1, UUID.randomUUID());
    final var recordUniqueKey = new RecordUniqueKey();
    recordUniqueKey.setEntryId(UUID.randomUUID());

    final SmsRecordEntity smsRecordEntity = SmsRecordEntity.builder()
        .productId(UUID.randomUUID())
        .applicationId(safeSearch.applicationId())
        .uniqueKey(recordUniqueKey)
        .payloadId(1)
        .templateName("templateName")
        .id(1)
        .senderNumber("15771577")
        .recipientNumber("821012341234")
        .type(SmsType.SMS.name())
        .status(SmsRecordStatusType.REQUEST_ACCEPTED.name())
        .body("body")
        .build();

    // when
    when(recordRepository.findByIdAndApplicationIdAndCreatedAtBetween(eq(safeSearch.recordId()), eq(safeSearch.applicationId()), any(), any())).thenReturn(smsRecordEntity);
    when(recordRepository.save(smsRecordEntity)).thenReturn(smsRecordEntity);

    final SmsRecordDetailDto smsRecordDetailDto = smsRecordService.updateRecordStatusAsRequestSubmitting(safeSearch);

    // then
    Assertions.assertThat(smsRecordDetailDto)
        .usingRecursiveComparison()
        .ignoringFields("entryId", "recordId", "attachmentIds", "status", "type", "collectorId", "recordSequence")
        .isEqualTo(smsRecordEntity);

    var smsRecordEntityCaptor = ArgumentCaptor.forClass(SmsRecordEntity.class);

    verify(recordRepository, times(1)).findByIdAndApplicationIdAndCreatedAtBetween(eq(safeSearch.recordId()), eq(safeSearch.applicationId()), any(), any());
    verify(recordRepository, times(1)).save(smsRecordEntityCaptor.capture());

    Assertions.assertThat(smsRecordEntityCaptor.getValue().getStatus()).isEqualTo(SmsRecordStatusType.REQUEST_SUBMITTING.name());
  }

  @Test
  void test_updateRecordStatusAsRequestFailed() {
    // given
    final var safeSearch = new SafeSearchByRecordDto(1, UUID.randomUUID());
    final var reason = "some failure reason";
    final var recordUniqueKey = new RecordUniqueKey();
    recordUniqueKey.setEntryId(UUID.randomUUID());

    final SmsRecordEntity smsRecordEntity = SmsRecordEntity.builder()
        .productId(UUID.randomUUID())
        .applicationId(safeSearch.applicationId())
        .uniqueKey(recordUniqueKey)
        .payloadId(1)
        .templateName("templateName")
        .id(1)
        .senderNumber("15771577")
        .recipientNumber("821012341234")
        .type(SmsType.SMS.name())
        .status(SmsRecordStatusType.REQUEST_ACCEPTED.name())
        .body("body")
        .build();

    // when
    when(recordRepository.findByIdAndApplicationIdAndCreatedAtBetween(eq(safeSearch.recordId()), eq(safeSearch.applicationId()), any(), any())).thenReturn(smsRecordEntity);
    when(recordRepository.save(smsRecordEntity)).thenReturn(smsRecordEntity);

    final SmsRecordDetailDto smsRecordDetailDto = smsRecordService.updateRecordStatusAsRequestFailed(safeSearch, reason);

    // then
    Assertions.assertThat(smsRecordDetailDto)
        .usingRecursiveComparison()
        .ignoringFields("entryId", "recordId", "attachmentIds", "status", "type", "collectorId", "recordSequence", "failedReason", "failedAt")
        .isEqualTo(smsRecordEntity);

    var smsRecordEntityCaptor = ArgumentCaptor.forClass(SmsRecordEntity.class);

    verify(recordRepository, times(1)).findByIdAndApplicationIdAndCreatedAtBetween(eq(safeSearch.recordId()), eq(safeSearch.applicationId()), any(), any());
    verify(recordRepository, times(1)).save(smsRecordEntityCaptor.capture());

    Assertions.assertThat(smsRecordEntityCaptor.getValue().getStatus()).isEqualTo(SmsRecordStatusType.REQUEST_FAILED.name());
    Assertions.assertThat(smsRecordEntityCaptor.getValue().getFailedReason()).isEqualTo(reason);
    Assertions.assertThat(smsRecordEntityCaptor.getValue().getFailedAt()).isNotNull();
  }

  @Test
  void test_updateRecordStatusAsDelivered() {
    // given
    final var safeSearch = new SafeSearchByRequestDto(UUID.randomUUID().toString(), 1L);
    final var deliveredAt = ZonedDateTime.now();
    final var recordUniqueKey = new RecordUniqueKey();
    recordUniqueKey.setEntryId(UUID.randomUUID());

    final SmsRecordEntity smsRecordEntity = SmsRecordEntity.builder()
        .productId(UUID.randomUUID())
        .applicationId(UUID.randomUUID())
        .uniqueKey(recordUniqueKey)
        .payloadId(1)
        .templateName("templateName")
        .id(1)
        .senderNumber("15771577")
        .recipientNumber("821012341234")
        .type(SmsType.SMS.name())
        .status(SmsRecordStatusType.REQUEST_SUBMITTED.name())
        .body("body")
        .build();

    // when
    when(recordRepository.findByCspMessageIdAndCspRecipientSeqAndCreatedAtBetween(eq(safeSearch.requestId()), eq(safeSearch.recipientSeq()), any(), any())).thenReturn(smsRecordEntity);
    when(recordRepository.save(smsRecordEntity)).thenReturn(smsRecordEntity);

    final SmsRecordDetailDto smsRecordDetailDto = smsRecordService.updateRecordStatusAsDelivered(safeSearch, deliveredAt);

    // then
    Assertions.assertThat(smsRecordDetailDto)
        .usingRecursiveComparison()
        .ignoringFields("entryId", "recordId", "attachmentIds", "status", "type", "collectorId", "recordSequence", "deliveredAt")
        .isEqualTo(smsRecordEntity);

    var smsRecordEntityCaptor = ArgumentCaptor.forClass(SmsRecordEntity.class);

    verify(recordRepository, times(1)).findByCspMessageIdAndCspRecipientSeqAndCreatedAtBetween(eq(safeSearch.requestId()), eq(safeSearch.recipientSeq()), any(), any());
    verify(recordRepository, times(1)).save(smsRecordEntityCaptor.capture());

    Assertions.assertThat(smsRecordEntityCaptor.getValue().getStatus()).isEqualTo(SmsRecordStatusType.DELIVERED.name());
    Assertions.assertThat(smsRecordEntityCaptor.getValue().getDeliveredAt()).isEqualTo(deliveredAt);
  }

  @Test
  void test_updateRecordStatusAsDeliveryFailed() {
    // given
    final var safeSearch = new SafeSearchByRequestDto(UUID.randomUUID().toString(), 1L);
    final var failedAt = ZonedDateTime.now();
    final var resultCode = "500";
    final var resultStatus = "FAILED";
    final var failedReason = "FAILED";
    final var recordUniqueKey = new RecordUniqueKey();
    recordUniqueKey.setEntryId(UUID.randomUUID());

    final SmsRecordEntity smsRecordEntity = SmsRecordEntity.builder()
        .productId(UUID.randomUUID())
        .applicationId(UUID.randomUUID())
        .uniqueKey(recordUniqueKey)
        .payloadId(1)
        .templateName("templateName")
        .id(1)
        .senderNumber("15771577")
        .recipientNumber("821012341234")
        .type(SmsType.SMS.name())
        .status(SmsRecordStatusType.REQUEST_SUBMITTED.name())
        .body("body")
        .build();

    // when
    when(recordRepository.findByRequestIdAndRecipientSeqAndCreatedAtBetween(eq(safeSearch.requestId()), eq(safeSearch.recipientSeq()), any(), any())).thenReturn(smsRecordEntity);
    when(recordRepository.save(smsRecordEntity)).thenReturn(smsRecordEntity);

    final SmsRecordDetailDto smsRecordDetailDto = smsRecordService.updateRecordStatusAsDeliveryFailed(safeSearch, resultCode, resultStatus, failedReason, failedAt);

    // then
    Assertions.assertThat(smsRecordDetailDto)
        .usingRecursiveComparison()
        .ignoringFields("entryId", "recordId", "attachmentIds", "status", "type", "collectorId", "recordSequence", "failedAt", "resultCode", "resultStatus")
        .isEqualTo(smsRecordEntity);

    var smsRecordEntityCaptor = ArgumentCaptor.forClass(SmsRecordEntity.class);

    verify(recordRepository, times(1)).findByRequestIdAndRecipientSeqAndCreatedAtBetween(eq(safeSearch.requestId()), eq(safeSearch.recipientSeq()), any(), any());
    verify(recordRepository, times(1)).save(smsRecordEntityCaptor.capture());

    Assertions.assertThat(smsRecordEntityCaptor.getValue().getStatus()).isEqualTo(SmsRecordStatusType.DELIVERY_FAILED.name());
    Assertions.assertThat(smsRecordEntityCaptor.getValue().getFailedAt()).isEqualTo(failedAt);
    Assertions.assertThat(smsRecordEntityCaptor.getValue().getResultCode()).isEqualTo(resultCode);
    Assertions.assertThat(smsRecordEntityCaptor.getValue().getResultStatus()).isEqualTo(resultStatus);
  }

  @Test
  void test_updateRecordSendResult() {
    // given
    final var cspMessageId = UUID.randomUUID().toString();
    final var recordUniqueKey = new RecordUniqueKey();
    recordUniqueKey.setEntryId(UUID.randomUUID());

    final var updateRecordStatusDto = UpdateAwsRecordStatusDto.builder()
        .cspMessageId(cspMessageId)
        .recipientSeq(1L)
        .cspMessageStatus(AwsEumSmsMessageStatus.SUCCESSFUL.name())
        .cspResultCode("TEXT_SUCCESSFUL")
        .receiveDate(ZonedDateTime.now())
        .smsTargetType(SmsTargetType.AWS)
        .totalMessageParts(1)
        .totalMessagePrice(0.09582)
        .totalCarrierFee(0.5)
        .build();

    final SmsRecordEntity smsRecordEntity = SmsRecordEntity.builder()
        .productId(UUID.randomUUID())
        .applicationId(UUID.randomUUID())
        .uniqueKey(recordUniqueKey)
        .payloadId(1)
        .templateName("templateName")
        .id(1)
        .senderNumber("15771577")
        .recipientNumber("821012341234")
        .type(SmsType.SMS.name())
        .status(SmsRecordStatusType.REQUEST_SUBMITTED.name())
        .body("body")
        .build();

    // when
    when(recordRepository.findByCspMessageIdAndCspRecipientSeqAndCreatedAtBetween(eq(updateRecordStatusDto.cspMessageId()), eq(updateRecordStatusDto.recipientSeq()), any(), any())).thenReturn(
        smsRecordEntity);
    when(recordRepository.save(smsRecordEntity)).thenReturn(smsRecordEntity);

    final SmsRecordDetailDto smsRecordDetailDto = smsRecordService.updateRecordSendResult(updateRecordStatusDto);

    // then
    Assertions.assertThat(smsRecordDetailDto)
        .usingRecursiveComparison()
        .ignoringFields("entryId", "recordId", "attachmentIds", "status", "type", "collectorId", "recordSequence", "resultCode")
        .satisfies(record -> {
          var result = (SmsRecordDetailDto) record;
          Assertions.assertThat(result.recordId()).isEqualTo(smsRecordEntity.getId());
          Assertions.assertThat(result.status().name()).isEqualTo(smsRecordEntity.getStatus());
          Assertions.assertThat(result.type().name()).isEqualTo(smsRecordEntity.getType());
          Assertions.assertThat(result.resultCode()).isEqualTo(smsRecordEntity.getCspResultCode());
        })
        .isEqualTo(smsRecordEntity);

    var smsRecordEntityCaptor = ArgumentCaptor.forClass(SmsRecordEntity.class);

    verify(recordRepository, times(1)).findByCspMessageIdAndCspRecipientSeqAndCreatedAtBetween(eq(updateRecordStatusDto.cspMessageId()), eq(updateRecordStatusDto.recipientSeq()), any(), any());
    verify(recordRepository, times(1)).save(smsRecordEntityCaptor.capture());

    Assertions.assertThat(smsRecordEntityCaptor.getValue().getStatus()).isEqualTo(SmsRecordStatusType.DELIVERED.toString());
    Assertions.assertThat(smsRecordEntityCaptor.getValue().getCspMessageStatus()).isEqualTo(updateRecordStatusDto.cspMessageStatus());
    Assertions.assertThat(smsRecordEntityCaptor.getValue().getCspResultCode()).isEqualTo(updateRecordStatusDto.cspResultCode());
    Assertions.assertThat(smsRecordEntityCaptor.getValue().getTotalMessageParts()).isEqualTo(updateRecordStatusDto.totalMessageParts());
    Assertions.assertThat(smsRecordEntityCaptor.getValue().getTotalMessagePrice()).isEqualTo(updateRecordStatusDto.totalMessagePrice());
    Assertions.assertThat(smsRecordEntityCaptor.getValue().getTotalCarrierFee()).isEqualTo(updateRecordStatusDto.totalCarrierFee());
    Assertions.assertThat(smsRecordEntityCaptor.getValue().getDeliveredAt()).isNotNull();
  }

  @Test
  void getRecordStats() {
    var productId = UUID.randomUUID();
    var recordEntryId = UUID.randomUUID();

    var stats1 = new SmsRecordStatsEntity(SmsRecordStatusType.REQUEST_SUBMITTING.name(), 10L);
    var stats2 = new SmsRecordStatsEntity(SmsRecordStatusType.REQUEST_SUBMITTED.name(), 15L);
    var stats3 = new SmsRecordStatsEntity(SmsRecordStatusType.DELIVERED.name(), 20L);
    var stats4 = new SmsRecordStatsEntity(SmsRecordStatusType.DELIVERY_FAILED.name(), 5L);
    var entities = List.of(stats1, stats2, stats3, stats4);

    when(recordRepository.findStatusCountByEntryId(eq(productId), eq(recordEntryId), any(), any())).thenReturn(new SliceImpl<>(entities));

    var results = smsRecordService.getRecordStats(productId, recordEntryId);

    verify(recordRepository, times(1)).findStatusCountByEntryId(eq(productId), eq(recordEntryId), any(), any());
    Assertions.assertThat(results.get(0).status()).isEqualTo(SmsRecordStatusType.valueOf(stats1.getStatus()));
    Assertions.assertThat(results.get(0).count()).isEqualTo(stats1.getCount());

    Assertions.assertThat(results.get(1).status()).isEqualTo(SmsRecordStatusType.valueOf(stats2.getStatus()));
    Assertions.assertThat(results.get(1).count()).isEqualTo(stats2.getCount());

    Assertions.assertThat(results.get(2).status()).isEqualTo(SmsRecordStatusType.valueOf(stats3.getStatus()));
    Assertions.assertThat(results.get(2).count()).isEqualTo(stats3.getCount());

    Assertions.assertThat(results.get(3).status()).isEqualTo(SmsRecordStatusType.valueOf(stats4.getStatus()));
    Assertions.assertThat(results.get(3).count()).isEqualTo(stats4.getCount());
  }

  @Test
  void test_getEntry_canceledAt() {
    // given
    final var productId = UUID.randomUUID();
    final var recordEntryId = UUID.randomUUID();
    final var safeSearch = SafeSearchBySingleRecordEntryDto.builder()
        .productId(productId)
        .recordEntryId(recordEntryId)
        .build();

    final var canceledAt = ZonedDateTime.now();
    final SmsRecordEntryEntity entity = SmsRecordEntryEntity.builder()
        .id(recordEntryId)
        .canceledAt(canceledAt)
        .build();

    // when
    when(entryRepository.findByIdAndProductId(recordEntryId, productId)).thenReturn(entity);

    final SmsRecordEntryDetailDto result = smsRecordService.getEntry(safeSearch);

    // then
    Assertions.assertThat(result.canceledAt()).isEqualTo(entity.getCanceledAt());
  }
}