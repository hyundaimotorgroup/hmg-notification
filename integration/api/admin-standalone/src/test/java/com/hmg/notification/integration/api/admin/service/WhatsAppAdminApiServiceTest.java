package com.hmg.notification.integration.api.admin.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateCategory;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateLanguage;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.InfobipException;
import com.hmg.notification.base.domain.admin.applications.whatsapp.WhatsAppApplicationService;
import com.hmg.notification.base.domain.admin.applications.whatsapp.model.dto.WhatsAppApplicationDetailDto;
import com.hmg.notification.base.domain.admin.payer.VendorPayerService;
import com.hmg.notification.base.domain.admin.payer.model.dto.VendorPayerDetailDto;
import com.hmg.notification.base.domain.admin.product.ProductService;
import com.hmg.notification.base.domain.admin.product.model.dto.ApiKeyDetailDto;
import com.hmg.notification.base.domain.admin.resource.sector.ResourceSectorService;
import com.hmg.notification.base.domain.whatsapp.record.WhatsAppRecordService;
import com.hmg.notification.base.domain.whatsapp.setting.webhook.WhatsAppClient;
import com.hmg.notification.base.domain.whatsapp.setting.webhook.WhatsAppWebhookService;
import com.hmg.notification.base.domain.whatsapp.template.WhatsAppTemplateService;
import com.hmg.notification.base.domain.whatsapp.template.model.dto.CreateWhatsAppTemplateDto;
import com.hmg.notification.base.domain.whatsapp.template.model.dto.SearchWhatsAppTemplateDto;
import com.hmg.notification.base.domain.whatsapp.template.model.dto.WhatsAppTemplateDto;
import com.hmg.notification.base.domain.whatsapp.template.model.dto.WhatsAppTemplateEntryDto;
import com.hmg.notification.integration.api.admin.model.communication.applications.ApplicationResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.whatsapp.WhatsAppApplicationResponse;
import com.hmg.notification.modules.csp.infobip.InfobipApiFactory;
import com.hmg.notification.modules.csp.infobip.model.WhatsAppTemplateBody;
import com.hmg.notification.modules.csp.infobip.model.WhatsAppTemplateButton;
import com.hmg.notification.modules.csp.infobip.model.WhatsAppTemplateFooter;
import com.hmg.notification.modules.csp.infobip.model.WhatsAppTemplateStructure;
import com.infobip.ApiException;
import com.infobip.api.WhatsAppApi;
import com.infobip.api.WhatsAppApi.CreateWhatsAppTemplateRequest;
import com.infobip.model.WhatsAppAuthenticationTemplatePublicApiRequest;
import com.infobip.model.WhatsAppDefaultMarketingTemplateApiResponse;
import com.infobip.model.WhatsAppLanguage;
import com.infobip.model.WhatsAppStatus;
import com.infobip.model.WhatsAppTemplatePublicApiRequest;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.apache.commons.lang3.stream.Streams;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageRequest;

class WhatsAppAdminApiServiceTest {

    private final ProductService productService;
    private final VendorPayerService vendorPayerService;
    private final ResourceSectorService resourceSectorService;
    private final WhatsAppApplicationService whatsAppApplicationService;
    private final WhatsAppTemplateService whatsAppTemplateService;
    private final WhatsAppRecordService whatsAppRecordService;
    private final InfobipApiFactory infobipApiFactory;
    private final WhatsAppApi whatsAppApi;
    private final WhatsAppWebhookService whatsAppWebhookService;
    private final WhatsAppClient whatsAppClient;

    private final WhatsAppAdminApiService adminApiService;

    private static final UUID PRODUCT_ID = UUID.randomUUID();
    private static final UUID APPLICATION_ID = UUID.randomUUID();
    private static final UUID TEMPLATE_ID = UUID.randomUUID();
    private static final String SENDER = "sender";
    private static final String NAME = "name";
    private static final String VENDOR_TEMPLATE_ID = "12345";
    private static final Long BUSINESS_ACCOUNT_ID = 12345L;
    private static final VendorPayerDetailDto VENDOR_PAYER = new VendorPayerDetailDto(
        0L,
        "Infobip EU Payer",
        VendorType.INFOBIP,
        List.of(NotificationType.WHATSAPP),
        "12345",
        List.of(ApplicationRegion.EU),
        List.of(VendorRegion.GLOBAL));

