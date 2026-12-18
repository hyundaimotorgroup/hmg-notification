package com.hmg.notification.backends.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.backends.admin.model.application.kakaotalk.RegisterKakaotalkApplicationDto;
import com.hmg.notification.backends.admin.model.application.push.RegisterPushApplicationDto;
import com.hmg.notification.backends.admin.model.application.push.UpdatePushPlatformApplicationApnsDto;
import com.hmg.notification.backends.admin.model.application.push.UpdatePushPlatformApplicationGcmDto;
import com.hmg.notification.backends.admin.model.application.sms.RegisterSmsApplicationDto;
import com.hmg.notification.backends.admin.model.aws.email.EmailSecurityDnsAttributesDetailDto;
import com.hmg.notification.backends.admin.model.dto.RegisterProductMock;
import com.hmg.notification.backends.admin.model.dto.UpdateApplicationMock;
import com.hmg.notification.backends.admin.model.dto.UpdateKakaotalkApplicationChannelMetaMock;
import com.hmg.notification.backends.admin.model.dto.UpdateProductMock;
import com.hmg.notification.backends.admin.model.nhn.kakaotalk.AuthenticateSenderProfileRequest;
import com.hmg.notification.backends.admin.model.nhn.kakaotalk.RegisterSenderProfileRequest;
import com.hmg.notification.backends.admin.model.nhn.kakaotalk.SenderProfileResponse;
import com.hmg.notification.backends.admin.model.product.dto.ApiKeyListResultDto;
import com.hmg.notification.backends.admin.model.product.dto.ProductListResultDto;
import com.hmg.notification.backends.admin.model.push.enumerate.PushPlatformType;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.PhaseType;
import com.hmg.notification.base.common.dto.admin.enumerate.ProductStatusType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkChannelRegistrationStatus;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.AwsException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.domain.admin.applications.email.EmailApplicationService;
import com.hmg.notification.base.domain.admin.applications.email.model.dto.EmailApplicationDetailDto;
import com.hmg.notification.base.domain.admin.applications.kakaotalk.KakaotalkApplicationService;
import com.hmg.notification.base.domain.admin.applications.kakaotalk.model.dto.KakaotalkApplicationDetailDto;
import com.hmg.notification.base.domain.admin.applications.model.dto.CreateApplicationDto;
import com.hmg.notification.base.domain.admin.applications.model.dto.UpdateApplicationMetaDto;
import com.hmg.notification.base.domain.admin.applications.push.PushApplicationService;
import com.hmg.notification.base.domain.admin.applications.push.model.dto.PushApplicationDetailDto;
import com.hmg.notification.base.domain.admin.applications.sms.SmsApplicationService;
import com.hmg.notification.base.domain.admin.applications.sms.model.dto.SmsApplicationDetailDto;
import com.hmg.notification.base.domain.admin.billings.BillingHistoryService;
import com.hmg.notification.base.domain.admin.billings.BillingKeyService;
import com.hmg.notification.base.domain.admin.billings.model.dto.BillingKeyDetailDto;
import com.hmg.notification.base.domain.admin.payer.VendorPayerService;
import com.hmg.notification.base.domain.admin.payer.model.dto.VendorPayerDetailDto;
import com.hmg.notification.base.domain.admin.product.ProductService;
import com.hmg.notification.base.domain.admin.product.model.dto.ApiKeyDetailDto;
import com.hmg.notification.base.domain.admin.product.model.dto.CreateProductDto;
import com.hmg.notification.base.domain.admin.product.model.dto.ProductDetailDto;
import com.hmg.notification.base.domain.admin.product.model.dto.UpdateProductMetaDto;
import com.hmg.notification.base.domain.admin.resource.owner.ResourceOwnerService;
import com.hmg.notification.base.domain.admin.resource.sector.ResourceSectorService;
import com.hmg.notification.base.domain.sms.record.SmsRecordService;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

public class AdminServiceTest {

  private final AwsPushAdminClient awsPushAdminClient;
  private final AwsEmailAdminClient awsEmailAdminClient;
  private final AwsSmsAdminClient awsSmsAdminClient;
  private final ProductService productService;
  private final VendorPayerService vendorPayerService;
  private final PushApplicationService pushApplicationService;
  private final EmailApplicationService emailApplicationService;
  private final SmsApplicationService smsApplicationService;
  private final KakaotalkApplicationService kakaotalkApplicationService;
  private final ResourceSectorService resourceSectorService;
  private final NhnKtbAdminClient nhnKtbAdminClient;
  private final NhnSmsAdminClient nhnSmsAdminClient;
  private final BillingKeyService billingKeyService;
  private final BillingHistoryService billingHistoryService;
  private final SmsRecordService smsRecordService;
  private final ResourceOwnerService resourceOwnerService;

