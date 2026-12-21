package com.hmg.notification.base.domain.whatsapp.record;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppRecordStatusType;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.WhatsAppException;
import com.hmg.notification.base.domain.whatsapp.record.model.dto.CreateWhatsAppInboundMessageDto;
import com.hmg.notification.base.domain.whatsapp.record.model.dto.UpdateWhatsAppRecordDeliveryReportDto;
import com.hmg.notification.base.domain.whatsapp.record.model.dto.UpdateWhatsAppRecordSeenDto;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class WhatsAppRecordServiceTest {

  private final WhatsAppRecordEntryRepository recordEntryRepository;
  private final WhatsAppRecordRepository recordRepository;
  private final WhatsAppInboundMessageRepository inboundMessageRepository;
  private final WhatsAppRecordService recordService;

  WhatsAppRecordServiceTest() {
    this.recordEntryRepository = mock(WhatsAppRecordEntryRepository.class);
    this.recordRepository = mock(WhatsAppRecordRepository.class);
    this.inboundMessageRepository = mock(WhatsAppInboundMessageRepository.class);
    this.recordService = new WhatsAppRecordService(recordEntryRepository, recordRepository,
        inboundMessageRepository);
  }

  @Test
  void test_createInboundMessage() {
    final var createRecordDto = CreateWhatsAppInboundMessageDto.of(
        UUID.randomUUID(),
        UUID.randomUUID(),
        UUID.randomUUID(),
        1L,
        ZonedDateTime.now().toString(),
        ZonedDateTime.now().toString(),
        UUID.randomUUID().toString(),
        "{\"type\":\"TEXT\",\"text\":\"Hello\"}",
        ZonedDateTime.now(),
        BigDecimal.valueOf(0.01),
        "USD"
    );

    when(inboundMessageRepository.save(any(WhatsAppInboundMessageEntity.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    recordService.createInboundMessage(createRecordDto);

    ArgumentCaptor<WhatsAppInboundMessageEntity> captor = ArgumentCaptor.forClass(
        WhatsAppInboundMessageEntity.class);
    verify(inboundMessageRepository).save(captor.capture());

    final WhatsAppInboundMessageEntity saved = captor.getValue();
    assertEquals(createRecordDto.productId(), saved.getProductId());
    assertEquals(createRecordDto.recordEntryId(), saved.getRecordEntryId());
    assertEquals(createRecordDto.recordId(), saved.getRecordId());
    assertEquals(createRecordDto.sender(), saved.getSender());
    assertEquals(createRecordDto.recipientNumber(), saved.getRecipientNumber());
    assertEquals(createRecordDto.vendorMessageId(), saved.getVendorMessageId());
    assertEquals(createRecordDto.messageJson(), saved.getMessageJson());
    assertEquals(createRecordDto.receivedAt(), saved.getReceivedAt());
    assertEquals(createRecordDto.totalMessagePrice(), saved.getTotalMessagePrice());
    assertEquals(createRecordDto.currency(), saved.getCurrency());
  }

  @Test
  void test_getRecordByVendorMessageId() {
    final String vendorMessageId = "vendor-msg-lookup-001";
    final WhatsAppRecordEntity entity = WhatsAppRecordEntity.builder()
        .vendorMessageId(vendorMessageId)
        .status(WhatsAppRecordStatusType.REQUEST_SUBMITTED)
        .build();

    when(recordRepository.findByVendorMessageIdAndCreatedAtAfter(eq(vendorMessageId), any())).thenReturn(Optional.of(entity));

    final var result = recordService.getRecordByVendorMessageId(vendorMessageId);

    assertNotNull(result);
    assertEquals(vendorMessageId, result.vendorMessageId());
    assertEquals(WhatsAppRecordStatusType.REQUEST_SUBMITTED, result.status());
  }

  @Test
  void test_getRecordByVendorMessageId_notFound() {
    final String vendorMessageId = "non-existent-vendor-msg";

    when(recordRepository.findByVendorMessageIdAndCreatedAtAfter(eq(vendorMessageId), any())).thenReturn(Optional.empty());

    final var exception = assertThrows(WhatsAppException.class,
        () -> recordService.getRecordByVendorMessageId(vendorMessageId));
    assertEquals(ErrorType.WHATSAPP_RECORD_STATUS_UPDATING_ERROR, exception.getErrorType());
  }

  @Test
  void test_updateRecordStatusAsDelivered() {
    final String vendorMessageId = "vendor-msg-123";
    final WhatsAppRecordStatusType previousStatus = WhatsAppRecordStatusType.REQUEST_SUBMITTED;
    final WhatsAppRecordStatusType newStatus = WhatsAppRecordStatusType.DELIVERED;
    final String vendorResultCode = "1:7";
    final String vendorResultStatus = "PENDING_ENROUTE";
    final Long totalMessageParts = 1L;
    final BigDecimal totalMessagePrice = new BigDecimal("0.05");
    final String currency = "USD";
    final ZonedDateTime doneAt = ZonedDateTime.now();

    final WhatsAppRecordEntity entity = WhatsAppRecordEntity.builder()
        .vendorMessageId(vendorMessageId)
        .status(previousStatus)
        .build();

    when(recordRepository.findByVendorMessageIdAndCreatedAtAfter(eq(vendorMessageId), any())).thenReturn(Optional.of(entity));
    when(recordRepository.save(any(WhatsAppRecordEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

    final var report = UpdateWhatsAppRecordDeliveryReportDto.builder()
        .vendorMessageId(vendorMessageId)
        .status(newStatus)
        .vendorDeliveryResultCode(vendorResultCode)
        .vendorDeliveryResultStatus(vendorResultStatus)
        .totalMessageParts(totalMessageParts)
        .totalMessagePrice(totalMessagePrice)
        .currency(currency)
        .failedReason(null)
        .doneAt(doneAt)
        .build();

    recordService.updateRecordStatusAsDelivered(report);

    ArgumentCaptor<WhatsAppRecordEntity> entityArgumentCaptor = ArgumentCaptor.forClass(WhatsAppRecordEntity.class);
    verify(recordRepository).save(entityArgumentCaptor.capture());

    final WhatsAppRecordEntity capturedEntity = entityArgumentCaptor.getValue();
    assertEquals(newStatus, capturedEntity.getStatus());
    assertEquals(vendorResultCode, capturedEntity.getVendorDeliveryResultCode());
    assertEquals(vendorResultStatus, capturedEntity.getVendorDeliveryResultStatus());
    assertEquals(totalMessageParts, capturedEntity.getTotalMessageParts());
    assertEquals(totalMessagePrice, capturedEntity.getTotalMessagePrice());
    assertEquals(currency, capturedEntity.getCurrency());
    assertEquals(doneAt, capturedEntity.getDeliveredAt());
  }

  @Test
  void test_updateRecordStatusAsDelivered_notFound() {
    final String vendorMessageId = "non-existent-msg";

    when(recordRepository.findByVendorMessageIdAndCreatedAtAfter(eq(vendorMessageId), any())).thenReturn(Optional.empty());

    final var report = UpdateWhatsAppRecordDeliveryReportDto.builder()
        .vendorMessageId(vendorMessageId)
        .status(WhatsAppRecordStatusType.DELIVERED)
        .vendorDeliveryResultCode("1:7")
        .vendorDeliveryResultStatus("PENDING_ENROUTE")
        .totalMessageParts(1L)
        .totalMessagePrice(BigDecimal.ZERO)
        .currency("USD")
        .failedReason(null)
        .doneAt(ZonedDateTime.now())
        .build();

    var exception = assertThrows(WhatsAppException.class,
        () -> recordService.updateRecordStatusAsDelivered(report));
    assertEquals(ErrorType.WHATSAPP_RECORD_STATUS_UPDATING_ERROR, exception.getErrorType());
  }

  @Test
  void test_updateRecordStatusAsDelivered_invalidStatus() {
    final String vendorMessageId = "vendor-msg-invalid-delivered";
    // REQUEST_ACCEPTED is not in DELIVERED.previous()
    final WhatsAppRecordEntity entity = WhatsAppRecordEntity.builder()
        .vendorMessageId(vendorMessageId)
        .status(WhatsAppRecordStatusType.REQUEST_ACCEPTED)
        .build();

    when(recordRepository.findByVendorMessageIdAndCreatedAtAfter(eq(vendorMessageId), any())).thenReturn(Optional.of(entity));

    final UpdateWhatsAppRecordDeliveryReportDto report = UpdateWhatsAppRecordDeliveryReportDto.builder()
        .vendorMessageId(vendorMessageId)
        .status(WhatsAppRecordStatusType.DELIVERED)
        .vendorDeliveryResultCode("1:7")
        .vendorDeliveryResultStatus("PENDING_ENROUTE")
        .totalMessageParts(1L)
        .totalMessagePrice(BigDecimal.ZERO)
        .currency("USD")
        .failedReason(null)
        .doneAt(ZonedDateTime.now())
        .build();

    var exception = assertThrows(WhatsAppException.class,
        () -> recordService.updateRecordStatusAsDelivered(report));
    assertEquals(ErrorType.WHATSAPP_RECORD_STATUS_UPDATING_ERROR, exception.getErrorType());
  }

  @Test
  void test_updateRecordStatusAsDeliveryFailed() {
    final String vendorMessageId = "vendor-msg-456";
    final WhatsAppRecordStatusType previousStatus = WhatsAppRecordStatusType.REQUEST_SUBMITTED;
    final WhatsAppRecordStatusType newStatus = WhatsAppRecordStatusType.DELIVERY_FAILED;
    final String failedReason = "Invalid recipient number";
    final ZonedDateTime doneAt = ZonedDateTime.now();

    final var entity = WhatsAppRecordEntity.builder()
        .vendorMessageId(vendorMessageId)
        .status(previousStatus)
        .build();

    when(recordRepository.findByVendorMessageIdAndCreatedAtAfter(eq(vendorMessageId), any())).thenReturn(Optional.of(entity));
    when(recordRepository.save(any(WhatsAppRecordEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

    final UpdateWhatsAppRecordDeliveryReportDto report = UpdateWhatsAppRecordDeliveryReportDto.builder()
        .vendorMessageId(vendorMessageId)
        .status(newStatus)
        .vendorDeliveryErrorCode("1:7012")
        .vendorDeliveryErrorStatus("EC_DEPLOYMENT_CONFIGURATION_ERROR")
        .totalMessageParts(1L)
        .totalMessagePrice(BigDecimal.ZERO)
        .currency("USD")
        .failedReason(failedReason)
        .doneAt(doneAt)
        .build();

    recordService.updateRecordStatusAsDeliveryFailed(report);

    ArgumentCaptor<WhatsAppRecordEntity> entityArgumentCaptor = ArgumentCaptor.forClass(WhatsAppRecordEntity.class);
    verify(recordRepository).save(entityArgumentCaptor.capture());

    final WhatsAppRecordEntity capturedEntity = entityArgumentCaptor.getValue();
    assertEquals(newStatus, capturedEntity.getStatus());
    assertEquals(failedReason, capturedEntity.getFailedReason());
    assertEquals(doneAt, capturedEntity.getFailedAt());
  }

  @Test
  void test_updateRecordStatusAsDeliveryFailed_invalidStatus() {
    final String vendorMessageId = "vendor-msg-invalid-delivery-failed";
    // REQUEST_CANCELED is not in DELIVERY_FAILED.previous()
    final WhatsAppRecordEntity entity = WhatsAppRecordEntity.builder()
        .vendorMessageId(vendorMessageId)
        .status(WhatsAppRecordStatusType.REQUEST_CANCELED)
        .build();

    when(recordRepository.findByVendorMessageIdAndCreatedAtAfter(eq(vendorMessageId), any())).thenReturn(Optional.of(entity));

    final UpdateWhatsAppRecordDeliveryReportDto report = UpdateWhatsAppRecordDeliveryReportDto.builder()
        .vendorMessageId(vendorMessageId)
        .status(WhatsAppRecordStatusType.DELIVERY_FAILED)
        .vendorDeliveryErrorCode("1:7012")
        .vendorDeliveryErrorStatus("EC_DEPLOYMENT_CONFIGURATION_ERROR")
        .totalMessageParts(1L)
        .totalMessagePrice(BigDecimal.ZERO)
        .currency("USD")
        .failedReason("Delivery failed")
        .doneAt(ZonedDateTime.now())
        .build();

    var exception = assertThrows(WhatsAppException.class,
        () -> recordService.updateRecordStatusAsDeliveryFailed(report));
    assertEquals(ErrorType.WHATSAPP_RECORD_STATUS_UPDATING_ERROR, exception.getErrorType());
  }

  @Test
  void test_updateRecordSeen() {
    final String vendorMessageId = "vendor-msg-seen-123";
    final ZonedDateTime seenAt = ZonedDateTime.now();

    final WhatsAppRecordEntity entity = WhatsAppRecordEntity.builder()
        .vendorMessageId(vendorMessageId)
        .status(WhatsAppRecordStatusType.DELIVERED)
        .build();

    when(recordRepository.findByVendorMessageIdAndCreatedAtAfter(eq(vendorMessageId), any())).thenReturn(Optional.of(entity));
    when(recordRepository.save(any(WhatsAppRecordEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

    final UpdateWhatsAppRecordSeenDto seen = UpdateWhatsAppRecordSeenDto.builder()
        .vendorMessageId(vendorMessageId)
        .seenAt(seenAt)
        .build();

    recordService.updateRecordSeen(seen);

    ArgumentCaptor<WhatsAppRecordEntity> entityArgumentCaptor = ArgumentCaptor.forClass(WhatsAppRecordEntity.class);
    verify(recordRepository).save(entityArgumentCaptor.capture());

    final WhatsAppRecordEntity capturedEntity = entityArgumentCaptor.getValue();
    assertEquals(seenAt, capturedEntity.getSeenAt());
  }

  @Test
  void test_updateRecordSeen_notFound() {
    final String vendorMessageId = "non-existent-seen-msg";

    when(recordRepository.findByVendorMessageIdAndCreatedAtAfter(eq(vendorMessageId), any())).thenReturn(Optional.empty());

    final UpdateWhatsAppRecordSeenDto seen = UpdateWhatsAppRecordSeenDto.builder()
        .vendorMessageId(vendorMessageId)
        .seenAt(ZonedDateTime.now())
        .build();

    var exception = assertThrows(WhatsAppException.class,
        () -> recordService.updateRecordSeen(seen));
    assertEquals(ErrorType.WHATSAPP_RECORD_STATUS_UPDATING_ERROR, exception.getErrorType());
  }
}
