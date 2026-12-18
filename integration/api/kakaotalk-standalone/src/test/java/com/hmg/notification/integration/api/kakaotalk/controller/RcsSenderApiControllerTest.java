package com.hmg.notification.integration.api.kakaotalk.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.kakaotalk.controller.rcs.RcsSenderApiController;
import com.hmg.notification.integration.api.kakaotalk.model.management.rcs.sender.RcsSenderResponse;
import com.hmg.notification.integration.api.kakaotalk.service.management.RcsAdminApiService;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RcsSenderApiControllerTest {

  private final RcsAdminApiService adminApiService;
  private final RcsSenderApiController controller;

  public RcsSenderApiControllerTest() {
    this.adminApiService = mock(RcsAdminApiService.class);
    this.controller = new RcsSenderApiController(adminApiService);
  }

  private static final UUID PRODUCT_ID = UUID.randomUUID();

  @Test
  @DisplayName("getRcsSenderList - senderName, brand 파라미터로 발신자 목록을 조회한다")
  void getRcsSenderList_withFilters_success() {
    // given
    final var sectors = Set.of("billing");
    final var sender = "테스트발신자";
    final var brand = "HMG";

    final var requestBinding = mock(RequestBinding.class);
    when(requestBinding.productId()).thenReturn(PRODUCT_ID);
    when(requestBinding.region()).thenReturn(ApplicationRegion.KR);
    when(requestBinding.sectors()).thenReturn(sectors);

    final var expectedResponse = List.of(RcsSenderResponse.builder()
        .productId(PRODUCT_ID.toString())
        .applicationId(UUID.randomUUID().toString())
        .region(ApplicationRegion.KR)
        .senderNumber(sender)
        .brand(brand)
        .build());

    when(adminApiService.getRcsSenderList(PRODUCT_ID, ApplicationRegion.KR, sectors, sender, brand))
        .thenReturn(expectedResponse);

    // when
    final var result = controller.getRcsSenderList(sender, brand, requestBinding);

    // then
    assertThat(result).hasSize(1);
    assertThat(result.get(0).senderNumber()).isEqualTo(sender);
    assertThat(result.get(0).brand()).isEqualTo(brand);
    verify(adminApiService).getRcsSenderList(PRODUCT_ID, ApplicationRegion.KR, sectors, sender, brand);
  }

  @Test
  @DisplayName("getRcsSenderList - 파라미터 없이 요청하면 전체 발신자 목록을 반환한다")
  void getRcsSenderList_noFilters_returnsAll() {
    // given
    final var sectors = Set.of("ALL");

    final var requestBinding = mock(RequestBinding.class);
    when(requestBinding.productId()).thenReturn(PRODUCT_ID);
    when(requestBinding.region()).thenReturn(ApplicationRegion.KR);
    when(requestBinding.sectors()).thenReturn(sectors);

    final var expectedResponse = List.of(
        RcsSenderResponse.builder().senderNumber("발신자A").brand("브랜드A").build(),
        RcsSenderResponse.builder().senderNumber("발신자B").brand("브랜드B").build()
    );

    when(adminApiService.getRcsSenderList(any(), any(), any(), isNull(), isNull()))
        .thenReturn(expectedResponse);

    // when
    final var result = controller.getRcsSenderList(null, null, requestBinding);

    // then
    assertThat(result).hasSize(2);
    verify(adminApiService).getRcsSenderList(PRODUCT_ID, ApplicationRegion.KR, sectors, null, null);
  }

  @Test
  @DisplayName("getRcsSenderList - 결과가 없으면 빈 리스트를 반환한다")
  void getRcsSenderList_empty() {
    // given
    final var sectors = Set.of("billing");

    final var requestBinding = mock(RequestBinding.class);
    when(requestBinding.productId()).thenReturn(PRODUCT_ID);
    when(requestBinding.region()).thenReturn(ApplicationRegion.KR);
    when(requestBinding.sectors()).thenReturn(sectors);

    when(adminApiService.getRcsSenderList(any(), any(), any(), any(), any()))
        .thenReturn(List.of());

    // when
    final var result = controller.getRcsSenderList("없는발신자", null, requestBinding);

    // then
    assertThat(result).isEmpty();
  }
}