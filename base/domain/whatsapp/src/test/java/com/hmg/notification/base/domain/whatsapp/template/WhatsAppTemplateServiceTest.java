package com.hmg.notification.base.domain.whatsapp.template;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateCategory;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateLanguage;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateUpdateEventType;
import com.hmg.notification.base.domain.whatsapp.template.model.dto.CreateWhatsAppTemplateDto;
import com.hmg.notification.base.domain.whatsapp.template.model.dto.SearchWhatsAppTemplateDto;
import com.hmg.notification.base.domain.whatsapp.template.model.dto.UpdateWhatsAppTemplateDto;
import com.hmg.notification.base.domain.whatsapp.template.model.dto.UpdateWhatsAppTemplateStatusDto;
import com.hmg.notification.base.domain.whatsapp.template.model.dto.WhatsAppTemplateEntryDto;
import com.hmg.notification.base.domain.whatsapp.template.model.entity.WhatsAppTemplateEntryEntity;
import com.hmg.notification.base.domain.whatsapp.template.model.entity.WhatsAppTemplatePayloadEntity;
import com.hmg.notification.base.domain.whatsapp.template.model.entity.WhatsAppTemplatePayloadEntity.TemplateUniqueKey;
import com.hmg.notification.base.domain.whatsapp.template.model.entity.WhatsAppTemplatePayloadWithEntryEntity;
import com.infobip.model.WhatsAppStatus;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.SliceImpl;

class WhatsAppTemplateServiceTest {

    private final WhatsAppTemplateEntryRepository whatsAppTemplateEntryRepository;
    private final WhatsAppTemplatePayloadRepository whatsAppTemplatePayloadRepository;
    private final WhatsAppTemplateService whatsAppTemplateService;

    private static final UUID PRODUCT_ID = UUID.randomUUID();
    private static final UUID APPLICATION_ID = UUID.randomUUID();
    private static final UUID TEMPLATE_ID = UUID.randomUUID();
    private static final String SENDER = "sender";
    private static final String NAME = "name";
    private static final String VENDOR_TEMPLATE_ID = "12345";
    private static final Long BUSINESS_ACCOUNT_ID = 12345L;
    private static final String STATUS = WhatsAppStatus.PENDING.name();

    public WhatsAppTemplateServiceTest() {
        this.whatsAppTemplateEntryRepository = mock(WhatsAppTemplateEntryRepository.class);
        this.whatsAppTemplatePayloadRepository = mock(WhatsAppTemplatePayloadRepository.class);

        this.whatsAppTemplateService = new WhatsAppTemplateService(whatsAppTemplateEntryRepository, whatsAppTemplatePayloadRepository);
    }

    @Test
    @DisplayName("Create WhatsApp template entity; success")
    void createTemplateEntity_Success() {
        final var createWhatsAppTemplateDto = CreateWhatsAppTemplateDto.builder()
            .name("name")
            .category(WhatsAppTemplateCategory.MARKETING)
            .language(WhatsAppTemplateLanguage.KO)
            .description("description")
            .build();

        // when
        var whatsAppTemplateDto = whatsAppTemplateService.createTemplateEntity(PRODUCT_ID, APPLICATION_ID, SENDER, BUSINESS_ACCOUNT_ID, createWhatsAppTemplateDto);

        verify(whatsAppTemplateEntryRepository, times(1)).save(any());

        Assertions.assertNotNull(whatsAppTemplateDto);
        Assertions.assertEquals(PRODUCT_ID, whatsAppTemplateDto.productId());
        Assertions.assertEquals(SENDER, whatsAppTemplateDto.sender());
        Assertions.assertEquals(createWhatsAppTemplateDto.name(), whatsAppTemplateDto.name());
        Assertions.assertEquals(createWhatsAppTemplateDto.category(), whatsAppTemplateDto.category());
    }