  private final AdminService adminService;

  private static final VendorPayerDetailDto VENDOR_PAYER = new VendorPayerDetailDto(
      0L,
      "AWS ICT Payer",
      VendorType.AWS,
      List.of(NotificationType.EMAIL, NotificationType.SMS, NotificationType.PUSH),
      "12345",
      List.of(ApplicationRegion.KR, ApplicationRegion.EU, ApplicationRegion.NA),
      List.of(VendorRegion.US, VendorRegion.KR, VendorRegion.US));

  public AdminServiceTest() {
    this.awsPushAdminClient = mock(AwsPushAdminClient.class);
    this.awsEmailAdminClient = mock(AwsEmailAdminClient.class);
    this.awsSmsAdminClient = mock(AwsSmsAdminClient.class);
    this.productService = mock(ProductService.class);
    this.vendorPayerService = mock(VendorPayerService.class);
    this.pushApplicationService = mock(PushApplicationService.class);
    this.emailApplicationService = mock(EmailApplicationService.class);
    this.smsApplicationService = mock(SmsApplicationService.class);
    this.kakaotalkApplicationService = mock(KakaotalkApplicationService.class);
    this.resourceSectorService = mock(ResourceSectorService.class);
    this.nhnKtbAdminClient = mock(NhnKtbAdminClient.class);
    this.nhnSmsAdminClient = mock(NhnSmsAdminClient.class);
    this.billingKeyService = mock(BillingKeyService.class);
    this.billingHistoryService = mock(BillingHistoryService.class);
    this.smsRecordService = mock(SmsRecordService.class);
    this.resourceOwnerService = mock(ResourceOwnerService.class);

    this.adminService =
        new AdminService(
            awsPushAdminClient,
            awsEmailAdminClient,
            awsSmsAdminClient,
            productService,
            vendorPayerService,
            pushApplicationService,
            emailApplicationService,
            smsApplicationService,
            kakaotalkApplicationService,
            resourceSectorService,
            nhnKtbAdminClient,
            nhnSmsAdminClient,
            billingKeyService,
            billingHistoryService,
            smsRecordService,
            resourceOwnerService);
  }

  @Test
  @DisplayName("Register new product test; success")
  public void registerProductTest_Success() {
    // given
    var registerProduct =
        RegisterProductMock.builder()
            .name("test name")
            .description("test description")
            .phase(PhaseType.DEV)
            .build();
    var createProduct =
        CreateProductDto.builder()
            .name("test name")
            .description("test description")
            .phase(PhaseType.DEV)
            .build();
    var productId = UUID.randomUUID();
    var product =
        ProductDetailDto.builder()
            .productId(productId)
            .name("test name")
            .description("test description")
            .phase(PhaseType.DEV)
            .status(ProductStatusType.RUNNING)
            .enabled(true)
            .build();
    when(productService.create(eq(createProduct))).thenReturn(product);

    // when
    var actual = adminService.registerProduct(registerProduct);

    // then
    var expected =
        ProductDetailDto.builder()
            .productId(productId)
            .name("test name")
            .description("test description")
            .phase(PhaseType.DEV)
            .status(ProductStatusType.RUNNING)
            .enabled(true)
            .build();
    assertEquals(expected, actual);
    verify(productService, times(1)).create(any());
  }

  @Test
  @DisplayName("Update product meta; success")
  public void updateProductMetaTest_Success() {
    // given
    var productId = UUID.randomUUID();
    var updateProduct =
        UpdateProductMock.builder()
            .productId(productId)
            .name("test name")
            .description("test description")
            .build();
    var updateProductMeta =
        UpdateProductMetaDto.builder().name("test name").description("test description").build();
    var product =
        ProductDetailDto.builder()
            .productId(productId)
            .name("test name")
            .description("test description")
            .phase(PhaseType.DEV)
            .status(ProductStatusType.RUNNING)
            .enabled(true)
            .build();
    when(productService.updateMeta(eq(productId), eq(updateProductMeta))).thenReturn(product);

    // when
    var actual = adminService.updateProductMeta(updateProduct);

    // then
    var expected =
        ProductDetailDto.builder()
            .productId(productId)
            .name("test name")
            .description("test description")
            .phase(PhaseType.DEV)
            .status(ProductStatusType.RUNNING)
            .enabled(true)
            .build();
    assertEquals(expected, actual);
    verify(productService, times(1)).updateMeta(any(), any());
  }

