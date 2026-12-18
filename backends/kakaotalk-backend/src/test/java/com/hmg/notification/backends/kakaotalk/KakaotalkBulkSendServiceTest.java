package com.hmg.notification.backends.kakaotalk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.backends.kakaotalk.model.nhn.KakaotalkBulkSendService;
import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.domain.kakaotalk.record.KakaotalkRecordService;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.KakaotalkRecordEntryDetailDto;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.UpdateKakaotalkRecordEntryClosedAtDto;
import com.hmg.notification.base.domain.notifier.SendMetadataService;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Slf4j
public class KakaotalkBulkSendServiceTest {

  private final SendMetadataService sendMetadataService;
  private final KakaotalkRecordService recordService;

  private final KakaotalkBulkSendService kakaotalkBulkSendService;

  public KakaotalkBulkSendServiceTest() {
    this.sendMetadataService = mock(SendMetadataService.class);
    this.recordService = mock(KakaotalkRecordService.class);

    this.kakaotalkBulkSendService = new KakaotalkBulkSendService(sendMetadataService, recordService);
  }

  @Test
  @DisplayName(value = "Close kakaotalk bulk request, requestClosedAt, submitClosedAt will be modified to now; success")
  public void closeRequestTest_all_closedAt_modified_success() {
    // given
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var recordEntryId = UUID.randomUUID();

    var tomorrow = ZonedDateTime.now().plusDays(1);

    var recordEntry = KakaotalkRecordEntryDetailDto.of(
        productId,
        applicationId,
        recordEntryId,
        SendType.BULK,
        null,
        null,
        tomorrow,
        tomorrow
    );
    when(recordService.getEntry(any(), any())).thenReturn(recordEntry);
    doNothing().when(sendMetadataService).putRequestClosedAt(any(), any());
    doNothing().when(sendMetadataService).putSubmitClosedAt(any(), any());
    when(recordService.updateRecordEntry(any())).thenAnswer(i -> {
      var updateEntry = (UpdateKakaotalkRecordEntryClosedAtDto) i.getArguments()[0];
      return KakaotalkRecordEntryDetailDto.of(
          productId,
          applicationId,
          recordEntryId,
          SendType.BULK,
          null,
          null,
          updateEntry.requestClosedAt(),
          updateEntry.submitClosedAt()
      );
    });
    // when
    var result = kakaotalkBulkSendService.closeRequest(productId, applicationId, recordEntryId);

    // then
    var now = ZonedDateTime.now();
    assertThat(result).isNotNull();
    assertThat(result.requestClosedAt()).isCloseTo(now, within(1, ChronoUnit.MINUTES));
    assertThat(result.submitClosedAt()).isCloseTo(now, within(1, ChronoUnit.MINUTES));

    verify(recordService).getEntry(any(), any());
    verify(sendMetadataService).putRequestClosedAt(any(), any());
    verify(sendMetadataService).putSubmitClosedAt(any(), any());
    verify(recordService).updateRecordEntry(any());
  }

  @Test
  @DisplayName(value = "Close kakaotalk bulk request, only submitClosedAt will be modified to now; success")
  public void closeRequestTest_requestClosedAt_modified_success() {
    // given
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var recordEntryId = UUID.randomUUID();

    var yesterday = ZonedDateTime.now().minusDays(1);
    var tomorrow = ZonedDateTime.now().plusDays(1);

    var recordEntry = KakaotalkRecordEntryDetailDto.of(
        productId,
        applicationId,
        recordEntryId,
        SendType.BULK,
        null,
        null,
        yesterday,
        tomorrow
    );
    when(recordService.getEntry(any(), any())).thenReturn(recordEntry);
    doNothing().when(sendMetadataService).putRequestClosedAt(any(), any());
    doNothing().when(sendMetadataService).putSubmitClosedAt(any(), any());
    when(recordService.updateRecordEntry(any())).thenAnswer(i -> {
      var updateEntry = (UpdateKakaotalkRecordEntryClosedAtDto) i.getArguments()[0];
      return KakaotalkRecordEntryDetailDto.of(
          productId,
          applicationId,
          recordEntryId,
          SendType.BULK,
          null,
          null,
          updateEntry.requestClosedAt(),
          updateEntry.submitClosedAt()
      );
    });
    // when
    var result = kakaotalkBulkSendService.closeRequest(productId, applicationId, recordEntryId);

    // then
    var now = ZonedDateTime.now();
    assertThat(result).isNotNull();
    assertThat(result.requestClosedAt()).isEqualTo(yesterday);
    assertThat(result.submitClosedAt()).isCloseTo(now, within(1, ChronoUnit.MINUTES));

    verify(recordService).getEntry(any(), any());
    verify(sendMetadataService).putRequestClosedAt(any(), any());
    verify(sendMetadataService).putSubmitClosedAt(any(), any());
    verify(recordService).updateRecordEntry(any());
  }
}