package com.hmg.notification.base.domain.kakaotalk.record;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.common.dto.kakaotalk.enumerate.EmphasizeType;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkRecordStatusType;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.MessageType;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.KakaotalkException;
import com.hmg.notification.base.common.record.PhoneNumberBasedRecordIdentifier;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.KakaotalkRecordExtra;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.SafeSearchRecordDto;
import com.hmg.notification.base.domain.kakaotalk.record.model.entity.KakaotalkRecordEntity;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

@Slf4j
class KakaotalkRecordServiceTest {

  private final KakaotalkRecordEntryRepository entryRepository;
  private final KakaotalkRecordRepository recordRepository;
  private final KakaotalkRecordButtonRepository buttonRepository;
  private final KakaotalkRecordRepresentLinkRepository representLinkRepository;
  private final KakaotalkRecordPreEncryptedEntityRepository preEncryptedEntityRepository;
  private final KakaotalkRecordService kakaotalkRecordService;

  KakaotalkRecordServiceTest() {
    this.entryRepository = mock(KakaotalkRecordEntryRepository.class);
    this.recordRepository = mock(KakaotalkRecordRepository.class);
    this.buttonRepository = mock(KakaotalkRecordButtonRepository.class);
    this.representLinkRepository = mock(KakaotalkRecordRepresentLinkRepository.class);
    this.preEncryptedEntityRepository = mock(KakaotalkRecordPreEncryptedEntityRepository.class);
    this.kakaotalkRecordService =
        new KakaotalkRecordService(
            entryRepository,
            recordRepository,
            buttonRepository,
            representLinkRepository,
            preEncryptedEntityRepository);
  }

  private static final UUID APPLICATION_ID = UUID.randomUUID();
  private static final UUID RECORD_ENTRY_ID = UUID.randomUUID();
  private static final UUID TEMPLATE_ID = UUID.randomUUID();
  private static final UUID PRODUCT_ID = UUID.randomUUID();

  private KakaotalkRecordEntity generateRecordEntity() {
    return KakaotalkRecordEntity.initialState(
        APPLICATION_ID,
        PRODUCT_ID,
        RECORD_ENTRY_ID,
        TEMPLATE_ID,
        "test-template-name",
        "test-sender-key",
        "01012345678",
        "test-billing-key",
        "test-template-code",
        "test-channel-id",
        "test-content",
        null,
        MessageType.BA.name(),
        EmphasizeType.NONE.name(),
        false,
        "001001"
    );
  }

  @Test
  @DisplayName(value = "Kakaotalk record state transition test. REQUEST_ACCEPTED -> REQUEST_SUBMITTED")
  public void state_transition_test_REQUEST_ACCEPTED_to_REQUEST_SUBMITTED() {
    // given
    var safeSearch = SafeSearchRecordDto.of(APPLICATION_ID, RECORD_ENTRY_ID, 1);
    var initialEntity = generateRecordEntity();
    initialEntity.setStatus(KakaotalkRecordStatusType.REQUEST_ACCEPTED);

    var nhnRequestId = "test-nhn-request-id";
    var extra = KakaotalkRecordExtra.of(new PhoneNumberBasedRecordIdentifier() {
      @Override
      public String requestId() {
        return nhnRequestId;
      }

      @Override
      public Long recipientSeq() {
        return 0L;
      }
    }, null);
    when(recordRepository.findByIdAndApplicationIdAndUniqueKey_EntryIdAndCreatedAtBetween(any(), any(), any(), any(), any()))
        .thenReturn(initialEntity);
    when(recordRepository.save(any())).thenAnswer(i -> i.getArgument(0));

    // when
    var result = kakaotalkRecordService.updateRecordStatusToNextSuccess(
        safeSearch,
        KakaotalkRecordStatusType.REQUEST_SUBMITTED,
        extra);

    // then
    assertThat(result.status()).isEqualTo(KakaotalkRecordStatusType.REQUEST_SUBMITTED);
    assertThat(result.requestId()).isEqualTo(nhnRequestId);

    verify(recordRepository)
        .findByIdAndApplicationIdAndUniqueKey_EntryIdAndCreatedAtBetween(any(), any(), any(), any(), any());
    verify(recordRepository)
        .save(any());
  }

  @Test
  @DisplayName(value = "Kakaotalk record state transition test. REQUEST_ACCEPTED -> REQUEST_FAILED")
  public void state_transition_test_REQUEST_ACCEPTED_to_REQUEST_FAILED() {
    // given
    var safeSearch = SafeSearchRecordDto.of(APPLICATION_ID, RECORD_ENTRY_ID, 1);
    var initialEntity = generateRecordEntity();
    initialEntity.setStatus(KakaotalkRecordStatusType.REQUEST_ACCEPTED);

    var reason = "unknown phone number";
    var extra = KakaotalkRecordExtra.of(null, reason);
    when(recordRepository.findByIdAndApplicationIdAndUniqueKey_EntryIdAndCreatedAtBetween(any(), any(), any(), any(), any()))
        .thenReturn(initialEntity);
    when(recordRepository.save(any())).thenAnswer(i -> i.getArgument(0));

    // when
    var result = kakaotalkRecordService.updateRecordStatusToNextFailure(
        safeSearch,
        KakaotalkRecordStatusType.REQUEST_FAILED,
        extra);

    // then
    assertThat(result.status()).isEqualTo(KakaotalkRecordStatusType.REQUEST_FAILED);
    assertThat(result.failedReason()).isEqualTo(reason);

    verify(recordRepository)
        .findByIdAndApplicationIdAndUniqueKey_EntryIdAndCreatedAtBetween(any(), any(), any(), any(), any());
    verify(recordRepository)
        .save(any());
  }