  @Test
  @DisplayName("Get product using productId; success")
  public void getProductFromIdTest_Success() {
    // given
    var productId = UUID.randomUUID();
    var product =
        ProductDetailDto.builder()
            .productId(productId)
            .name("test name")
            .description("test description")
            .phase(PhaseType.DEV)
            .status(ProductStatusType.RUNNING)
            .enabled(true)
            .build();
    when(productService.getDetailFromId(eq(productId))).thenReturn(product);

    // when
    var actual = adminService.getProductFromId(productId);

    // then
    var expected =
        ProductDetailDto.builder()
            .productId(productId)
            .name("test name")
            .description("test description")
            .phase(PhaseType.DEV)
            .status(ProductStatusType.RUNNING)
            .enabled(true)
            .build();
    assertEquals(expected, actual);
    verify(productService, times(1)).getDetailFromId(productId);
  }

  @Test
  @DisplayName("Get product using productId; search for invalid id")
  public void getProductFromIdTest_Failure_InvalidUuid() {
    // given
    var productId = UUID.randomUUID();
    when(productService.getDetailFromId(eq(productId)))
        .thenThrow(AdminException.of("Test exception", ErrorType.ADMIN_PRODUCT_LOAD_ERROR));

    // when
    var actual = (Executable) () -> adminService.getProductFromId(productId);

    // then
    assertThrows(AdminException.class, actual);
    verify(productService, times(1)).getDetailFromId(any());
  }

  @Test
  @DisplayName("Get all products; success")
  public void getAllProducts_Success() {
    // given
    var productId1 = UUID.randomUUID();
    var productId2 = UUID.randomUUID();
    var products =
        List.of(
            ProductDetailDto.builder()
                .productId(productId1)
                .name("test name 1")
                .description("test description 1")
                .phase(PhaseType.DEV)
                .status(ProductStatusType.RUNNING)
                .enabled(true)
                .build(),
            ProductDetailDto.builder()
                .productId(productId2)
                .name("test name 2")
                .description("test description 2")
                .phase(PhaseType.PRD)
                .status(ProductStatusType.RUNNING)
                .enabled(true)
                .build());
    when(productService.getAll(Collections.emptyList())).thenReturn(products);

    // when
    var actual = adminService.getAllProducts(List.of());

    // then
    var expected =
        ProductListResultDto.builder()
            .products(
                List.of(
                    ProductDetailDto.builder()
                        .productId(productId1)
                        .name("test name 1")
                        .description("test description 1")
                        .phase(PhaseType.DEV)
                        .status(ProductStatusType.RUNNING)
                        .enabled(true)
                        .build(),
                    ProductDetailDto.builder()
                        .productId(productId2)
                        .name("test name 2")
                        .description("test description 2")
                        .phase(PhaseType.PRD)
                        .status(ProductStatusType.RUNNING)
                        .enabled(true)
                        .build()))
            .build();
    assertEquals(expected, actual);
    verify(productService, times(1)).getAll(Collections.emptyList());
  }

  @Test
  @DisplayName("Delete product; success")
  public void deleteProductTest_Success() {
    // given
    var productId = UUID.randomUUID();
    var product =
        ProductDetailDto.builder()
            .productId(productId)
            .name("test name")
            .description("test description")
            .phase(PhaseType.DEV)
            .status(ProductStatusType.RUNNING)
            .enabled(false)
            .build();
    when(productService.disable(eq(productId))).thenReturn(product);

    // when
    var actual = adminService.deleteProduct(productId);

    // then
    var expected =
        ProductDetailDto.builder()
            .productId(productId)
            .name("test name")
            .description("test description")
            .phase(PhaseType.DEV)
            .status(ProductStatusType.RUNNING)
            .enabled(false)
            .build();
    assertEquals(expected, actual);
    verify(productService, times(1)).disable(any());
  }

  @Test
  @DisplayName("Get all api keys; success")
  public void getAllApiKeysTest_Success() {
    // given
    var productId = UUID.randomUUID();
    var apiKey1 = UUID.randomUUID();
    var apiKey2 = UUID.randomUUID();
    var apiKeys =
        List.of(
            ApiKeyDetailDto.builder().apiKey(apiKey1).enabled(false).productId(productId).build(),
            ApiKeyDetailDto.builder().apiKey(apiKey2).enabled(true).productId(productId).build());
    when(productService.getApiKeys(eq(productId))).thenReturn(apiKeys);

    // when
    var actual = adminService.getAllApiKeys(productId);

    // then
    var expected =
        ApiKeyListResultDto.builder()
            .apiKeys(
                List.of(
                    ApiKeyDetailDto.builder()
                        .apiKey(apiKey1)
                        .enabled(false)
                        .productId(productId)
                        .build(),
                    ApiKeyDetailDto.builder()
                        .apiKey(apiKey2)
                        .enabled(true)
                        .productId(productId)
                        .build()))
            .build();
    assertEquals(expected, actual);
    verify(productService, times(1)).getApiKeys(any());
  }

