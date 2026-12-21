package com.hmg.notification.integration.api.kakaotalk.service.management;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsContentType;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent;
import com.hmg.notification.base.domain.admin.applications.rcs.RcsApplicationService;
import com.hmg.notification.base.domain.admin.applications.rcs.model.dto.RcsApplicationDetailDto;
import com.hmg.notification.base.domain.admin.payer.model.dto.VendorPayerDetailDto;
import com.hmg.notification.base.domain.rcs.record.RcsRecordService;
import com.hmg.notification.base.domain.rcs.setting.webhook.RcsWebhookClient;
import com.hmg.notification.base.domain.rcs.setting.webhook.RcsWebhookService;
import com.hmg.notification.base.domain.rcs.template.RcsTemplateService;
import com.hmg.notification.base.domain.rcs.template.model.dto.CreateRcsTemplateDto;
import com.hmg.notification.base.domain.rcs.template.model.dto.RcsTemplateDetailDto;
import com.hmg.notification.base.domain.rcs.template.model.dto.UpdateRcsTemplateDto;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.SliceImpl;

class RcsAdminApiServiceTest {

  private final RcsTemplateService rcsTemplateService;
  private final RcsAdminApiService adminService;
  private final RcsApplicationService rcsApplicationService;
  private final RcsWebhookService rcsWebhookService;
  private final RcsRecordService rcsRecordService;
  private final RcsWebhookClient rcsWebhookClient;

  public RcsAdminApiServiceTest() {
    this.rcsTemplateService = mock(RcsTemplateService.class);
    this.rcsApplicationService = mock(RcsApplicationService.class);
    this.rcsWebhookService = mock(RcsWebhookService.class);
    this.rcsWebhookClient = mock(RcsWebhookClient.class);
    this.rcsRecordService = mock(RcsRecordService.class);
    this.adminService = new RcsAdminApiService(
        rcsTemplateService,
        rcsApplicationService,
        rcsWebhookService,
        rcsWebhookClient,
        rcsRecordService);
  }

  private static final UUID PRODUCT_ID = UUID.randomUUID();
  private static final UUID APPLICATION_ID = UUID.randomUUID();
  private static final UUID TEMPLATE_ID = UUID.randomUUID();
  private static final VendorPayerDetailDto VENDOR_PAYER = new VendorPayerDetailDto(
      1234L,
      "RCS Payer Test",
      VendorType.INFOBIP,
      List.of(NotificationType.RCS),
      "test-vendor-id",
      List.of(ApplicationRegion.EU, ApplicationRegion.NA),
      List.of(VendorRegion.DE, VendorRegion.US, VendorRegion.GLOBAL));

  private RcsTemplateDetailDto buildDetailDto(String name, String description) {
    var content = RcsContent.builder().type(RcsContentType.TEXT.name()).text("안녕하세요").build();
    return RcsTemplateDetailDto.of(
        0L, TEMPLATE_ID, PRODUCT_ID, APPLICATION_ID, name, null, description, content,
        true, Set.of(), ZonedDateTime.now(), "UNKNOWN", ZonedDateTime.now(), "UNKNOWN");
  }

  @Test
  @DisplayName("registerRcsTemplate - Success")
  void registerRcsTemplate_Success() {
    // given
    var content = RcsContent.builder().type(RcsContentType.TEXT.name()).text("안녕하세요").build();
    var createDto = CreateRcsTemplateDto.of("템플릿명", null, "설명", content);
    var detailDto = buildDetailDto("템플릿명", "설명");

    when(rcsTemplateService.createTemplate(PRODUCT_ID, APPLICATION_ID, createDto))
        .thenReturn(detailDto);

    // when
    var result = adminService.registerRcsTemplate(PRODUCT_ID, APPLICATION_ID, createDto);

    // then
    assertThat(result.templateId()).isEqualTo(TEMPLATE_ID);
    assertThat(result.productId()).isEqualTo(PRODUCT_ID);
    assertThat(result.name()).isEqualTo("템플릿명");
    assertThat(result.description()).isEqualTo("설명");
    verify(rcsTemplateService).createTemplate(PRODUCT_ID, APPLICATION_ID, createDto);
  }

