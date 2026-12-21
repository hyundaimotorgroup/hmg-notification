package com.hmg.notification.integration.api.v2.rcs;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.dto.admin.model.applications.rcs.RcsApplicationResult;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsRecordStatusType;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.domain.admin.applications.rcs.RcsApplicationService;
import com.hmg.notification.base.domain.admin.payer.model.dto.VendorPayerDetailDto;
import com.hmg.notification.base.send.rcs.RcsSendService;
import com.hmg.notification.base.send.rcs.model.communication.RcsSingleSendResult;
import com.hmg.notification.integration.api.v2.rcs.model.RcsSendResponse;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class RcsApiServiceTest {

  private final RcsApplicationService rcsApplicationService = mock(RcsApplicationService.class);
  private final RcsSendService rcsSendService = mock(RcsSendService.class);
  private final RcsApiService rcsApiService = new RcsApiService(rcsApplicationService, rcsSendService);

  @Test
  void sendSingle_success() {
    // given
    final var productId = UUID.randomUUID();
    final var applicationId = UUID.randomUUID();
    final var templateId = UUID.randomUUID();
    final var entryId = UUID.randomUUID();

    final var application = mockApplication(productId, applicationId);
    final var sendResult = new RcsSingleSendResult(entryId, 1L, RcsRecordStatusType.REQUEST_ACCEPTED);

    when(rcsApplicationService.getFromId(applicationId)).thenReturn(application);
    when(rcsSendService.sendSingleMessage(any(), any())).thenReturn(sendResult);

    // when
    final RcsSendResponse response = rcsApiService.sendSingle(
        applicationId, templateId, "+821012345678", Map.of(), "trackingKey", "idempotencyKey");

    // then
    assertThat(response.recordEntryId()).isEqualTo(entryId);
    assertThat(response.recordNumber()).isEqualTo(1L);
    assertThat(response.templateId()).isEqualTo(templateId);
    assertThat(response.recipientNumber()).isEqualTo("+821012345678");
    assertThat(response.status()).isEqualTo(RcsRecordStatusType.REQUEST_ACCEPTED);

    verify(rcsSendService).sendSingleMessage(any(), any());
  }

  @Test
  void sendSingle_not_exist_application() {
    // given
    final var applicationId = UUID.randomUUID();
    final var templateId = UUID.randomUUID();

    when(rcsApplicationService.getFromId(applicationId)).thenThrow(AdminException.of(
        "Failed recipientNumber load RCS application; " + applicationId,
        ErrorType.RCS_APPLICATION_LOAD_ERROR));

    // when
    var exception = Assertions.assertThrows(Exception.class,
        () -> rcsApiService.sendSingle(applicationId, templateId, "+821012345678", Map.of(), null, null));

    // then
    assertThat(((AdminException) exception).getErrorType()).isEqualTo(ErrorType.RCS_APPLICATION_LOAD_ERROR);
    verify(rcsSendService, never()).sendSingleMessage(any(), any());
  }

  private RcsApplicationResult mockApplication(final UUID productId, final UUID applicationId) {
    final RcsApplicationResult application = mock(RcsApplicationResult.class);
    when(application.productId()).thenReturn(productId);
    when(application.applicationId()).thenReturn(applicationId);
    when(application.sender()).thenReturn("sender_test");
    when(application.vendorPayer()).thenReturn(new VendorPayerDetailDto(
        1234L,
        "infobip-eu",
        VendorType.INFOBIP,
        List.of(NotificationType.RCS),
        "infobip-vendor",
        List.of(ApplicationRegion.EU),
        List.of(VendorRegion.DE)
    ));
    return application;
  }
}