  @Test
  @DisplayName("Validate between product id and api key; success")
  public void validateTest_Success() {
    // given
    var productId = UUID.randomUUID();
    var apiKey = UUID.randomUUID();
    when(productService.validateApiKey(eq(productId), eq(apiKey))).thenReturn(true);

    // when
    var actual = adminService.validate(productId, apiKey);

    // then
    assertTrue(actual);
    verify(productService, times(1)).validateApiKey(any(), any());
  }

  @Test
  @DisplayName("Register push application; success")
  public void registerPushApplicationTest_Success() {
    // given
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var registerPushApplication =
        RegisterPushApplicationDto.builder()
            .productId(productId)
            .name("test name")
            .description("test description")
            .phase(PhaseType.DEV)
            .build();
    var createPushApplication =
        CreateApplicationDto.builder()
            .productId(productId)
            .name("test name")
            .description("test description")
            .phase(PhaseType.DEV)
            .build();
    var pushApplication =
        PushApplicationDetailDto.builder()
            .productId(productId)
            .applicationId(applicationId)
            .name("test name")
            .description("test description")
            .enabled(true)
            .build();
    when(pushApplicationService.create(eq(createPushApplication))).thenReturn(pushApplication);

    // when
    var actual = adminService.registerPushApplication(registerPushApplication);

    // then
    var expected =
        PushApplicationDetailDto.builder()
            .productId(productId)
            .applicationId(applicationId)
            .name("test name")
            .description("test description")
            .enabled(true)
            .sectors(Set.of())
            .build();
    assertEquals(expected, actual);
    verify(pushApplicationService, times(1)).create(any());
  }

  @Test
  @DisplayName("Get push application; success")
  public void getPushApplicationTest_Success() {
    // given
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var pushApplication =
        PushApplicationDetailDto.builder()
            .productId(productId)
            .applicationId(applicationId)
            .name("test name 2")
            .description("test description 2")
            .enabled(true)
            .build();
    when(pushApplicationService.getFromId(eq(applicationId))).thenReturn(pushApplication);

    // when
    var actual = adminService.getPushApplication(applicationId);

    // then
    var expected =
        PushApplicationDetailDto.builder()
            .productId(productId)
            .applicationId(applicationId)
            .name("test name 2")
            .description("test description 2")
            .enabled(true)
            .build();
    assertEquals(expected, actual);
    verify(pushApplicationService, times(1)).getFromId(any());
  }

  @Test
  @DisplayName("Update push application meta; success")
  public void updatePushApplicationMetaTest_Success() {
    // given
    var applicationId = UUID.randomUUID();
    var updateApplication =
        UpdateApplicationMock.builder()
            .applicationId(applicationId)
            .name("test name")
            .description("test description")
            .build();
    var updateApplicationMeta =
        UpdateApplicationMetaDto.builder()
            .name("test name")
            .description("test description")
            .build();
    var pushApplication =
        PushApplicationDetailDto.builder()
            .applicationId(applicationId)
            .name("test name")
            .description("test description")
            .enabled(true)
            .build();
    when(pushApplicationService.updateMeta(eq(applicationId), eq(updateApplicationMeta)))
        .thenReturn(pushApplication);

    // when
    var actual = adminService.updatePushApplicationMeta(updateApplication);

    // then
    var expected =
        PushApplicationDetailDto.builder()
            .applicationId(applicationId)
            .name("test name")
            .description("test description")
            .enabled(true)
            .sectors(Set.of())
            .build();
    assertEquals(expected, actual);
    verify(pushApplicationService, times(1)).updateMeta(any(), any());
  }

  @Test
  @DisplayName("Delete push application; success")
  public void deletePushApplicationTest_Success() {
    // given
    var applicationId = UUID.randomUUID();
    var pushApplication =
        PushApplicationDetailDto.builder()
            .applicationId(applicationId)
            .name("test name")
            .description("test description")
            .enabled(false)
            .build();
    when(pushApplicationService.disable(eq(applicationId))).thenReturn(pushApplication);

    // when
    adminService.deletePushApplication(applicationId);

    // then
    verify(pushApplicationService, times(1)).disable(any());
  }