    @Test
    @DisplayName("Create WhatsApp template payload; success")
    void createTemplatePayloadEntity_Success() {
        final var whatsAppTemplateEntryDto = WhatsAppTemplateEntryDto.builder()
            .id(TEMPLATE_ID)
            .productId(PRODUCT_ID)
            .applicationId(APPLICATION_ID)
            .name("name")
            .sender(SENDER)
            .category(WhatsAppTemplateCategory.MARKETING)
            .businessAccountId(BUSINESS_ACCOUNT_ID)
            .build();

        final var createWhatsAppTemplateDto = CreateWhatsAppTemplateDto.builder()
            .name("name")
            .category(WhatsAppTemplateCategory.MARKETING)
            .language(WhatsAppTemplateLanguage.KO)
            .description("description")
            .build();

        final var whatsAppTemplatePayloadEntity = WhatsAppTemplatePayloadEntity.builder()
            .productId(whatsAppTemplateEntryDto.productId())
            .uniqueKey(WhatsAppTemplatePayloadEntity.TemplateUniqueKey.builder()
                .id(whatsAppTemplateEntryDto.id())
                .language(createWhatsAppTemplateDto.language().code())
                .build()
            )
            .vendorTemplateId(VENDOR_TEMPLATE_ID)
            .sender(whatsAppTemplateEntryDto.sender())
            .name(whatsAppTemplateEntryDto.name())
            .category(whatsAppTemplateEntryDto.category())
            .description("description")
            .status(STATUS)
            .build();

        // when
        when(whatsAppTemplatePayloadRepository.save(any())).thenReturn(whatsAppTemplatePayloadEntity);

        var whatsAppTemplateDto = whatsAppTemplateService.createTemplatePayloadEntity(whatsAppTemplateEntryDto, VENDOR_TEMPLATE_ID, STATUS, createWhatsAppTemplateDto);

        verify(whatsAppTemplatePayloadRepository, times(1)).save(any());

        Assertions.assertNotNull(whatsAppTemplateDto);
        Assertions.assertEquals(PRODUCT_ID, whatsAppTemplateDto.productId());
        Assertions.assertEquals(whatsAppTemplateEntryDto.id(), whatsAppTemplateDto.entryId());
        Assertions.assertEquals(whatsAppTemplateEntryDto.sender(), whatsAppTemplateDto.sender());
        Assertions.assertEquals(createWhatsAppTemplateDto.name(), whatsAppTemplateDto.name());
        Assertions.assertEquals(SENDER, whatsAppTemplateDto.sender());
        Assertions.assertEquals(createWhatsAppTemplateDto.category(), whatsAppTemplateDto.category());
        Assertions.assertEquals(createWhatsAppTemplateDto.language(), whatsAppTemplateDto.language());
        Assertions.assertEquals(createWhatsAppTemplateDto.description(), whatsAppTemplateDto.description());
        Assertions.assertEquals(STATUS, whatsAppTemplateDto.status());
    }

    @Test
    @DisplayName("Update WhatsApp template payload; success")
    void updateTemplate_Success() {
        final var language = WhatsAppTemplateLanguage.KO;

        final var updateWhatsAppTemplateDto = UpdateWhatsAppTemplateDto.builder()
            .category(WhatsAppTemplateCategory.MARKETING)
            .build();

        final var whatsAppTemplatePayloadEntity = WhatsAppTemplatePayloadEntity.builder()
            .productId(PRODUCT_ID)
            .uniqueKey(WhatsAppTemplatePayloadEntity.TemplateUniqueKey.builder()
                .id(TEMPLATE_ID)
                .language(WhatsAppTemplateLanguage.KO.code())
                .build()
            )
            .vendorTemplateId(VENDOR_TEMPLATE_ID)
            .sender(SENDER)
            .name("name")
            .category(WhatsAppTemplateCategory.AUTHENTICATION)
            .description("description")
            .status(STATUS)
            .build();

        // when
        when(whatsAppTemplatePayloadRepository.findByUniqueKeyAndProductIdAndApplicationId(any(), any(), any())).thenReturn(whatsAppTemplatePayloadEntity);
        when(whatsAppTemplatePayloadRepository.save(any())).thenReturn(whatsAppTemplatePayloadEntity);

        var whatsAppTemplateDto = whatsAppTemplateService.updateTemplate(PRODUCT_ID, APPLICATION_ID, TEMPLATE_ID, language, updateWhatsAppTemplateDto);

        verify(whatsAppTemplatePayloadRepository, times(1)).findByUniqueKeyAndProductIdAndApplicationId(any(), any(), any());
        verify(whatsAppTemplatePayloadRepository, times(1)).save(any());

        Assertions.assertNotNull(whatsAppTemplateDto);
        Assertions.assertEquals(PRODUCT_ID, whatsAppTemplateDto.productId());
        Assertions.assertEquals(whatsAppTemplatePayloadEntity.getUniqueKey().getId(), whatsAppTemplateDto.entryId());
        Assertions.assertEquals(whatsAppTemplatePayloadEntity.getSender(), whatsAppTemplateDto.sender());
        Assertions.assertEquals(whatsAppTemplatePayloadEntity.getName(), whatsAppTemplateDto.name());
        Assertions.assertEquals(SENDER, whatsAppTemplateDto.sender());
        Assertions.assertEquals(whatsAppTemplatePayloadEntity.getName(), whatsAppTemplateDto.name());
        Assertions.assertEquals(whatsAppTemplatePayloadEntity.getCategory(), whatsAppTemplateDto.category());
        Assertions.assertEquals(whatsAppTemplatePayloadEntity.getUniqueKey().getLanguage(), whatsAppTemplateDto.language().code());
        Assertions.assertEquals(whatsAppTemplatePayloadEntity.getDescription(), whatsAppTemplateDto.description());
        Assertions.assertEquals(STATUS, whatsAppTemplateDto.status());
    }