  @Test
  @DisplayName(value = "Kakaotalk record state transition test. REQUEST_ACCEPTED -> DELIVERED (not available transition)")
  public void state_transition_test_REQUEST_ACCEPTED_to_DELIVERED() {
    // given
    var safeSearch = SafeSearchRecordDto.of(APPLICATION_ID, RECORD_ENTRY_ID, 1);
    var initialEntity = generateRecordEntity();
    initialEntity.setStatus(KakaotalkRecordStatusType.REQUEST_ACCEPTED);

    when(recordRepository.findByIdAndApplicationIdAndUniqueKey_EntryIdAndCreatedAtBetween(any(), any(), any(), any(), any()))
        .thenReturn(initialEntity);

    // when
    try {
      kakaotalkRecordService.updateRecordStatusToNextFailure(
          safeSearch,
          KakaotalkRecordStatusType.DELIVERED,
          null);
    } catch (KakaotalkException e) {
      // then
      assertThat(e.getMessage()).contains("Not allowed");
      verify(recordRepository)
          .findByIdAndApplicationIdAndUniqueKey_EntryIdAndCreatedAtBetween(any(), any(), any(), any(), any());
    }
  }

  @Test
  void test_updateRecordDeliveredResult_DELIVERED() {
    // given
    final var requestId = UUID.randomUUID().toString();
    final var recipientSeq = 1L;
    final var resultCode = "1000";
    final var timestamp = ZonedDateTime.now();
    final var entity = generateRecordEntity();
    entity.setStatus(KakaotalkRecordStatusType.REQUEST_SUBMITTED);

    // when
    when(recordRepository.findByRequestIdAndRecipientSeqAndCreatedAtBetween(eq(requestId), eq(recipientSeq), any(), any()))
        .thenReturn(entity);
    when(recordRepository.save(entity)).thenReturn(entity);

    kakaotalkRecordService.updateRecordDeliveredResult(requestId, recipientSeq, resultCode, "", timestamp);

    // then
    var entityCaptor = ArgumentCaptor.forClass(KakaotalkRecordEntity.class);

    verify(recordRepository).findByRequestIdAndRecipientSeqAndCreatedAtBetween(eq(requestId), eq(recipientSeq), any(), any());
    verify(recordRepository).save(entityCaptor.capture());

    assertThat(entityCaptor.getValue().getStatus()).isEqualTo(KakaotalkRecordStatusType.DELIVERED);
    assertThat(entityCaptor.getValue().getDeliveredAt()).isEqualTo(timestamp);
    assertThat(entityCaptor.getValue().getCspResultCode()).isEqualTo(resultCode);
  }

  @Test
  void test_updateRecordDeliveredResult_DELIVERY_FAILED() {
    // given
    final var requestId = UUID.randomUUID().toString();
    final var recipientSeq = 1L;
    final var resultCode = "9999";
    final var timestamp = ZonedDateTime.now();
    final var entity = generateRecordEntity();
    entity.setStatus(KakaotalkRecordStatusType.REQUEST_SUBMITTED);

    // when
    when(recordRepository.findByRequestIdAndRecipientSeqAndCreatedAtBetween(eq(requestId), eq(recipientSeq), any(), any()))
        .thenReturn(entity);
    when(recordRepository.save(entity)).thenReturn(entity);

    kakaotalkRecordService.updateRecordDeliveredResult(requestId, recipientSeq, resultCode, "", timestamp);

    // then
    var entityCaptor = ArgumentCaptor.forClass(KakaotalkRecordEntity.class);

    verify(recordRepository).findByRequestIdAndRecipientSeqAndCreatedAtBetween(eq(requestId), eq(recipientSeq), any(), any());
    verify(recordRepository).save(entityCaptor.capture());

    assertThat(entityCaptor.getValue().getStatus()).isEqualTo(KakaotalkRecordStatusType.DELIVERY_FAILED);
    assertThat(entityCaptor.getValue().getFailedAt()).isEqualTo(timestamp);
    assertThat(entityCaptor.getValue().getCspResultCode()).isEqualTo(resultCode);
  }

  @Test
  void test_updateRecordDeliveredResult_empty_entity() {
    // given
    final var requestId = UUID.randomUUID().toString();
    final var requestId2 = UUID.randomUUID().toString();
    final var recipientSeq = 1L;
    final var resultCode = "1000";
    final var timestamp = ZonedDateTime.now();

    // when
    when(recordRepository.findByRequestIdAndRecipientSeqAndCreatedAtBetween(eq(requestId), eq(recipientSeq), any(), any()))
        .thenReturn(null);
    when(recordRepository.findByRequestIdAndRecipientSeqAndCreatedAtBetween(eq(requestId2), eq(recipientSeq), any(), any()))
        .thenReturn(generateRecordEntity());

    var exception = Assertions.assertThrows(KakaotalkException.class, () -> kakaotalkRecordService.updateRecordDeliveredResult(requestId, recipientSeq, resultCode, "", timestamp));
    var exception2 = Assertions.assertThrows(KakaotalkException.class, () -> kakaotalkRecordService.updateRecordDeliveredResult(requestId2, recipientSeq, resultCode, "", timestamp));

    // then
    Assertions.assertEquals(ErrorType.KAKAOTALK_RECORD_LOAD_ERROR, exception.getErrorType());
    Assertions.assertEquals(ErrorType.KAKAOTALK_RECORD_STATUS_UPDATING_ERROR, exception2.getErrorType());
  }
}