  @DisplayName("Update apns; success")
  public void updatePushApplicationApns_Success() {
    // given
    var applicationId = UUID.randomUUID();
    var updatePushApplicationPlatform =
        UpdatePushPlatformApplicationApnsDto.of(
            applicationId,
            "testTeamId",
            "testBundleId",
            "testSigningKeyId",
            "testSigningKeyContent",
            false);
    var pushApplication =
        PushApplicationDetailDto.builder()
            .applicationId(applicationId)
            .name("test name")
            .description("test description")
            .apnsAwsPlatformApplicationArn("testArn")
            .enabled(true)
            .build();
    when(pushApplicationService.updatePushApplicationApns(eq(applicationId), eq("testUpdateArn")))
        .thenReturn(pushApplication);

    // when
    var actual = adminService.updatePushApplicationApns(updatePushApplicationPlatform);

    // then
    var expected =
        PushApplicationDetailDto.builder()
            .applicationId(applicationId)
            .name("test name")
            .description("test description")
            .apnsAwsPlatformApplicationArn("testArn")
            .enabled(true)
            .build();
    assertEquals(expected, actual);
    verify(pushApplicationService, times(1)).updatePushApplicationApns(any(), any());
  }

  @Test
  @DisplayName("Update gcm; success")
  public void updatePushApplicationGcm_Success() {
    // given
    var applicationId = UUID.randomUUID();
    var updatePushApplicationPlatform =
        UpdatePushPlatformApplicationGcmDto.of(
            applicationId,
            "testServiceKeyJson");
    var pushApplication =
        PushApplicationDetailDto.builder()
            .applicationId(applicationId)
            .name("test name")
            .description("test description")
            .gcmAwsPlatformApplicationArn("testArn")
            .enabled(true)
            .build();
    when(pushApplicationService.getFromId(eq(applicationId))).thenReturn(pushApplication);
    when(awsPushAdminClient.isPlatformApplicationEnabled(
        eq(pushApplication),
        eq(PushPlatformType.GCM)))
        .thenReturn(false);
    when(awsPushAdminClient.createGcmPlatformApplication(
        eq(pushApplication),
        eq("testServiceKeyJson")))
        .thenReturn("testUpdateArn");
    when(pushApplicationService.updatePushApplicationGcm(eq(applicationId), eq("testUpdateArn")))
        .thenReturn(pushApplication);

    // when
    var actual = adminService.updatePushApplicationGcm(updatePushApplicationPlatform);

    // then
    var expected =
        PushApplicationDetailDto.builder()
            .applicationId(applicationId)
            .name("test name")
            .description("test description")
            .gcmAwsPlatformApplicationArn("testArn")
            .enabled(true)
            .build();
    assertEquals(expected, actual);
    verify(pushApplicationService, times(1)).updatePushApplicationGcm(any(), any());
  }

  @Test
  @DisplayName("Register kakaotalk application; success")
  public void registerKakaotalkApplicationTest_Success() {
    // given
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var registerKakaotalkApplication =
        RegisterKakaotalkApplicationDto.builder()
            .productId(productId)
            .name("test name")
            .description("test description")
            .adminPhoneNumber("01011112222")
            .categoryCode("testCategory")
            .channelId("@testChannelId")
            .build();
    var createKakaotalkApplication =
        CreateApplicationDto.builder()
            .productId(productId)
            .name("test name")
            .description("test description")
            .build();
    var kakaotalkApplication =
        KakaotalkApplicationDetailDto.builder()
            .productId(productId)
            .applicationId(applicationId)
            .name("test name")
            .description("test description")
            .enabled(true)
            .build();
    var updatedKakaotalkApplication =
        KakaotalkApplicationDetailDto.builder()
            .productId(productId)
            .applicationId(applicationId)
            .name("test name")
            .description("test description")
            .enabled(true)
            .channelSenderKey("testSenderKey")
            .build();
    when(kakaotalkApplicationService.createApplication(eq(createKakaotalkApplication)))
        .thenReturn(kakaotalkApplication);
    when(kakaotalkApplicationService.updateChannelSenderKey(
        eq(applicationId),
        eq("testSenderKey")))
        .thenReturn(updatedKakaotalkApplication);
    when(kakaotalkApplicationService.updateChannelMeta(eq(applicationId), eq("@testChannelId"), eq("01011112222"), eq("testCategoryCode")))
        .thenReturn(updatedKakaotalkApplication);
    when(nhnKtbAdminClient.getSenderProfile("@testChannelId"))
        .thenReturn(new SenderProfileResponse(null, "testSenderKey", null, null, null, null, null, null, null, null, null, null, null, null));

    // when
    var actual = adminService.registerKakaotalkApplication(registerKakaotalkApplication);

    // then
    var expected =
        KakaotalkApplicationDetailDto.builder()
            .productId(productId)
            .applicationId(applicationId)
            .name("test name")
            .description("test description")
            .enabled(true)
            .channelSenderKey("testSenderKey")
            .sectors(Set.of())
            .build();
    assertEquals(expected, actual);
    verify(kakaotalkApplicationService, times(1)).createApplication(any());
  }

