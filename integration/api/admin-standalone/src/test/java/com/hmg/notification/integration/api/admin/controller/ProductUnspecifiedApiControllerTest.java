package com.hmg.notification.integration.api.admin.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.admin.controller.admin.ProductUnspecifiedApiController;
import com.hmg.notification.integration.api.admin.model.communication.vendor.VendorPayerListResponse;
import com.hmg.notification.integration.api.admin.model.communication.vendor.VendorPayerRequest;
import com.hmg.notification.integration.api.admin.model.communication.vendor.VendorPayerResponse;
import com.hmg.notification.integration.api.admin.service.AdminApiService;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ProductUnspecifiedApiControllerTest {

  private final AdminApiService adminApiService;
  private final ProductUnspecifiedApiController controller;

  public ProductUnspecifiedApiControllerTest() {
    this.adminApiService = mock(AdminApiService.class);
    this.controller = new ProductUnspecifiedApiController(adminApiService);
  }

  private static final VendorPayerResponse VENDOR_PAYER_RESPONSE = new VendorPayerResponse(
      0L,
      "AWS ICT Payer",
      VendorType.AWS,
      "123456789067",
      List.of(NotificationType.EMAIL, NotificationType.SMS, NotificationType.PUSH),
      List.of(ApplicationRegion.KR, ApplicationRegion.EU, ApplicationRegion.NA),
      List.of(VendorRegion.KR));

  private static final VendorPayerRequest VENDOR_PAYER_REQUEST = new VendorPayerRequest(
      "AWS ICT Payer",
      List.of(NotificationType.EMAIL, NotificationType.SMS, NotificationType.PUSH),
      VendorType.AWS,
      "123456789067",
      List.of(ApplicationRegion.KR, ApplicationRegion.EU, ApplicationRegion.NA),
      List.of(VendorRegion.KR));

  private RequestBinding webRequestBinding() {
    final var requestBinding = mock(RequestBinding.class);
    when(requestBinding.isApi()).thenReturn(false);
    return requestBinding;
  }

  private RequestBinding apiRequestBinding() {
    final var requestBinding = mock(RequestBinding.class);
    when(requestBinding.isApi()).thenReturn(true);
    return requestBinding;
  }

  // ── GET /vendor-payers ────────────────────────────────────────────────────

  @Test
  @DisplayName("getVendorPayers - notificationType 없이 요청하면 전체 VendorPayer 목록을 반환한다")
  void getVendorPayers_withoutFilter_returnsAll() {
    // given
    final var expectedResponse = new VendorPayerListResponse(List.of(VENDOR_PAYER_RESPONSE));
    when(adminApiService.getVendorPayers(null, null)).thenReturn(expectedResponse);

    // when
    final var result = controller.getVendorTypes(null, null, webRequestBinding());

    // then
    assertThat(result.vendorTypes()).hasSize(1);
    assertThat(result.vendorTypes().getFirst().payerId()).isEqualTo(0L);
    assertThat(result.vendorTypes().getFirst().vendorType()).isEqualTo(VendorType.AWS);
    verify(adminApiService).getVendorPayers(null, null);
  }

  @Test
  @DisplayName("getVendorPayers - notificationType으로 필터링하면 해당 타입을 지원하는 목록을 반환한다")
  void getVendorPayers_withNotificationTypeFilter_returnsFiltered() {
    // given
    final var notificationType = "SMS";
    final var expectedResponse = new VendorPayerListResponse(List.of(VENDOR_PAYER_RESPONSE));
    when(adminApiService.getVendorPayers(notificationType, null)).thenReturn(expectedResponse);

    // when
    final var result = controller.getVendorTypes(notificationType, null, webRequestBinding());

    // then
    assertThat(result.vendorTypes()).hasSize(1);
    assertThat(result.vendorTypes().getFirst().notificationTypes()).contains(NotificationType.SMS);
    verify(adminApiService).getVendorPayers(notificationType, null);
  }

  @Test
  @DisplayName("getVendorPayers - applicationRegion만 지정하면 해당 리전을 지원하는 목록을 반환한다")
  void getVendorPayers_withApplicationRegionFilter_returnsFiltered() {
    // given
    final var applicationRegion = "KR";
    final var expectedResponse = new VendorPayerListResponse(List.of(VENDOR_PAYER_RESPONSE));
    when(adminApiService.getVendorPayers(null, applicationRegion)).thenReturn(expectedResponse);

    // when
    final var result = controller.getVendorTypes(null, applicationRegion, webRequestBinding());

    // then
    assertThat(result.vendorTypes()).hasSize(1);
    assertThat(result.vendorTypes().getFirst().regions()).contains(ApplicationRegion.KR);
    verify(adminApiService).getVendorPayers(null, applicationRegion);
  }

  @Test
  @DisplayName("getVendorPayers - notificationType과 applicationRegion을 모두 지정하면 두 조건을 AND로 필터링한다")
  void getVendorPayers_withBothFilters_returnsFiltered() {
    // given
    final var notificationType = "SMS";
    final var applicationRegion = "KR";
    final var expectedResponse = new VendorPayerListResponse(List.of(VENDOR_PAYER_RESPONSE));
    when(adminApiService.getVendorPayers(notificationType, applicationRegion)).thenReturn(expectedResponse);

    // when
    final var result = controller.getVendorTypes(notificationType, applicationRegion, webRequestBinding());

    // then
    assertThat(result.vendorTypes()).hasSize(1);
    assertThat(result.vendorTypes().getFirst().notificationTypes()).contains(NotificationType.SMS);
    assertThat(result.vendorTypes().getFirst().regions()).contains(ApplicationRegion.KR);
    verify(adminApiService).getVendorPayers(notificationType, applicationRegion);
  }

  @Test
  @DisplayName("getVendorPayers - API Key 요청이면 AdminException이 발생한다")
  void getVendorPayers_withApiRequest_throwsAdminException() {
    // when & then
    assertThatThrownBy(() -> controller.getVendorTypes(null, null, apiRequestBinding()))
        .isInstanceOf(AdminException.class);
  }

  // ── GET /vendor-payers/{payerId} ─────────────────────────────────────────

  @Test
  @DisplayName("getVendorPayer - payerId로 단일 VendorPayer를 조회한다")
  void getVendorPayer_validPayerId_returnsResponse() {
    // given
    final var payerId = 0L;
    when(adminApiService.getVendorPayer(payerId)).thenReturn(VENDOR_PAYER_RESPONSE);

    // when
    final var result = controller.getVendorType(payerId, webRequestBinding());

    // then
    assertThat(result.payerId()).isEqualTo(payerId);
    assertThat(result.payerName()).isEqualTo("AWS ICT Payer");
    assertThat(result.vendorType()).isEqualTo(VendorType.AWS);
    verify(adminApiService).getVendorPayer(payerId);
  }

  @Test
  @DisplayName("getVendorPayer - API Key 요청이면 AdminException이 발생한다")
  void getVendorPayer_withApiRequest_throwsAdminException() {
    // when & then
    assertThatThrownBy(() -> controller.getVendorType(0L, apiRequestBinding()))
        .isInstanceOf(AdminException.class);
  }

  // ── POST /vendor-payers ───────────────────────────────────────────────────

  @Test
  @DisplayName("addVendorPayer - 유효한 요청으로 VendorPayer를 등록하고 결과를 반환한다")
  void addVendorPayer_validRequest_returnsCreatedResponse() {
    // given
    when(adminApiService.insertVendorPayer(VENDOR_PAYER_REQUEST)).thenReturn(VENDOR_PAYER_RESPONSE);

    // when
    final var result = controller.addVendorType(VENDOR_PAYER_REQUEST, webRequestBinding());

    // then
    assertThat(result.payerName()).isEqualTo("AWS ICT Payer");
    assertThat(result.vendorId()).isEqualTo("123456789067");
    assertThat(result.regions()).containsExactlyInAnyOrder(
        ApplicationRegion.KR, ApplicationRegion.EU, ApplicationRegion.NA);
    verify(adminApiService).insertVendorPayer(VENDOR_PAYER_REQUEST);
  }

  @Test
  @DisplayName("addVendorPayer - API Key 요청이면 AdminException이 발생한다")
  void addVendorPayer_withApiRequest_throwsAdminException() {
    // when & then
    assertThatThrownBy(() -> controller.addVendorType(VENDOR_PAYER_REQUEST, apiRequestBinding()))
        .isInstanceOf(AdminException.class);
  }

  // ── PUT /vendor-payers/{payerId} ──────────────────────────────────────────

  @Test
  @DisplayName("updateVendorPayer - payerId와 변경 내용으로 VendorPayer를 수정하고 결과를 반환한다")
  void updateVendorPayer_validRequest_returnsUpdatedResponse() {
    // given
    final var payerId = 0L;
    final var updatedResponse = new VendorPayerResponse(
        payerId,
        "AWS ICT Payer Updated",
        VendorType.AWS,
        "123456789067",
        List.of(NotificationType.EMAIL),
        List.of(ApplicationRegion.KR),
        List.of(VendorRegion.KR));
    when(adminApiService.updateVendorPayer(payerId, VENDOR_PAYER_REQUEST)).thenReturn(updatedResponse);

    // when
    final var result = controller.updateVendorType(payerId, VENDOR_PAYER_REQUEST, webRequestBinding());

    // then
    assertThat(result.payerId()).isEqualTo(payerId);
    assertThat(result.payerName()).isEqualTo("AWS ICT Payer Updated");
    verify(adminApiService).updateVendorPayer(payerId, VENDOR_PAYER_REQUEST);
  }

  @Test
  @DisplayName("updateVendorPayer - API Key 요청이면 AdminException이 발생한다")
  void updateVendorPayer_withApiRequest_throwsAdminException() {
    // when & then
    assertThatThrownBy(() -> controller.updateVendorType(0L, VENDOR_PAYER_REQUEST, apiRequestBinding()))
        .isInstanceOf(AdminException.class);
  }

  // ── DELETE /vendor-payers/{payerId} ──────────────────────────────────────

  @Test
  @DisplayName("deleteVendorPayer - payerId로 VendorPayer를 삭제한다")
  void deleteVendorPayer_validPayerId_callsService() {
    // given
    final var payerId = 0L;

    // when
    controller.deleteVendorType(payerId, webRequestBinding());

    // then
    verify(adminApiService).deleteVendorPayer(payerId);
  }

  @Test
  @DisplayName("deleteVendorPayer - API Key 요청이면 AdminException이 발생한다")
  void deleteVendorPayer_withApiRequest_throwsAdminException() {
    // when & then
    assertThatThrownBy(() -> controller.deleteVendorType(0L, apiRequestBinding()))
        .isInstanceOf(AdminException.class);
  }
}
