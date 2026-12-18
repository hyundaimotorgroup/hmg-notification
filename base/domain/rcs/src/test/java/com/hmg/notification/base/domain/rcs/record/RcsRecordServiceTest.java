package com.hmg.notification.base.domain.rcs.record;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.common.dto.rcs.enumerate.RcsRecordStatusType;
import com.hmg.notification.base.common.error.RcsException;
import com.hmg.notification.base.domain.rcs.record.dto.UpdateRcsRecordDeliveryReportDto;
import com.hmg.notification.base.domain.rcs.record.model.entity.RcsRecordEntity;
import com.hmg.notification.base.domain.rcs.setting.webhook.model.dto.CreateRcsInboundMessageDto;
import com.hmg.notification.base.domain.rcs.setting.webhook.model.dto.UpdateRcsRecordSeenDto;
import jakarta.persistence.PersistenceException;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RcsRecordServiceTest {

  private final RcsRecordEntryRepository recordEntryRepository;
  private final RcsRecordRepository rcsRecordRepository;
  private final RcsInboundMessageRepository rcsInboundMessageRepository;
  private final RcsRecordService rcsRecordService;

  RcsRecordServiceTest() {
    this.recordEntryRepository = mock(RcsRecordEntryRepository.class);
    this.rcsRecordRepository = mock(RcsRecordRepository.class);
    this.rcsInboundMessageRepository = mock(RcsInboundMessageRepository.class);
    this.rcsRecordService = new RcsRecordService(recordEntryRepository, rcsRecordRepository, rcsInboundMessageRepository);
  }

  private static final String VENDOR_MESSAGE_ID = "vendor-msg-001";
  private static final Long RECORD_ID = 42L;

  private UpdateRcsRecordDeliveryReportDto buildDeliveryReportDto(final RcsRecordStatusType status) {
    return UpdateRcsRecordDeliveryReportDto.builder()
        .vendorMessageId(VENDOR_MESSAGE_ID)
        .status(status)
        .vendorDeliveryResultCode("3:1")
        .vendorDeliveryResultStatus("DELIVERED")
        .vendorDeliveryErrorCode("0:0")
        .vendorDeliveryErrorStatus("NO_ERROR")
        .totalMessageParts(1L)
        .totalMessagePrice(BigDecimal.valueOf(0.05))
        .currency("USD")
        .doneAt(ZonedDateTime.now())
        .build();
  }

  // ─── updateRecordStatusAsDelivered ───────────────────────────────────────────

  @Test
  @DisplayName("updateRecordStatusAsDelivered - 성공: DELIVERED 상태로 전이")
  void updateRecordStatusAsDelivered_Success() {
    // given
    final var entity = mock(RcsRecordEntity.class);
    when(entity.getId()).thenReturn(RECORD_ID);
    when(entity.getStatus()).thenReturn(RcsRecordStatusType.REQUEST_SUBMITTED); // DELIVERED.previous()에 포함
    when(rcsRecordRepository.findByVendorMessageIdAndCreatedAtAfter(any(), any())).thenReturn(entity);
    when(rcsRecordRepository.save(entity)).thenReturn(entity);

    final var dto = buildDeliveryReportDto(RcsRecordStatusType.DELIVERED);

    // when
    final var result = rcsRecordService.updateRecordStatusAsDelivered(dto);

    // then
    verify(rcsRecordRepository).save(entity);
    assertThat(result).isNotNull();
    assertThat(result.recordId()).isEqualTo(RECORD_ID);
  }

  @Test
  @DisplayName("updateRecordStatusAsDelivered - 실패: 레코드 없음 → RcsException")
  void updateRecordStatusAsDelivered_Fail_NotFound() {
    // given
    when(rcsRecordRepository.findByVendorMessageIdAndCreatedAtAfter(any(), any())).thenReturn(null);

    final var dto = buildDeliveryReportDto(RcsRecordStatusType.DELIVERED);

    // when & then
    assertThatThrownBy(() -> rcsRecordService.updateRecordStatusAsDelivered(dto))
        .isInstanceOf(RcsException.class);
  }

  @Test
  @DisplayName("updateRecordStatusAsDelivered - 실패: 전이 불가 상태 → RcsException")
  void updateRecordStatusAsDelivered_Fail_InvalidStatus() {
    // given
    final var entity = mock(RcsRecordEntity.class);
    when(entity.getStatus()).thenReturn(RcsRecordStatusType.REQUEST_ACCEPTED); // DELIVERED.previous() 미포함
    when(rcsRecordRepository.findByVendorMessageIdAndCreatedAtAfter(any(), any())).thenReturn(entity);

    final var dto = buildDeliveryReportDto(RcsRecordStatusType.DELIVERED);

    // when & then
    assertThatThrownBy(() -> rcsRecordService.updateRecordStatusAsDelivered(dto))
        .isInstanceOf(RcsException.class);
  }

  // ─── updateRecordStatusAsDeliveryFailed ──────────────────────────────────────

  @Test
  @DisplayName("updateRecordStatusAsDeliveryFailed - 성공: DELIVERY_FAILED 상태로 전이")
  void updateRecordStatusAsDeliveryFailed_Success() {
    // given
    final var entity = mock(RcsRecordEntity.class);
    when(entity.getId()).thenReturn(RECORD_ID);
    when(entity.getStatus()).thenReturn(RcsRecordStatusType.REQUEST_SUBMITTED); // DELIVERY_FAILED.previous()에 포함
    when(rcsRecordRepository.findByVendorMessageIdAndCreatedAtAfter(any(), any())).thenReturn(entity);
    when(rcsRecordRepository.save(entity)).thenReturn(entity);

    final var dto = buildDeliveryReportDto(RcsRecordStatusType.DELIVERY_FAILED);

    // when
    final var result = rcsRecordService.updateRecordStatusAsDeliveryFailed(dto);

    // then
    verify(rcsRecordRepository).save(entity);
    assertThat(result).isNotNull();
    assertThat(result.recordId()).isEqualTo(RECORD_ID);
  }

  @Test
  @DisplayName("updateRecordStatusAsDeliveryFailed - 실패: 레코드 없음 → RcsException")
  void updateRecordStatusAsDeliveryFailed_Fail_NotFound() {
    // given
    when(rcsRecordRepository.findByVendorMessageIdAndCreatedAtAfter(any(), any())).thenReturn(null);

    final var dto = buildDeliveryReportDto(RcsRecordStatusType.DELIVERY_FAILED);

    // when & then
    assertThatThrownBy(() -> rcsRecordService.updateRecordStatusAsDeliveryFailed(dto))
        .isInstanceOf(RcsException.class);
  }

  @Test
  @DisplayName("updateRecordStatusAsDeliveryFailed - 실패: 전이 불가 상태 → RcsException")
  void updateRecordStatusAsDeliveryFailed_Fail_InvalidStatus() {
    // given
    final var entity = mock(RcsRecordEntity.class);
    when(entity.getStatus()).thenReturn(RcsRecordStatusType.REQUEST_CANCELED); // DELIVERY_FAILED.previous() 미포함
    when(rcsRecordRepository.findByVendorMessageIdAndCreatedAtAfter(any(), any())).thenReturn(entity);

    final var dto = buildDeliveryReportDto(RcsRecordStatusType.DELIVERY_FAILED);

    // when & then
    assertThatThrownBy(() -> rcsRecordService.updateRecordStatusAsDeliveryFailed(dto))
        .isInstanceOf(RcsException.class);
  }

  // ─── updateRecordSeen ────────────────────────────────────────────────────────

  @Test
  @DisplayName("updateRecordSeen - 성공: seenAt 업데이트 후 저장")
  void updateRecordSeen_Success() {
    // given
    final var entity = mock(RcsRecordEntity.class);
    when(entity.getId()).thenReturn(RECORD_ID);
    when(rcsRecordRepository.findByVendorMessageIdAndCreatedAtAfter(any(), any())).thenReturn(entity);
    when(rcsRecordRepository.save(entity)).thenReturn(entity);

    final var seenAt = ZonedDateTime.now();
    final var dto = UpdateRcsRecordSeenDto.builder()
        .vendorMessageId(VENDOR_MESSAGE_ID)
        .seenAt(seenAt)
        .build();

    // when
    final var result = rcsRecordService.updateRecordSeen(dto);

    // then
    verify(entity).setSeenAt(seenAt);
    verify(rcsRecordRepository).save(entity);
    assertThat(result).isNotNull();
    assertThat(result.recordId()).isEqualTo(RECORD_ID);
  }

  @Test
  @DisplayName("updateRecordSeen - 실패: 레코드 없음 → RcsException")
  void updateRecordSeen_Fail_NotFound() {
    // given
    when(rcsRecordRepository.findByVendorMessageIdAndCreatedAtAfter(any(), any())).thenReturn(null);

    final var dto = UpdateRcsRecordSeenDto.builder()
        .vendorMessageId(VENDOR_MESSAGE_ID)
        .seenAt(ZonedDateTime.now())
        .build();

    // when & then
    assertThatThrownBy(() -> rcsRecordService.updateRecordSeen(dto))
        .isInstanceOf(RcsException.class);
  }

  // ─── getRecordByVendorMessageId ──────────────────────────────────────────────

  @Test
  @DisplayName("getRecordByVendorMessageId - 성공: RcsRecordResult 반환 (recordId 포함)")
  void getRecordByVendorMessageId_Success() {
    // given
    final var entity = mock(RcsRecordEntity.class);
    when(entity.getId()).thenReturn(RECORD_ID);
    when(rcsRecordRepository.findByVendorMessageIdAndCreatedAtAfter(any(), any())).thenReturn(entity);

    // when
    final var result = rcsRecordService.getRecordByVendorMessageId(VENDOR_MESSAGE_ID);

    // then
    assertThat(result).isNotNull();
    assertThat(result.recordId()).isEqualTo(RECORD_ID);
  }

  @Test
  @DisplayName("getRecordByVendorMessageId - 실패: 레코드 없음 → RcsException")
  void getRecordByVendorMessageId_Fail_NotFound() {
    // given
    when(rcsRecordRepository.findByVendorMessageIdAndCreatedAtAfter(any(), any())).thenReturn(null);

    // when & then
    assertThatThrownBy(() -> rcsRecordService.getRecordByVendorMessageId(VENDOR_MESSAGE_ID))
        .isInstanceOf(RcsException.class);
  }

  // ─── createInboundMessage ────────────────────────────────────────────────────

  @Test
  @DisplayName("createInboundMessage - 성공: 인바운드 메시지 생성")
  void createInboundMessage_Success() {
    // given
    final var savedEntity = mock(RcsInboundMessageEntity.class);
    when(rcsInboundMessageRepository.save(any())).thenReturn(savedEntity);

    final var dto = CreateRcsInboundMessageDto.of(
        UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), 1L,
        "sender-001", "01012341234",
        VENDOR_MESSAGE_ID, "{\"type\":\"TEXT\",\"text\":\"Hello\"}",
        ZonedDateTime.now(), BigDecimal.valueOf(0.05), "USD", "BASIC"
    );

    // when
    final var result = rcsRecordService.createInboundMessage(dto);

    // then
    verify(rcsInboundMessageRepository).save(any());
    assertThat(result).isNotNull();
  }

  @Test
  @DisplayName("createInboundMessage - 실패: DB 저장 실패 → RcsException")
  void createInboundMessage_Fail_PersistenceException() {
    // given
    when(rcsInboundMessageRepository.save(any()))
        .thenThrow(new PersistenceException("DB error"));

    final var dto = CreateRcsInboundMessageDto.of(
        UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), 1L,
        "sender-001", "01012341234",
        VENDOR_MESSAGE_ID, "{\"type\":\"TEXT\",\"text\":\"Hello\"}",
        ZonedDateTime.now(), BigDecimal.valueOf(0.05), "USD", "BASIC"
    );

    // when & then
    assertThatThrownBy(() -> rcsRecordService.createInboundMessage(dto))
        .isInstanceOf(RcsException.class);
  }
}