  @Test
  @DisplayName("Get kakaotalk application; success")
  public void getKakaotalkApplicationTest_Success() {
    // given
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var kakaotalkApplication =
        KakaotalkApplicationDetailDto.builder()
            .productId(productId)
            .applicationId(applicationId)
            .name("test name 2")
            .description("test description 2")
            .enabled(true)
            .sectors(Set.of())
            .build();
    when(kakaotalkApplicationService.getFromId(eq(applicationId))).thenReturn(
        kakaotalkApplication);

    // when
    var actual = adminService.getKakaotalkApplication(applicationId);

    // then
    var expected =
        KakaotalkApplicationDetailDto.builder()
            .productId(productId)
            .applicationId(applicationId)
            .name("test name 2")
            .description("test description 2")
            .enabled(true)
            .sectors(Set.of())
            .build();
    verify(kakaotalkApplicationService, times(1)).getFromId(any());
    assertEquals(expected, actual);
  }

  @Test
  @DisplayName("Update kakaotalk application meta; success")
  public void updateKakaotalkApplicationMetaTest_Success() {
    // given
    var applicationId = UUID.randomUUID();
    var updateApplication =
        UpdateApplicationMock.builder()
            .applicationId(applicationId)
            .name("test name")
            .description("test description")
            .build();
    var updateApplicationMeta =
        UpdateApplicationMetaDto.builder()
            .name("test name")
            .description("test description")
            .build();
    var kakaotalkApplication =
        KakaotalkApplicationDetailDto.builder()
            .applicationId(applicationId)
            .name("test name")
            .description("test description")
            .enabled(true)
            .build();
    when(kakaotalkApplicationService.updateMeta(eq(applicationId), eq(updateApplicationMeta)))
        .thenReturn(kakaotalkApplication);

    // when
    var actual = adminService.updateKakaotalkApplicationMeta(updateApplication);

    // then
    var expected =
        KakaotalkApplicationDetailDto.builder()
            .applicationId(applicationId)
            .name("test name")
            .description("test description")
            .enabled(true)
            .sectors(Set.of())
            .build();
    assertEquals(expected, actual);
    verify(kakaotalkApplicationService, times(1)).updateMeta(any(), any());
  }

  @Test
  @DisplayName("Delete kakaotalk application; success")
  public void deleteKakaotalkApplicationTest_Success() {
    // given
    var applicationId = UUID.randomUUID();
    var kakaotalkApplication =
        KakaotalkApplicationDetailDto.builder()
            .applicationId(applicationId)
            .name("test name")
            .description("test description")
            .enabled(false)
            .build();
    when(kakaotalkApplicationService.disable(eq(applicationId))).thenReturn(kakaotalkApplication);

    // when
    adminService.deleteKakaotalkApplication(applicationId);

    // then
    verify(kakaotalkApplicationService, times(1)).disable(any());
  }

  @Test
  @DisplayName("Update kakaotalk channel meta; success")
  public void updateKakaotalkApplicationChannelMeta_Success() {
    // given
    var applicationId = UUID.randomUUID();
    var channelId = "@test-channel-id";
    var adminPhoneNumber = "010-1234-5678";
    var categoryCode = "01200040001";
    var updateKakaotalkApplicationChannel = UpdateKakaotalkApplicationChannelMetaMock.builder()
        .applicationId(applicationId)
        .channelId(channelId)
        .adminPhoneNumber(adminPhoneNumber)
        .categoryCode(categoryCode)
        .build();
    var kakaotalkApplication =
        KakaotalkApplicationDetailDto.builder()
            .applicationId(applicationId)
            .name("test name")
            .description("test description")
            .enabled(true)
            .channelId(channelId)
            .channelAdminPhoneNumber(adminPhoneNumber)
            .channelCategoryCode(categoryCode)
            .channelRegistrationStatus(KakaotalkChannelRegistrationStatus.WAITING_AUTHENTICATION)
            .build();
    var registerRequest =
        RegisterSenderProfileRequest.of(channelId, adminPhoneNumber, categoryCode);

    when(kakaotalkApplicationService.updateChannelMeta(
        eq(applicationId),
        eq(channelId),
        eq(adminPhoneNumber),
        eq(categoryCode)))
        .thenReturn(kakaotalkApplication);
    doNothing().when(nhnKtbAdminClient).registerSenderProfile(eq(registerRequest));

    // when
    var actual = adminService.updateKakaotalkApplicationChannel(updateKakaotalkApplicationChannel);

    // then
    assertThat(actual).isInstanceOf(KakaotalkApplicationDetailDto.class);
    assertThat(((KakaotalkApplicationDetailDto) actual).channelId())
        .isEqualTo(channelId);
    assertThat(((KakaotalkApplicationDetailDto) actual).channelRegistrationStatus())
        .isEqualTo(KakaotalkChannelRegistrationStatus.WAITING_AUTHENTICATION);

    verify(nhnKtbAdminClient).registerSenderProfile(eq(registerRequest));
    verify(kakaotalkApplicationService, times(1))
        .updateChannelMeta(
            eq(applicationId),
            eq(channelId),
            eq(adminPhoneNumber),
            eq(categoryCode));
  }

