package com.hmg.notification.base.domain.kakaotalk.template;

import com.hmg.notification.base.common.dto.kakaotalk.enumerate.TemplateRegistrationStatus;
import com.hmg.notification.base.common.dto.kakaotalk.model.KakaotalkTemplateResult;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.KakaotalkException;
import com.hmg.notification.base.domain.kakaotalk.template.model.dto.CreateKakaotalkTemplateButtonDto;
import com.hmg.notification.base.domain.kakaotalk.template.model.dto.CreateKakaotalkTemplateDto;
import com.hmg.notification.base.domain.kakaotalk.template.model.dto.CreateKakaotalkTemplateRepresentLinkDto;
import com.hmg.notification.base.domain.kakaotalk.template.model.dto.KakaotalkTemplateDetailDto;
import com.hmg.notification.base.domain.kakaotalk.template.model.dto.SafeSearchTemplateDto;
import com.hmg.notification.base.domain.kakaotalk.template.model.entity.KakaotalkTemplateEntity;
import jakarta.persistence.PersistenceException;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class KakaotalkTemplateService {

  private final KakaotalkTemplateRepository templateRepository;
  private final KakaotalkTemplateButtonRepository buttonRepository;
  private final KakaotalkTemplateRepresentLinkRepository representLinkRepository;

  public KakaotalkTemplateService(
      @NonNull KakaotalkTemplateRepository templateRepository,
      @NonNull KakaotalkTemplateButtonRepository buttonRepository,
      @NonNull KakaotalkTemplateRepresentLinkRepository representLinkRepository) {
    this.templateRepository = templateRepository;
    this.buttonRepository = buttonRepository;
    this.representLinkRepository = representLinkRepository;
  }

  @Transactional
  public KakaotalkTemplateResult create(
      @NonNull CreateKakaotalkTemplateDto createTemplate,
      List<CreateKakaotalkTemplateButtonDto> createTemplateButtons,
      CreateKakaotalkTemplateRepresentLinkDto createTemplateRepresentLink) {
    try {
      var insertedRepresentLink = createTemplateRepresentLink == null ?
          null :
          representLinkRepository.save(createTemplateRepresentLink.toEntity());

      var template = createTemplate.toEntity();
      template.setRepresentLink(insertedRepresentLink);
      var insertedTemplate = templateRepository.save(template);

      var buttons = Stream.ofNullable(createTemplateButtons)
          .flatMap(Collection::stream)
          .map(CreateKakaotalkTemplateButtonDto::toEntity)
          .peek(button -> button.setTemplateId(insertedTemplate.getId()))
          .toList();
      var insertedButtons = buttonRepository.saveAll(buttons);
      insertedTemplate.setButtons(insertedButtons);

      return insertedTemplate.toDetailDto();
    } catch (PersistenceException e) {
      log.debug(
          "Failed to create template; createTemplate: {}",
          createTemplate,
          e);
      throw KakaotalkException.of(
          "Failed to create template; " + createTemplate,
          ErrorType.KAKAOTALK_TEMPLATE_CREATING_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public List<KakaotalkTemplateDetailDto> getTemplates(
      final UUID productId) {
    try {
      var entities = templateRepository.findAllByProductIdAndEnabledIsTrue(productId);

      return entities.stream().map(KakaotalkTemplateEntity::toDetailDto).toList();
    } catch (PersistenceException e) {
      log.debug("Kakaotalk template entry page load failed; productId: {}", productId, e);
      throw KakaotalkException.of(
          "Failed to load kakaotalk template entry page; " + productId,
          ErrorType.KAKAOTALK_TEMPLATES_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public KakaotalkTemplateDetailDto getOne(SafeSearchTemplateDto safeSearch) {
    try {
      var entity = templateRepository.findByIdAndProductId(
          safeSearch.templateId(),
          safeSearch.productId());

      if (entity == null) {
        throw KakaotalkException.of(
            "Failed to load kakaotalk template; " + safeSearch,
            ErrorType.KAKAOTALK_TEMPLATE_LOAD_ERROR);
      }

      return entity.toDetailDto();
    } catch (PersistenceException e) {
      log.debug("Kakaotalk template load failed; safeSearch: {}", safeSearch, e);
      throw KakaotalkException.of(
          "Failed to load kakaotalk template; " + safeSearch,
          ErrorType.KAKAOTALK_TEMPLATE_LOAD_ERROR,
          e);
    }
  }

  @Transactional
  public void disableTemplate(SafeSearchTemplateDto safeSearch) {
    try {
      var entity = templateRepository.findByIdAndProductId(
          safeSearch.templateId(),
          safeSearch.productId());

      entity.setEnabled(false);
      templateRepository.save(entity);
    } catch (PersistenceException e) {
      log.debug("Kakaotalk template disabling failed; safeSearch: {}", safeSearch, e);
      throw KakaotalkException.of(
          "Failed to delete kakaotalk template;" + safeSearch,
          ErrorType.KAKAOTALK_TEMPLATE_DISABLING_ERROR,
          e
      );
    }
  }

  @Transactional
  public void updateRegistrationStatus(
      UUID productId,
      UUID templateId,
      TemplateRegistrationStatus status,
      String templateContent) {
    var templateEntity = templateRepository.findByIdAndProductId(templateId, productId);

    templateEntity.setRegistrationStatus(status);
    templateEntity.setContent(templateContent);

    templateRepository.save(templateEntity);
  }

}