    @Test
    @DisplayName("Delete WhatsApp template; success")
    void deleteTemplate_Success() {
        // when
        when(whatsAppTemplateEntryRepository.findByIdAndProductIdAndApplicationId(any(), any(), any())).thenReturn(WhatsAppTemplateEntryEntity.builder().build());

        whatsAppTemplateService.deleteTemplate(PRODUCT_ID, APPLICATION_ID, TEMPLATE_ID);

        verify(whatsAppTemplateEntryRepository, times(1)).delete(any());
        verify(whatsAppTemplatePayloadRepository, times(1)).deleteAllByTemplateId(TEMPLATE_ID);
    }

    @Test
    @DisplayName("Update WhatsApp template feedback; success")
    void updateTemplateStatus() {
        final var updateStatusDto = UpdateWhatsAppTemplateStatusDto.builder()
            .type(WhatsAppTemplateUpdateEventType.TEMPLATE_STATUS_UPDATE)
            .newStatus("REJECTED")
            .reason("Invalid body content")
            .build();
        final var entity = WhatsAppTemplatePayloadEntity.builder()
            .uniqueKey(TemplateUniqueKey.builder()
                .id(TEMPLATE_ID)
                .language(WhatsAppTemplateLanguage.KO.code())
                .build())
            .build();

        when(whatsAppTemplatePayloadRepository.findByVendorTemplateId(VENDOR_TEMPLATE_ID)).thenReturn(entity);

        whatsAppTemplateService.updateTemplateStatus(VENDOR_TEMPLATE_ID, updateStatusDto);

        verify(whatsAppTemplatePayloadRepository, times(1)).findByVendorTemplateId(VENDOR_TEMPLATE_ID);
        verify(whatsAppTemplatePayloadRepository, times(1)).save(entity);
        Assertions.assertEquals(updateStatusDto.newStatus(), entity.getStatus());
        Assertions.assertEquals(updateStatusDto.reason(), entity.getStatusReason());
    }