  @Test
  @DisplayName("updateRcsTemplate - Success")
  void updateRcsTemplate_Success() {
    // given
    var newContent = RcsContent.builder().type(RcsContentType.TEXT.name()).text("변경된 내용").build();
    var updateDto = UpdateRcsTemplateDto.of("변경이름", null, "변경설명", newContent);
    var detailDto = buildDetailDto("변경이름", "변경설명");

    when(rcsTemplateService.updateTemplate(PRODUCT_ID, TEMPLATE_ID, updateDto))
        .thenReturn(detailDto);

    // when
    var result = adminService.updateRcsTemplate(PRODUCT_ID, TEMPLATE_ID, updateDto);

    // then
    assertThat(result.templateId()).isEqualTo(TEMPLATE_ID);
    assertThat(result.name()).isEqualTo("변경이름");
    assertThat(result.description()).isEqualTo("변경설명");
    verify(rcsTemplateService).updateTemplate(PRODUCT_ID, TEMPLATE_ID, updateDto);
  }

  @Test
  @DisplayName("getRcsTemplates - Success")
  void getRcsTemplates_Success() {
    // given
    var detailDto = buildDetailDto("템플릿명", "설명");
    var pageRequest = PageRequest.of(0, 10);
    var slice = new SliceImpl<>(List.of(detailDto), pageRequest, true);

    when(rcsTemplateService.getTemplates(eq(PRODUCT_ID), any())).thenReturn(slice);
    when(rcsTemplateService.getTemplatesCount(eq(PRODUCT_ID), any())).thenReturn(1L);

    // when
    var result = adminService.getRcsTemplates(PRODUCT_ID, Set.of(), null, null, null, 0, 10);

    // then
    assertThat(result.templates()).hasSize(1);
    assertThat(result.templates().get(0).name()).isEqualTo("템플릿명");
    assertThat(result.totalCount()).isEqualTo(1L);
    assertThat(result.hasNext()).isTrue();
    assertThat(result.hasPrevious()).isFalse();
  }

  @Test
  @DisplayName("getRcsTemplates - Success: Empty")
  void getRcsTemplates_Success_Empty() {
    // given
    var pageRequest = PageRequest.of(0, 10);
    var emptySlice = new SliceImpl<RcsTemplateDetailDto>(List.of(), pageRequest, false);

    when(rcsTemplateService.getTemplates(eq(PRODUCT_ID), any())).thenReturn(emptySlice);
    when(rcsTemplateService.getTemplatesCount(eq(PRODUCT_ID), any())).thenReturn(0L);

    // when
    var result = adminService.getRcsTemplates(PRODUCT_ID, Set.of(), null, null, null, 0, 10);

    // then
    assertThat(result.templates()).isEmpty();
    assertThat(result.totalCount()).isEqualTo(0L);
    assertThat(result.hasNext()).isFalse();
  }

  @Test
  @DisplayName("getRcsTemplate - Success")
  void getRcsTemplate_Success() {
    // given
    var detailDto = buildDetailDto("템플릿명", "설명");

    when(rcsTemplateService.getTemplate(PRODUCT_ID, TEMPLATE_ID)).thenReturn(detailDto);

    // when
    var result = adminService.getRcsTemplate(PRODUCT_ID, TEMPLATE_ID);

    // then
    assertThat(result.templateId()).isEqualTo(TEMPLATE_ID);
    assertThat(result.productId()).isEqualTo(PRODUCT_ID);
    assertThat(result.name()).isEqualTo("템플릿명");
    verify(rcsTemplateService).getTemplate(PRODUCT_ID, TEMPLATE_ID);
  }

  @Test
  @DisplayName("deleteRcsTemplate")
  void deleteRcsTemplate_Success() {
    // when
    adminService.deleteRcsTemplate(PRODUCT_ID, TEMPLATE_ID);

    // then
    verify(rcsTemplateService).deleteTemplate(PRODUCT_ID, TEMPLATE_ID);
  }

