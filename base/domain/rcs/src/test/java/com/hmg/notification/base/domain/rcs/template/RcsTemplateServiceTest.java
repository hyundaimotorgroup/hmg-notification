package com.hmg.notification.base.domain.rcs.template;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.common.dto.rcs.enumerate.RcsContentType;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.RcsException;
import com.hmg.notification.base.domain.rcs.template.model.dto.CreateRcsTemplateDto;
import com.hmg.notification.base.domain.rcs.template.model.dto.SearchRcsTemplateDto;
import com.hmg.notification.base.domain.rcs.template.model.dto.UpdateRcsTemplateDto;
import com.hmg.notification.base.domain.rcs.template.model.entity.RcsTemplateEntity;
import com.hmg.notification.base.domain.rcs.template.model.entity.RcsTemplatePayloadEntity;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.SliceImpl;
import org.springframework.data.domain.Sort;

class RcsTemplateServiceTest {

  private final RcsTemplateEntityRepository rcsTemplateEntityRepository;
  private final RcsTemplatePayloadRepository rcsTemplatePayloadRepository;
  private final RcsTemplateService rcsTemplateService;

  RcsTemplateServiceTest() {
    this.rcsTemplateEntityRepository = mock(RcsTemplateEntityRepository.class);
    this.rcsTemplatePayloadRepository = mock(RcsTemplatePayloadRepository.class);
    this.rcsTemplateService = new RcsTemplateService(rcsTemplateEntityRepository, rcsTemplatePayloadRepository);
  }

  private static final UUID PRODUCT_ID = UUID.randomUUID();
  private static final UUID APPLICATION_ID = UUID.randomUUID();
  private static final UUID TEMPLATE_ID = UUID.randomUUID();

  private RcsTemplateEntity buildEntryEntity(String name, String description) {
    var entity = RcsTemplateEntity.of(PRODUCT_ID, APPLICATION_ID, name, null, description, true);
    entity.setId(TEMPLATE_ID);
    entity.setSectors(List.of());
    return entity;
  }

  private RcsTemplatePayloadEntity buildPayloadEntity() {
    var entity = RcsTemplatePayloadEntity.of(
        TEMPLATE_ID,
        "{\"type\":\"TEXT\",\"text\":\"안녕하세요\"}",
        RcsContentType.TEXT);
    entity.setId(1L);
    return entity;
  }

  private RcsTemplatePayloadEntity buildPayloadWithEntryEntity(String name, String description) {
    var entry = buildEntryEntity(name, description);
    var entity = RcsTemplatePayloadEntity.builder()
        .entryId(TEMPLATE_ID)
        .contentType(RcsContentType.TEXT)
        .contentJson("{\"type\":\"TEXT\",\"text\":\"안녕하세요\"}")
        .archived(false)
        .entry(entry)
        .build();
    entity.setId(1L);
    return entity;
  }

  @Test
  @DisplayName("createTemplate - Success")
  void createTemplate_Success() {
    // given
    var content = RcsContent.builder().type(RcsContentType.TEXT.name()).text("안녕하세요").build();
    var createDto = CreateRcsTemplateDto.of("템플릿명", null, "설명", content);
    var savedEntry = buildEntryEntity("템플릿명", "설명");
    var savedPayload = buildPayloadEntity();

    when(rcsTemplateEntityRepository.save(any(RcsTemplateEntity.class))).thenReturn(savedEntry);
    when(rcsTemplatePayloadRepository.save(any(RcsTemplatePayloadEntity.class))).thenReturn(savedPayload);

    // when
    var result = rcsTemplateService.createTemplate(PRODUCT_ID, APPLICATION_ID, createDto);

    // then
    assertThat(result.id()).isEqualTo(1L);
    assertThat(result.entryId()).isEqualTo(TEMPLATE_ID);
    assertThat(result.productId()).isEqualTo(PRODUCT_ID);
    assertThat(result.name()).isEqualTo("템플릿명");
    assertThat(result.description()).isEqualTo("설명");
    verify(rcsTemplateEntityRepository).save(any(RcsTemplateEntity.class));
    verify(rcsTemplatePayloadRepository).save(any(RcsTemplatePayloadEntity.class));
  }