    public WhatsAppAdminApiServiceTest() {
        this.productService = mock(ProductService.class);
        this.vendorPayerService = mock(VendorPayerService.class);
        this.resourceSectorService = mock(ResourceSectorService.class);
        this.whatsAppApplicationService = mock(WhatsAppApplicationService.class);
        this.whatsAppTemplateService = mock(WhatsAppTemplateService.class);
        this.whatsAppRecordService = mock(WhatsAppRecordService.class);
        this.infobipApiFactory = mock(InfobipApiFactory.class);
        this.whatsAppApi = mock(WhatsAppApi.class);
        this.whatsAppWebhookService = mock(WhatsAppWebhookService.class);
        this.whatsAppClient = mock(WhatsAppClient.class);

        this.adminApiService =
            new WhatsAppAdminApiService(
                productService,
                vendorPayerService,
                resourceSectorService,
                whatsAppApplicationService,
                whatsAppTemplateService,
                whatsAppRecordService,
                infobipApiFactory,
                whatsAppWebhookService,
                whatsAppClient);

        when(infobipApiFactory.getWhatsappClient(VENDOR_PAYER.vendorId())).thenReturn(whatsAppApi);
    }

    @Test
    @DisplayName("Register WhatsApp application; success")
    void registerWhatsAppApplicationTest_Success() {
        // given
        var productId = UUID.randomUUID();
        var applicationId = UUID.randomUUID();
        var name = "test name";
        var description = "test description";
        var region = ApplicationRegion.EU;
        var vendorRegion = VendorRegion.GLOBAL;
        var sectors = PredefinedSector.PRIVILEGED_SECTORS;
        var apiKey = UUID.randomUUID();

        var whatsAppApplication =
            WhatsAppApplicationDetailDto.builder()
                .productId(productId)
                .applicationId(applicationId)
                .name(name)
                .description(description)
                .vendorPayer(VENDOR_PAYER)
                .enabled(true)
                .sender(SENDER)
                .build();
        when(whatsAppApplicationService.create(any(), eq(BUSINESS_ACCOUNT_ID), eq(SENDER)))
            .thenReturn(whatsAppApplication);
        when(productService.addApiKey(productId, applicationId)).thenReturn(apiKey);
        when(vendorPayerService.getById(any())).thenReturn(VENDOR_PAYER);

        // when
        var actual = adminApiService.registerWhatsAppApplication(productId.toString(), 0L, region.toString(), vendorRegion.toString(), name, description, BUSINESS_ACCOUNT_ID, SENDER, sectors);

        // then
        var expected =
            ApplicationResponse.builder()
                .productId(productId.toString())
                .applicationId(applicationId.toString())
                .name(name)
                .description(description)
                .vendorPayer(CommunicationUtils.toResponse(VENDOR_PAYER))
                .build();
        assertEquals(expected, actual);
        verify(whatsAppApplicationService, times(1)).create(any(), eq(BUSINESS_ACCOUNT_ID), eq(SENDER));
        verify(productService, times(1)).addApiKey(productId, applicationId);
        verify(productService, times(1)).updateApiKeyState(productId, apiKey, true);
    }