  @Test
  @DisplayName("getRcsSenderList - 발신자 목록을 정상적으로 조회한다")
  void getRcsSenderList_Success() {
    // given
    final var sectors = Set.of("billing");
    final var sender = "테스트발신자";
    final var brand = "HMG";

    final var applicationDetailDto = RcsApplicationDetailDto.builder()
        .productId(PRODUCT_ID)
        .applicationId(APPLICATION_ID)
        .name("test-rcs-app")
        .description("test description")
        .applicationRegion(ApplicationRegion.EU)
        .vendorRegion(VendorRegion.DE)
        .enabled(true)
        .sender(sender)
        .brand(brand)
        .vendorPayer(VENDOR_PAYER)
        .sectors(sectors)
        .build();

    @SuppressWarnings("unchecked")
    var senderList = (java.util.List) List.of(applicationDetailDto);
    when(rcsApplicationService.getSenderList(
        PRODUCT_ID, ApplicationRegion.EU, sectors, sender, brand
    )).thenReturn(senderList);

    // when
    final var result = adminService.getRcsSenderList(
        PRODUCT_ID, ApplicationRegion.EU, sectors, sender, brand
    );

    // then
    assertThat(result).hasSize(1);
    assertThat(result.get(0).senderNumber()).isEqualTo(sender);
    assertThat(result.get(0).brand()).isEqualTo(brand);
    assertThat(result.get(0).applicationId()).isEqualTo(APPLICATION_ID.toString());
    assertThat(result.get(0).productId()).isEqualTo(PRODUCT_ID.toString());
    assertThat(result.get(0).region()).isEqualTo(ApplicationRegion.EU);
    verify(rcsApplicationService).getSenderList(
        PRODUCT_ID, ApplicationRegion.EU, sectors, sender, brand
    );
  }

  @Test
  @DisplayName("getRcsSenderList - 조건에 맞는 결과가 없으면 빈 리스트를 반환한다")
  void getRcsSenderList_Empty() {
    // given
    final var sectors = Set.of("billing");

    @SuppressWarnings("unchecked")
    var emptyList = (java.util.List) List.of();
    when(rcsApplicationService.getSenderList(any(), any(), any(), any(), any()))
        .thenReturn(emptyList);

    // when
    final var result = adminService.getRcsSenderList(
        PRODUCT_ID, ApplicationRegion.EU, sectors, "없는발신자", null
    );

    // then
    assertThat(result).isEmpty();
  }

  @Test
  @DisplayName("getRcsSenderList - senderName, brand null로 전달 시 전체 목록을 반환한다")
  void getRcsSenderList_NoFilter_ReturnsAll() {
    // given
    final var sectors = Set.of("ALL");
    final var app1 = RcsApplicationDetailDto.builder()
        .productId(PRODUCT_ID)
        .applicationId(UUID.randomUUID())
        .name("app1")
        .applicationRegion(ApplicationRegion.EU)
        .vendorRegion(VendorRegion.DE)
        .vendorPayer(VENDOR_PAYER)
        .sender("발신자A")
        .brand("브랜드A")
        .build();
    final var app2 = RcsApplicationDetailDto.builder()
        .productId(PRODUCT_ID)
        .applicationId(UUID.randomUUID())
        .name("app2")
        .applicationRegion(ApplicationRegion.NA)
        .vendorRegion(VendorRegion.US)
        .vendorPayer(VENDOR_PAYER)
        .sender("발신자B")
        .brand("브랜드B")
        .build();

    @SuppressWarnings("unchecked")
    var allList = (java.util.List) List.of(app1, app2);
    when(rcsApplicationService.getSenderList(any(), any(), any(), any(), any()))
        .thenReturn(allList);

    // when
    final var result = adminService.getRcsSenderList(
        PRODUCT_ID, null, sectors, null, null
    );

    // then
    assertThat(result).hasSize(2);
  }
}