  @Test
  @DisplayName(value = "Authenticate kakaotalk application channel with token; success")
  public void authenticateKakaotalkApplicationChannel_Success() {
    // given
    var applicationId = UUID.randomUUID();
    var token = "123456";

    var channelId = "@test-channel-id";
    var adminPhoneNumber = "010-1234-5678";
    var categoryCode = "01200040001";
    var kakaotalkApplication =
        KakaotalkApplicationDetailDto.builder()
            .applicationId(applicationId)
            .name("test name")
            .description("test description")
            .enabled(true)
            .channelId(channelId)
            .channelAdminPhoneNumber(adminPhoneNumber)
            .channelCategoryCode(categoryCode)
            .channelRegistrationStatus(KakaotalkChannelRegistrationStatus.WAITING_AUTHENTICATION)
            .build();

    var senderKey = "0000000000000000000000000000000000000000";
    var authenticateRequest =
        AuthenticateSenderProfileRequest.of(channelId, token);
    var authenticateResponse =
        new SenderProfileResponse(
            channelId,
            senderKey,
            categoryCode,
            "YSC03",
            "정상",
            "A",
            "정상",
            "A",
            "활성화",
            "정상",
            "정상",
            false,
            false,
            false);
    var updatedKakaotalkApplication =
        KakaotalkApplicationDetailDto.builder()
            .applicationId(applicationId)
            .name("test name")
            .description("test description")
            .enabled(true)
            .channelId(channelId)
            .channelAdminPhoneNumber(adminPhoneNumber)
            .channelCategoryCode(categoryCode)
            .channelSenderKey(senderKey)
            .channelRegistrationStatus(KakaotalkChannelRegistrationStatus.APPROVED)
            .build();

    when(kakaotalkApplicationService.getFromApplicationId(eq(applicationId)))
        .thenReturn(kakaotalkApplication);
    when(nhnKtbAdminClient.authenticateChannel(eq(authenticateRequest)))
        .thenReturn(authenticateResponse);
    when(kakaotalkApplicationService.updateChannelSenderKey(eq(applicationId), eq(senderKey)))
        .thenReturn(updatedKakaotalkApplication);

    // when
    var actual = adminService.authenticateKakaotalkApplication(applicationId, token);

    // then
    assertThat(actual).isInstanceOf(KakaotalkApplicationDetailDto.class);
    assertThat(((KakaotalkApplicationDetailDto) actual).channelSenderKey())
        .isEqualTo(senderKey);
    assertThat(((KakaotalkApplicationDetailDto) actual).channelRegistrationStatus())
        .isEqualTo(KakaotalkChannelRegistrationStatus.APPROVED);

    verify(kakaotalkApplicationService).getFromApplicationId(eq(applicationId));
    verify(nhnKtbAdminClient).authenticateChannel(eq(authenticateRequest));
    verify(kakaotalkApplicationService).updateChannelSenderKey(eq(applicationId), eq(senderKey));
  }

  @Test
  @DisplayName(value = "csp billing creation; success")
  public void cspBillingCreation_Success() {
    // given
    final var productId = UUID.randomUUID();
    final var billingKey = "billingKey";

    // when
    var firstCase = adminService.createCspBillingKey(productId, billingKey);
    var secondCase = adminService.createCspBillingKey(productId, null);

    assertThat(firstCase).isEqualTo(productId + ":" + billingKey);
    assertThat(secondCase).isEqualTo(productId.toString());
  }

  @Test
  @DisplayName(value = "valiadate billing key over 1 month; failed")
  public void validateBillingKey_Failed() {
    // given
    final var productId = UUID.randomUUID();
    final var billingKey = "billingKey";
    final var entity = BillingKeyDetailDto.builder()
        .id(UUID.randomUUID())
        .productId(productId)
        .description("description")
        .deleted(true)
        .createdAt(ZonedDateTime.now())
        .createdBy("system")
        .deletedAt(ZonedDateTime.now().minusMonths(2))
        .deletedBy("system")
        .build();

    // when
    when(billingKeyService.getBillingKey(productId, billingKey)).thenReturn(entity);

    // then

    assertThatThrownBy(() -> adminService.validateBillingKey(productId, billingKey))
        .isInstanceOf(AdminException.class);
  }