    @Test
    @DisplayName("Get WhatsApp application; success")
    void getWhatsAppApplicationTest_Success() {
        // given
        var productId = UUID.randomUUID();
        var applicationId = UUID.randomUUID();
        var sender = "sender";
        var name = "test name";
        var description = "test description";
        var sectors = PredefinedSector.PRIVILEGED_SECTORS;
        var apiKeys = List.of(ApiKeyDetailDto.builder().apiKey(UUID.randomUUID()).build());
        var whatsAppApplication =
            WhatsAppApplicationDetailDto.builder()
                .productId(productId)
                .applicationId(applicationId)
                .sender(sender)
                .name(name)
                .description(description)
                .enabled(true)
                .sectors(Set.of())
                .vendorPayer(VENDOR_PAYER)
                .build();
        when(whatsAppApplicationService.getFromId(eq(applicationId))).thenReturn(
            whatsAppApplication);
        when(productService.getAllApiKeysFromApplicationId(applicationId)).thenReturn(apiKeys);

        // when
        var actual = adminApiService.getWhatsAppApplication(applicationId, sectors);

        // then
        var expected =
            WhatsAppApplicationResponse.builder()
                .productId(productId.toString())
                .applicationId(applicationId.toString())
                .name(name)
                .description(description)
                .sender(sender)
                .apiKeys(Streams.of(apiKeys).map(CommunicationUtils::toResponse).toList())
                .vendorPayer(CommunicationUtils.toResponse(VENDOR_PAYER))
                .build();
        verify(whatsAppApplicationService, times(1)).getFromId(any());
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Update WhatsApp application meta; success")
    void updateWhatsAppApplicationMetaTest_Success() {
        // given
        var productId = UUID.randomUUID();
        var applicationId = UUID.randomUUID();
        var name = "test name";
        var description = "test description";
        var region = ApplicationRegion.EU;
        var sectors = PredefinedSector.PRIVILEGED_SECTORS;
        var whatsAppApplication =
            WhatsAppApplicationDetailDto.builder()
                .productId(productId)
                .applicationId(applicationId)
                .name("test name")
                .description("test description")
                .enabled(true)
                .vendorPayer(VENDOR_PAYER)
                .build();
        when(whatsAppApplicationService.updateMeta(eq(applicationId), any()))
            .thenReturn(whatsAppApplication);
        when(vendorPayerService.getById(any())).thenReturn(VENDOR_PAYER);

        // when
        var actual = adminApiService.updateWhatsAppApplication(applicationId.toString(), name, description, region.toString(), sectors);

        // then
        var expected =
            ApplicationResponse.builder()
                .productId(productId.toString())
                .applicationId(applicationId.toString())
                .name(name)
                .description(description)
                .vendorPayer(CommunicationUtils.toResponse(VENDOR_PAYER))
                .build();
        assertEquals(expected, actual);
        verify(whatsAppApplicationService, times(1)).updateMeta(any(), any());
    }

    @Test
    @DisplayName("Delete WhatsApp application; success")
    void deleteWhatsAppApplicationTest_Success() {
        // given
        var applicationId = UUID.randomUUID();
        var whatsAppApplication =
            WhatsAppApplicationDetailDto.builder()
                .applicationId(applicationId)
                .name("test name")
                .description("test description")
                .enabled(false)
                .build();
        when(whatsAppApplicationService.disable(eq(applicationId))).thenReturn(whatsAppApplication);

        // when
        adminApiService.deleteWhatsAppApplication(applicationId.toString());

        // then
        verify(whatsAppApplicationService, times(1)).disable(any());
    }

    @Test
    @DisplayName("Register WhatsApp template; success")
    void registerWhatsAppTemplate_Success() throws ApiException {
        final var application = WhatsAppApplicationDetailDto.builder()
            .sender(SENDER)
            .vendorPayer(VENDOR_PAYER)
            .build();
        final var structure = WhatsAppTemplateStructure.builder()
            .body(WhatsAppTemplateBody.builder()
                .text("{1}")
                .examples(List.of("1"))
                .build())
            .build();

        final var createWhatsAppTemplateDto = CreateWhatsAppTemplateDto.builder()
            .name("name")
            .category(WhatsAppTemplateCategory.MARKETING)
            .language(WhatsAppTemplateLanguage.KO)
            .structure(structure)
            .description("description")
            .build();
        final var createWhatsAppTemplateRequest = mock(CreateWhatsAppTemplateRequest.class);
        final var response = new WhatsAppDefaultMarketingTemplateApiResponse()
            .id(VENDOR_TEMPLATE_ID)
            .businessAccountId(BUSINESS_ACCOUNT_ID)
            .status(WhatsAppStatus.PENDING);
        final var whatsAppTemplateEntryDto = WhatsAppTemplateEntryDto.builder()
            .id(TEMPLATE_ID)
            .build();
        final var whatsAppTemplateDto = WhatsAppTemplateDto.builder()
            .entryId(TEMPLATE_ID)
            .build();

        when(whatsAppApplicationService.getFromId(APPLICATION_ID)).thenReturn(application);
        when(whatsAppTemplateService.createTemplateEntity(PRODUCT_ID, APPLICATION_ID, SENDER, response.getBusinessAccountId(), createWhatsAppTemplateDto))
            .thenReturn(whatsAppTemplateEntryDto);
        when(whatsAppApi.createWhatsAppTemplate(eq(SENDER), any())).thenReturn(createWhatsAppTemplateRequest);
        when(createWhatsAppTemplateRequest.execute()).thenReturn(response);
        when(whatsAppTemplateService.createTemplateEntity(PRODUCT_ID, APPLICATION_ID, SENDER, response.getBusinessAccountId(), createWhatsAppTemplateDto)).thenReturn(whatsAppTemplateEntryDto);
        when(whatsAppTemplateService.createTemplatePayloadEntity(whatsAppTemplateEntryDto, response.getId(), response.getStatus().name(), createWhatsAppTemplateDto)).thenReturn(whatsAppTemplateDto);
        when(resourceSectorService.replaceAll(any(), any())).thenReturn(List.of());

        adminApiService.registerWhatsAppTemplate(PRODUCT_ID, APPLICATION_ID, createWhatsAppTemplateDto, PredefinedSector.PRIVILEGED_SECTORS);

        verify(whatsAppTemplateService, times(1)).createTemplateEntity(PRODUCT_ID, APPLICATION_ID, SENDER, response.getBusinessAccountId(), createWhatsAppTemplateDto);
        verify(whatsAppTemplateService, times(1)).createTemplatePayloadEntity(whatsAppTemplateEntryDto, response.getId(), response.getStatus().name(), createWhatsAppTemplateDto);
    }

    @Test
    @DisplayName("Register WhatsApp template; failure")
    void registerWhatsAppTemplate_infobip_Failure() throws ApiException {
        final var application = WhatsAppApplicationDetailDto.builder()
            .sender(SENDER)
            .vendorPayer(VENDOR_PAYER)
            .build();
        final var structure = WhatsAppTemplateStructure.builder()
            .body(WhatsAppTemplateBody.builder()
                .text("{1}")
                .examples(List.of("1"))
                .build())
            .build();

        final var createWhatsAppTemplateDto = CreateWhatsAppTemplateDto.builder()
            .name("name")
            .category(WhatsAppTemplateCategory.MARKETING)
            .language(WhatsAppTemplateLanguage.KO)
            .structure(structure)
            .description("description")
            .build();
        final var createWhatsAppTemplateRequest = mock(CreateWhatsAppTemplateRequest.class);

        when(whatsAppApplicationService.getFromId(APPLICATION_ID)).thenReturn(WhatsAppApplicationDetailDto.builder()
            .sender(SENDER)
            .vendorPayer(VENDOR_PAYER)
            .build());
        when(whatsAppApi.createWhatsAppTemplate(eq(SENDER), any())).thenReturn(createWhatsAppTemplateRequest);
        when(createWhatsAppTemplateRequest.execute()).thenThrow(
            InfobipException.of(String.format(ErrorType.WHATSAPP_COMMON_VENDOR_FAILED.getMessage(), "failed"), ErrorType.WHATSAPP_COMMON_VENDOR_FAILED));

        var exception = Assertions.assertThrows(InfobipException.class,
            () -> adminApiService.registerWhatsAppTemplate(PRODUCT_ID, APPLICATION_ID, createWhatsAppTemplateDto, PredefinedSector.PRIVILEGED_SECTORS));

        verify(whatsAppTemplateService, times(0)).createTemplateEntity(any(), any(), any(), any(), any());
        verify(whatsAppTemplateService, times(0)).createTemplatePayloadEntity(any(), any(), any(), any());

        assertEquals(ErrorType.WHATSAPP_COMMON_VENDOR_FAILED, exception.getErrorType());
    }

    @Test
    @DisplayName("Register WhatsApp Authentication template; success - structure must not be null")
    void registerWhatsAppTemplate_Authentication_Success() throws ApiException {
        // given
        final var application = WhatsAppApplicationDetailDto.builder()
            .sender(SENDER)
            .vendorPayer(VENDOR_PAYER)
            .build();
        final var structure = WhatsAppTemplateStructure.builder()
            .body(WhatsAppTemplateBody.builder()
                .addSecurityRecommendation(true)
                .build())
            .footer(WhatsAppTemplateFooter.builder()
                .codeExpirationMinutes(15)
                .build())
            .buttons(List.of(WhatsAppTemplateButton.builder()
                .otpType("COPY_CODE")
                .text("Copy Code test")
                .build()))
            .build();
        final var createWhatsAppTemplateDto = CreateWhatsAppTemplateDto.builder()
            .name("auth_test_123")
            .category(WhatsAppTemplateCategory.AUTHENTICATION)
            .language(WhatsAppTemplateLanguage.EN)
            .structure(structure)
            .build();
        final var createWhatsAppTemplateRequest = mock(CreateWhatsAppTemplateRequest.class);
        final var response = new WhatsAppDefaultMarketingTemplateApiResponse()
            .id(VENDOR_TEMPLATE_ID)
            .businessAccountId(BUSINESS_ACCOUNT_ID)
            .status(WhatsAppStatus.PENDING);
        final var whatsAppTemplateEntryDto = WhatsAppTemplateEntryDto.builder()
            .id(TEMPLATE_ID)
            .build();
        final var whatsAppTemplateDto = WhatsAppTemplateDto.builder()
            .entryId(TEMPLATE_ID)
            .build();

        when(whatsAppApplicationService.getFromId(APPLICATION_ID)).thenReturn(application);
        when(whatsAppApi.createWhatsAppTemplate(eq(SENDER), any())).thenReturn(createWhatsAppTemplateRequest);
        when(createWhatsAppTemplateRequest.execute()).thenReturn(response);
        when(whatsAppTemplateService.createTemplateEntity(PRODUCT_ID, APPLICATION_ID, SENDER, response.getBusinessAccountId(), createWhatsAppTemplateDto)).thenReturn(whatsAppTemplateEntryDto);
        when(whatsAppTemplateService.createTemplatePayloadEntity(whatsAppTemplateEntryDto, response.getId(), response.getStatus().name(), createWhatsAppTemplateDto)).thenReturn(whatsAppTemplateDto);
        when(resourceSectorService.replaceAll(any(), any())).thenReturn(List.of());
        when(vendorPayerService.getById(any())).thenReturn(VENDOR_PAYER);

        // when
        adminApiService.registerWhatsAppTemplate(PRODUCT_ID, APPLICATION_ID, createWhatsAppTemplateDto, Set.of());

        // then: structure must not be null — regression test for fluent chain type-loss bug
        var captor = ArgumentCaptor.forClass(WhatsAppTemplatePublicApiRequest.class);
        verify(whatsAppApi).createWhatsAppTemplate(eq(SENDER), captor.capture());
        var capturedRequest = (WhatsAppAuthenticationTemplatePublicApiRequest) captor.getValue();
        assertNotNull(capturedRequest.getStructure());
        // language must be sent as lowercase code ("en"), not enum name ("EN")
        assertEquals(WhatsAppLanguage.fromValue("en"), capturedRequest.getLanguage());
    }

    @Test
    @DisplayName("Register WhatsApp Marketing template; language code sent as lowercase to Infobip")
    void registerWhatsAppTemplate_languageSentAsLowercaseCode() throws ApiException {
        // given
        final var application = WhatsAppApplicationDetailDto.builder()
            .sender(SENDER)
            .vendorPayer(VENDOR_PAYER)
            .build();
        final var structure = WhatsAppTemplateStructure.builder()
            .body(WhatsAppTemplateBody.builder()
                .text("{1}")
                .examples(List.of("1"))
                .build())
            .build();
        final var createWhatsAppTemplateDto = CreateWhatsAppTemplateDto.builder()
            .name("name")
            .category(WhatsAppTemplateCategory.MARKETING)
            .language(WhatsAppTemplateLanguage.EN)
            .structure(structure)
            .description("description")
            .build();
        final var createWhatsAppTemplateRequest = mock(CreateWhatsAppTemplateRequest.class);
        final var response = new WhatsAppDefaultMarketingTemplateApiResponse()
            .id(VENDOR_TEMPLATE_ID)
            .businessAccountId(BUSINESS_ACCOUNT_ID)
            .status(WhatsAppStatus.PENDING);
        final var whatsAppTemplateEntryDto = WhatsAppTemplateEntryDto.builder()
            .id(TEMPLATE_ID)
            .build();
        final var whatsAppTemplateDto = WhatsAppTemplateDto.builder()
            .entryId(TEMPLATE_ID)
            .build();

        when(whatsAppApplicationService.getFromId(APPLICATION_ID)).thenReturn(application);
        when(whatsAppApi.createWhatsAppTemplate(eq(SENDER), any())).thenReturn(createWhatsAppTemplateRequest);
        when(createWhatsAppTemplateRequest.execute()).thenReturn(response);
        when(whatsAppTemplateService.createTemplateEntity(PRODUCT_ID, APPLICATION_ID, SENDER, response.getBusinessAccountId(), createWhatsAppTemplateDto)).thenReturn(whatsAppTemplateEntryDto);
        when(whatsAppTemplateService.createTemplatePayloadEntity(whatsAppTemplateEntryDto, response.getId(), response.getStatus().name(), createWhatsAppTemplateDto)).thenReturn(whatsAppTemplateDto);
        when(resourceSectorService.replaceAll(any(), any())).thenReturn(List.of());

        // when
        adminApiService.registerWhatsAppTemplate(PRODUCT_ID, APPLICATION_ID, createWhatsAppTemplateDto, PredefinedSector.PRIVILEGED_SECTORS);

        // then: language must be sent as lowercase code ("en"), not enum name ("EN")
        var captor = ArgumentCaptor.forClass(WhatsAppTemplatePublicApiRequest.class);
        verify(whatsAppApi).createWhatsAppTemplate(eq(SENDER), captor.capture());
        assertEquals(WhatsAppLanguage.fromValue("en"), captor.getValue().getLanguage());
    }

    @Test
    @DisplayName("Get WhatsApp template list; success with templates")
    void getWhatsAppTemplateListTest_Success() {
        // given
        var productId = UUID.randomUUID();
        final var searchRequest = SearchWhatsAppTemplateDto.builder()
            .businessAccountId(String.valueOf(BUSINESS_ACCOUNT_ID))
            .sender(SENDER)
            .name(NAME)
            .status("APPROVED")
            .sectors(Set.of("sector1"))
            .page(0)
            .size(10)
            .build();

        var templateDto1 = WhatsAppTemplateDto.builder()
            .productId(productId)
            .entryId(TEMPLATE_ID)
            .vendorTemplateId(VENDOR_TEMPLATE_ID)
            .sender(SENDER)
            .businessAccountId(BUSINESS_ACCOUNT_ID)
            .name("template1")
            .category(WhatsAppTemplateCategory.MARKETING)
            .language(WhatsAppTemplateLanguage.KO)
            .description("test template")
            .status(searchRequest.status())
            .build();

        var templateSlice = new org.springframework.data.domain.SliceImpl<>(
            List.of(templateDto1),
            PageRequest.of(searchRequest.page(), searchRequest.size()),
            false
        );

        when(whatsAppTemplateService.getTemplateList(productId, searchRequest))
            .thenReturn(templateSlice);

        // when
        var actual = adminApiService.getWhatsAppTemplateList(productId, searchRequest);

        // then
        Assertions.assertNotNull(actual);
        Assertions.assertEquals(1, actual.templates().size());
        assertEquals(false, actual.hasNext());
        assertEquals(false, actual.hasPrevious());
        var response = actual.templates().getFirst();
        assertEquals(productId, response.productId());
        assertEquals(TEMPLATE_ID, response.templateId());
        assertEquals("template1", response.name());
        verify(whatsAppTemplateService, times(1)).getTemplateList(productId, searchRequest);
    }

    @Test
    @DisplayName("Get WhatsApp sender list; success with single application")
    void getWhatsAppSenderListTest_Success_SingleApplication() {
        // given
        var productId = UUID.randomUUID();
        var applicationId = UUID.randomUUID();
        var name = "test sender";
        var description = "test description";
        var region = ApplicationRegion.EU;
        var vendorRegion = VendorRegion.GLOBAL;
        var sectors = Set.of("sector1", "sector2");

        var whatsAppApplication = WhatsAppApplicationDetailDto.builder()
            .productId(productId)
            .applicationId(applicationId)
            .name(name)
            .description(description)
            .sender(SENDER)
            .businessAccountId(BUSINESS_ACCOUNT_ID)
            .applicationRegion(region)
            .vendorRegion(vendorRegion)
            .vendorPayer(VENDOR_PAYER)
            .enabled(true)
            .build();

        when(whatsAppApplicationService.getFromProductId(productId, BUSINESS_ACCOUNT_ID.toString(), region))
            .thenReturn(List.of(whatsAppApplication));

        // when
        var actual = adminApiService.getWhatsAppSenderList(productId, BUSINESS_ACCOUNT_ID.toString(), region, sectors);

        // then
        Assertions.assertEquals(1, actual.size());
        var response = actual.getFirst();
        assertEquals(productId.toString(), response.productId());
        assertEquals(applicationId.toString(), response.applicationId());
        assertEquals(name, response.name());
        assertEquals(description, response.description());
        assertEquals(SENDER, response.senderNumber());
        assertEquals(BUSINESS_ACCOUNT_ID, response.businessAccountId());
        assertEquals(region, response.region());
        verify(whatsAppApplicationService, times(1)).getFromProductId(productId, BUSINESS_ACCOUNT_ID.toString(), region);
    }

}