    @Test
    @DisplayName("Update WhatsApp template category feedback; success")
    void updateTemplateStatus_category() {
        final var updateStatusDto = UpdateWhatsAppTemplateStatusDto.builder()
            .type(WhatsAppTemplateUpdateEventType.TEMPLATE_CATEGORY_UPDATE)
            .newCategory(WhatsAppTemplateCategory.AUTHENTICATION)
            .reason("Invalid body content")
            .build();
        final var entity = WhatsAppTemplateEntryEntity.builder()
            .build();
        final var payloadEntity = WhatsAppTemplatePayloadEntity.builder()
            .uniqueKey(TemplateUniqueKey.builder()
                .id(TEMPLATE_ID)
                .language(WhatsAppTemplateLanguage.KO.code())
                .build())
            .build();

        when(whatsAppTemplatePayloadRepository.findByVendorTemplateId(VENDOR_TEMPLATE_ID)).thenReturn(payloadEntity);
        when(whatsAppTemplateEntryRepository.findByIdAndProductIdAndApplicationId(payloadEntity.getUniqueKey().getId(), payloadEntity.getProductId(), payloadEntity.getApplicationId()))
            .thenReturn(entity);

        whatsAppTemplateService.updateTemplateStatus(VENDOR_TEMPLATE_ID, updateStatusDto);

        verify(whatsAppTemplatePayloadRepository, times(1)).findByVendorTemplateId(VENDOR_TEMPLATE_ID);
        verify(whatsAppTemplatePayloadRepository, times(1)).save(payloadEntity);
        Assertions.assertEquals(updateStatusDto.newCategory(), payloadEntity.getCategory());

        verify(whatsAppTemplateEntryRepository, times(1)).findByIdAndProductIdAndApplicationId(payloadEntity.getUniqueKey().getId(), payloadEntity.getProductId(), payloadEntity.getApplicationId());
        verify(whatsAppTemplateEntryRepository, times(1)).save(entity);
        Assertions.assertEquals(updateStatusDto.newCategory(), entity.getCategory());
    }

    @Test
    @DisplayName("Get WhatsApp template list with all filters; success")
    void getTemplateList_WithAllFilters_Success() {
        // given
        final var searchRequest = SearchWhatsAppTemplateDto.builder()
            .businessAccountId(String.valueOf(BUSINESS_ACCOUNT_ID))
            .sender(SENDER)
            .name(NAME)
            .status("APPROVED")
            .sectors(Set.of("sector1"))
            .page(0)
            .size(10)
            .build();

        final var payloadEntity1 = createWhatsAppTemplatePayloadWithEntryEntity(
            TEMPLATE_ID,
            WhatsAppTemplateLanguage.KO,
            NAME,
            WhatsAppTemplateCategory.MARKETING
        );

        final var payloadEntity2 = createWhatsAppTemplatePayloadWithEntryEntity(
            UUID.randomUUID(),
            WhatsAppTemplateLanguage.EN,
            "template2",
            WhatsAppTemplateCategory.AUTHENTICATION
        );

        final var slice = new SliceImpl<>(List.of(payloadEntity1, payloadEntity2), PageRequest.of(searchRequest.page(), searchRequest.size()), false);

        // when
        when(whatsAppTemplatePayloadRepository.findAll(any(), any(), any())).thenReturn(slice);

        var result = whatsAppTemplateService.getTemplateList(PRODUCT_ID, searchRequest);

        // then
        verify(whatsAppTemplatePayloadRepository, times(1)).findAll(any(), any(), any());

        Assertions.assertNotNull(result);
        Assertions.assertEquals(2, result.getContent().size());
        Assertions.assertEquals(PRODUCT_ID, result.getContent().getFirst().productId());
        Assertions.assertEquals(TEMPLATE_ID, result.getContent().getFirst().entryId());
        Assertions.assertEquals(payloadEntity1.getName(), result.getContent().getFirst().name());
        Assertions.assertEquals(WhatsAppTemplateCategory.MARKETING, result.getContent().getFirst().category());
        Assertions.assertEquals(WhatsAppTemplateLanguage.KO, result.getContent().getFirst().language());
    }

    private WhatsAppTemplatePayloadWithEntryEntity createWhatsAppTemplatePayloadWithEntryEntity(
        UUID templateId,
        WhatsAppTemplateLanguage language,
        String name,
        WhatsAppTemplateCategory category
    ) {
        return WhatsAppTemplatePayloadWithEntryEntity.builder()
            .uniqueKey(WhatsAppTemplatePayloadEntity.TemplateUniqueKey.builder()
                .id(templateId)
                .language(language.code())
                .build())
            .productId(PRODUCT_ID)
            .applicationId(APPLICATION_ID)
            .sender(SENDER)
            .name(name)
            .category(category)
            .description("Test description")
            .vendorTemplateId(VENDOR_TEMPLATE_ID)
            .businessAccountId(BUSINESS_ACCOUNT_ID)
            .status(STATUS)
            .createdAt(ZonedDateTime.now())
            .createdBy("test-user")
            .updatedAt(ZonedDateTime.now())
            .updatedBy("test-user")
            .build();
    }

}