  @Test
  @DisplayName("Check for payer credentials in AWS Secrets Manager")
  void registerSmsApplication_invalid_cspPayer() {
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var registerSmsApplicationDto = RegisterSmsApplicationDto.builder()
        .productId(productId)
        .smsTargetType(SmsTargetType.AWS)
        .vendorPayer(VENDOR_PAYER)
        .build();
    final var application = SmsApplicationDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .smsTargetType(SmsTargetType.AWS)
        .vendorPayer(VENDOR_PAYER)
        .build();

    when(smsApplicationService.create(any(), any(), any(), any(), any(), any())).thenReturn(application);
    when(awsSmsAdminClient.isConfigurationSetCreated(any())).thenReturn(false);
    doThrow(AwsException.of(ErrorType.VENDOR_PAYER_NOT_FOUND_ERROR)).when(awsSmsAdminClient).createConfigurationSet(any());

    var exception = Assertions.assertThrows(AwsException.class, () -> adminService.registerSmsApplication(registerSmsApplicationDto));

    // then
    Assertions.assertEquals(ErrorType.VENDOR_PAYER_NOT_FOUND_ERROR, exception.getErrorType());
  }

  @Nested
  @DisplayName("Email Application Management tests")
  class EmailApplicationTests {

    @Test
    @DisplayName("Get email application; success")
    public void getEmailApplication_Success() {
      // given
      var productId = UUID.randomUUID();
      var applicationId = UUID.randomUUID();
      var emailApplication = EmailApplicationDetailDto.builder()
          .productId(productId)
          .applicationId(applicationId)
          .name("test name")
          .description("test description")
          .enabled(true)
          .build();
      when(emailApplicationService.getFromId(eq(applicationId))).thenReturn(emailApplication);

      // when
      var actual = adminService.getEmailApplication(applicationId);

      // then
      var expected = EmailApplicationDetailDto.builder()
          .productId(productId)
          .applicationId(applicationId)
          .name("test name")
          .description("test description")
          .enabled(true)
          .build();
      assertEquals(expected, actual);
      verify(emailApplicationService, times(1)).getFromId(any());
    }

    @Test
    @DisplayName("Get email security attributes; success")
    public void getEmailSecurityAttributes_Success() {
      // given
      var arn = "arn:aws:ses:us-east-1:123456789012:identity/example.com";
      var emailSecurityAttributes = EmailSecurityDnsAttributesDetailDto.builder()
          .dkimReady(true)
          .dkimPublicKey("MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQC...")
          .dkimSelector("dev-hmg-notification")
          .spfReady(true)
          .spfDomain("example.com")
          .spfMxValue("10 mail.example.com")
          .spfTxtValue("v=spf1 include:_spf.example.com ~all")
          .dmarcDomain("_dmarc.example.com")
          .dmarcValue("v=DMARC1; p=quarantine; rua=mailto:dmarc@example.com")
          .build();

      when(awsEmailAdminClient.getSecurityDnsAttributes(eq(arn)))
          .thenReturn(emailSecurityAttributes);

      // when
      var actual = adminService.getEmailSecurityAttributes(arn);

      // then
      assertThat(actual).isNotNull();
      assertEquals(emailSecurityAttributes, actual);

      verify(awsEmailAdminClient).getSecurityDnsAttributes(eq(arn));
    }

    @Test
    @DisplayName("Get email security attributes; missing ARN failure")
    public void getEmailSecurityAttributes_Failure_MissingArn() {
      // given
      var invalidArn = ""; // Empty ARN

      when(awsEmailAdminClient.getSecurityDnsAttributes(eq(invalidArn)))
          .thenThrow(AwsException.of("ARN is not given correctly", ErrorType.AWS_SES_REQUEST_BUILD_ERROR));

      // then
      assertThrows(
          AwsException.class,
          () -> adminService.getEmailSecurityAttributes(invalidArn));
    }

    @Test
    @DisplayName("Delete email application; success")
    public void deleteEmailApplication_Success() {
      // given
      var applicationId = UUID.randomUUID();
      var emailApplication = com.hmg.notification.base.domain.admin.applications.email.model.dto.EmailApplicationDetailDto.builder()
          .applicationId(applicationId)
          .name("test name")
          .description("test description")
          .enabled(false)
          .build();
      when(emailApplicationService.disable(eq(applicationId))).thenReturn(emailApplication);

      // when
      adminService.deleteEmailApplication(applicationId);

      // then
      verify(emailApplicationService, times(1)).disable(any());
    }

  }
}