  @Test
  @DisplayName("createTemplate - Failure: PersistenceException")
  void createTemplate_Fail_PersistenceException() {
    // given
    var content = RcsContent.builder().type(RcsContentType.TEXT.name()).text("안녕하세요").build();
    var createDto = CreateRcsTemplateDto.of("템플릿명", null, "설명", content);

    when(rcsTemplateEntityRepository.save(any(RcsTemplateEntity.class)))
        .thenThrow(new jakarta.persistence.PersistenceException("DB error"));

    // when & then
    assertThatThrownBy(() -> rcsTemplateService.createTemplate(PRODUCT_ID, APPLICATION_ID, createDto))
        .isInstanceOf(RcsException.class)
        .satisfies(ex -> assertThat(((RcsException) ex).getErrorType())
            .isEqualTo(ErrorType.RCS_TEMPLATE_CREATING_ERROR));
  }

  @Test
  @DisplayName("updateTemplate - Success")
  void updateTemplate_Success() {
    // given
    var existingEntry = buildEntryEntity("기존이름", "기존설명");
    var existingPayload = buildPayloadEntity();
    var newContent = RcsContent.builder().type(RcsContentType.TEXT.name()).text("변경된 내용").build();
    var updateDto = UpdateRcsTemplateDto.of("변경이름", null, "변경설명", newContent);

    when(rcsTemplateEntityRepository.findByIdAndProductIdAndEnabledIsTrue(TEMPLATE_ID, PRODUCT_ID)).thenReturn(existingEntry);
    when(rcsTemplateEntityRepository.save(any(RcsTemplateEntity.class))).thenReturn(existingEntry);
    when(rcsTemplatePayloadRepository.findByEntryIdAndArchived(TEMPLATE_ID, false)).thenReturn(existingPayload);
    when(rcsTemplatePayloadRepository.save(any(RcsTemplatePayloadEntity.class))).thenReturn(buildPayloadEntity());

    // when
    var result = rcsTemplateService.updateTemplate(PRODUCT_ID, TEMPLATE_ID, updateDto);

    // then
    assertThat(result.name()).isEqualTo("변경이름");
    assertThat(result.description()).isEqualTo("변경설명");
    assertThat(existingPayload.getArchived()).isTrue();
    verify(rcsTemplateEntityRepository).save(existingEntry);
  }

  @Test
  @DisplayName("updateTemplate - Failure: RCS_TEMPLATE_LOAD_ERROR")
  void updateTemplate_Fail_NotFound() {
    // given
    var updateDto = UpdateRcsTemplateDto.of("변경이름", null, "변경설명", null);

    when(rcsTemplateEntityRepository.findByIdAndProductIdAndEnabledIsTrue(TEMPLATE_ID, PRODUCT_ID)).thenReturn(null);

    // when & then
    assertThatThrownBy(() -> rcsTemplateService.updateTemplate(PRODUCT_ID, TEMPLATE_ID, updateDto))
        .isInstanceOf(RcsException.class)
        .satisfies(ex -> assertThat(((RcsException) ex).getErrorType())
            .isEqualTo(ErrorType.RCS_TEMPLATE_LOAD_ERROR));
  }

  @Test
  @DisplayName("updateTemplate - Failure: PersistenceException")
  void updateTemplate_Fail_PersistenceException() {
    // given
    var existingEntry = buildEntryEntity("기존이름", "기존설명");
    var newContent = RcsContent.builder().type(RcsContentType.TEXT.name()).text("변경된 내용").build();
    var updateDto = UpdateRcsTemplateDto.of("변경이름", null, "변경설명", newContent);

    when(rcsTemplateEntityRepository.findByIdAndProductIdAndEnabledIsTrue(TEMPLATE_ID, PRODUCT_ID)).thenReturn(existingEntry);
    when(rcsTemplateEntityRepository.save(any(RcsTemplateEntity.class)))
        .thenThrow(new jakarta.persistence.PersistenceException("DB error"));

    // when & then
    assertThatThrownBy(() -> rcsTemplateService.updateTemplate(PRODUCT_ID, TEMPLATE_ID, updateDto))
        .isInstanceOf(RcsException.class)
        .satisfies(ex -> assertThat(((RcsException) ex).getErrorType())
            .isEqualTo(ErrorType.RCS_TEMPLATE_UPDATING_ERROR));
  }

  @Test
  @DisplayName("getTemplates - Success")
  void getTemplates_Success() {
    // given
    var payloadWithEntry = buildPayloadWithEntryEntity("템플릿명", "설명");
    var searchDto = SearchRcsTemplateDto.builder().page(0).size(10).build();
    var pageRequest = PageRequest.of(0, 10, Sort.by(Sort.Order.desc("updatedAt")));
    var slice = new SliceImpl<>(List.of(payloadWithEntry), pageRequest, false);

    when(rcsTemplatePayloadRepository.findAll(any(), eq(null), any())).thenReturn(slice);

    // when
    var result = rcsTemplateService.getTemplates(PRODUCT_ID, searchDto);

    // then
    assertThat(result.getContent()).hasSize(1);
    assertThat(result.getContent().get(0).name()).isEqualTo("템플릿명");
    assertThat(result.getContent().get(0).content().type()).isEqualTo(RcsContentType.TEXT.name());
    assertThat(result.hasNext()).isFalse();
  }

  @Test
  @DisplayName("getTemplates - Success: Empty")
  void getTemplates_Success_Empty() {
    // given
    var searchDto = SearchRcsTemplateDto.builder().page(0).size(10).build();
    var pageRequest = PageRequest.of(0, 10, Sort.by(Sort.Order.desc("updatedAt")));
    var emptySlice = new SliceImpl<RcsTemplatePayloadEntity>(List.of(), pageRequest, false);

    when(rcsTemplatePayloadRepository.findAll(any(), eq(null), any())).thenReturn(emptySlice);

    // when
    var result = rcsTemplateService.getTemplates(PRODUCT_ID, searchDto);

    // then
    assertThat(result.getContent()).isEmpty();
  }

  @Test
  @DisplayName("getTemplate - Success")
  void getTemplate_Success() {
    // given
    var entry = buildEntryEntity("템플릿명", "설명");
    var payload = buildPayloadEntity();

    when(rcsTemplateEntityRepository.findByIdAndProductIdAndEnabledIsTrue(TEMPLATE_ID, PRODUCT_ID)).thenReturn(entry);
    when(rcsTemplatePayloadRepository.findByEntryIdAndArchived(TEMPLATE_ID, false)).thenReturn(payload);

    // when
    var result = rcsTemplateService.getTemplate(PRODUCT_ID, TEMPLATE_ID);

    // then
    assertThat(result.id()).isEqualTo(1L);
    assertThat(result.entryId()).isEqualTo(TEMPLATE_ID);
    assertThat(result.productId()).isEqualTo(PRODUCT_ID);
    assertThat(result.name()).isEqualTo("템플릿명");
  }

  @Test
  @DisplayName("getTemplate - Failure: payload가 없을 때 RcsException 발생")
  void getTemplate_Fail_NoActivePayload() {
    // given
    var entry = buildEntryEntity("템플릿명", "설명");

    when(rcsTemplateEntityRepository.findByIdAndProductIdAndEnabledIsTrue(TEMPLATE_ID, PRODUCT_ID)).thenReturn(entry);
    when(rcsTemplatePayloadRepository.findByEntryIdAndArchived(TEMPLATE_ID, false)).thenReturn(null);

    // when & then
    assertThatThrownBy(() -> rcsTemplateService.getTemplate(PRODUCT_ID, TEMPLATE_ID))
        .isInstanceOf(RcsException.class)
        .satisfies(ex -> assertThat(((RcsException) ex).getErrorType())
            .isEqualTo(ErrorType.RCS_TEMPLATE_LOAD_ERROR));
  }
}