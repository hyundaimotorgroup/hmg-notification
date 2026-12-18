package com.hmg.notification.base.domain.admin.applications.email;

import static com.hmg.notification.base.domain.admin.payer.VendorPayerService.toEntity;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.model.applications.CreateApplication;
import com.hmg.notification.base.common.dto.admin.model.applications.UpdateApplication;
import com.hmg.notification.base.common.dto.admin.model.applications.email.UpdateEmailApplicationFrom;
import com.hmg.notification.base.common.error.EmailException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.domain.admin.applications.email.model.dto.EmailApplicationDetailDto;
import com.hmg.notification.base.domain.admin.applications.email.model.dto.EmailLocalPartDetailDto;
import com.hmg.notification.base.domain.admin.payer.VendorPayerService;
import com.hmg.notification.base.domain.admin.resource.sector.AdminResourceSectorEntity;
import jakarta.persistence.PersistenceException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class EmailApplicationService {

  private final EmailApplicationRepository emailApplicationRepository;
  private final EmailLocalPartRepository localPartRepository;

  EmailApplicationService(
      @NonNull final EmailApplicationRepository emailApplicationRepository,
      @NonNull final EmailLocalPartRepository localPartRepository
  ) {
    this.emailApplicationRepository = emailApplicationRepository;
    this.localPartRepository = localPartRepository;
  }

  private static EmailApplicationDetailDto toDetailDto(final EmailApplicationEntity entity) {
    return EmailApplicationDetailDto.builder()
        .productId(entity.getProductId())
        .applicationId(entity.getId())
        .name(entity.getName())
        .description(entity.getDescription())
        .applicationRegion(entity.getRegion()) // TODO: need to be changed into using 'getApplicationRegion'
        .vendorRegion(entity.getVendorRegion())
        .fromArn(entity.getFromArn())
        .fromEmail(entity.getFromEmail())
        .fromName(entity.getFromName())
        .vendorPayer(VendorPayerService.toDetailDto(entity.getVendorPayer()))
        .isDomainOnly(entity.getIsDomainOnly())
        .sectors(Streams.of(entity.getSectors())
            .map(AdminResourceSectorEntity::getName)
            .collect(Collectors.toSet()))
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .updatedAt(entity.getUpdatedAt())
        .updatedBy(entity.getUpdatedBy())
        .build();
  }

  private static EmailLocalPartDetailDto toDetailDto(final EmailLocalPartEntity entity) {
    return EmailLocalPartDetailDto.builder()
        .id(entity.getId())
        .applicationId(entity.getApplicationId())
        .localPart(entity.getLocalPart())
        .fromName(entity.getFromName())
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .build();
  }

  @Transactional
  public EmailApplicationDetailDto createApplication(
      final CreateApplication createApplication,
      final String fromArn,
      final String fromName,
      final String fromEmail,
      final Boolean isDomainOnly) {
    try {
      var entity =
          EmailApplicationEntity.builder()
              .productId(createApplication.productId())
              .name(createApplication.name())
              .description(createApplication.description())
              .region(createApplication.applicationRegion()) // TODO: need to be deleted
              .applicationRegion(createApplication.applicationRegion())
              .vendorRegion(createApplication.vendorRegion())
              .fromArn(fromArn)
              .fromName(fromName)
              .fromEmail(fromEmail)
              .vendorPayer(toEntity(createApplication.vendorPayer().payerId(), createApplication.vendorPayer()))
              .isDomainOnly(isDomainOnly)
              .enabled(true)
              .build();
      var insertedEntity = emailApplicationRepository.save(entity);

      return toDetailDto(insertedEntity);
    } catch (PersistenceException e) {
      log.debug("Email application creation failed; createApplication: {}", createApplication, e);
      throw EmailException.of(
          "Failed to create email application; " + createApplication,
          ErrorType.EMAIL_APPLICATION_CREATING_ERROR,
          e);
    }
  }


  @Transactional(readOnly = true)
  public EmailApplicationDetailDto getFromId(final UUID applicationId) {
    try {
      var entity = emailApplicationRepository.findByIdAndEnabled(applicationId, true);

      return toDetailDto(entity);
    } catch (PersistenceException e) {
      log.debug("Email application load failed; applicationId: {}", applicationId, e);
      throw EmailException.of(
          "Failed to load email application; " + applicationId,
          ErrorType.EMAIL_APPLICATION_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public List<EmailApplicationDetailDto> getFromProductId(final UUID productId) {
    try {
      var entities = emailApplicationRepository.findByProductIdAndEnabledIsTrue(productId);
      if (entities == null) {
        entities = List.of();
      }

      return entities.stream().map(EmailApplicationService::toDetailDto).toList();
    } catch (PersistenceException e) {
      log.debug("Email applications load failed; productId: {}", productId, e);
      throw EmailException.of("Failed to load email applications; " + productId,
          ErrorType.EMAIL_APPLICATIONS_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public List<EmailApplicationDetailDto> getFromProductId(
      final UUID productId, final
      ApplicationRegion region) {
    try {
      var entities = emailApplicationRepository.findByProductIdAndRegionAndEnabledIsTrue(productId, region);
      log.info("Applications: {}", entities);
      if (entities == null) {
        entities = List.of();
      }

      return entities.stream().map(EmailApplicationService::toDetailDto).toList();
    } catch (PersistenceException e) {
      log.debug("Email applications load failed; productId: {}", productId, e);
      throw EmailException.of("Failed to load email applications; " + productId,
          ErrorType.EMAIL_APPLICATIONS_LOAD_ERROR,
          e);
    }
  }

  @Transactional
  public EmailApplicationDetailDto disable(final UUID applicationId) {
    try {
      var emailApplicationEntity = emailApplicationRepository.findById(applicationId).orElse(null);

      if (emailApplicationEntity == null) {
        throw EmailException.of(ErrorType.EMAIL_APPLICATION_LOAD_ERROR.getMessage(), ErrorType.EMAIL_APPLICATION_LOAD_ERROR);
      }

      emailApplicationEntity.setEnabled(false);
      var updatedEmailApplicationEntity = emailApplicationRepository.save(emailApplicationEntity);

      return toDetailDto(updatedEmailApplicationEntity);
    } catch (PersistenceException e) {
      log.debug("Email application disabling failed; applicationId: {}", applicationId, e);
      throw EmailException.of(
          "Failed to disable email application; " + applicationId,
          ErrorType.EMAIL_APPLICATION_DISABLING_ERROR,
          e);
    }
  }

  @Transactional
  public EmailApplicationDetailDto updateMeta(final UpdateApplication updateApplicationMeta) {
    try {
      var entity = emailApplicationRepository.findByIdAndEnabled(
          updateApplicationMeta.applicationId(), true);
      if (entity == null) {
        throw EmailException.of("Failed to load email application; " + updateApplicationMeta,
            ErrorType.EMAIL_APPLICATION_LOAD_ERROR);
      }
      if (StringUtils.isNotBlank(updateApplicationMeta.name())) {
        entity.setName(updateApplicationMeta.name());
      }
      if (StringUtils.isNotBlank(updateApplicationMeta.description())) {
        entity.setDescription(updateApplicationMeta.description());
      }
      if (updateApplicationMeta.region() != null) {
        entity.setRegion(updateApplicationMeta.region()); // TODO: need to be deleted
        entity.setApplicationRegion(updateApplicationMeta.region());
      }

      if (updateApplicationMeta.vendorPayer() != null) {
        entity.setVendorPayer(toEntity(updateApplicationMeta.vendorPayer().payerId(), updateApplicationMeta.vendorPayer()));
      }

      if (updateApplicationMeta.vendorRegion() != null) {
        entity.setVendorRegion(updateApplicationMeta.vendorRegion());
      }

      var updatedEntity = emailApplicationRepository.save(entity);

      return toDetailDto(updatedEntity);
    } catch (PersistenceException e) {
      log.debug(
          "Email application update failed; updateApplicationMeta: {}",
          updateApplicationMeta,
          e);
      throw EmailException.of(
          "Failed to update email application; " + updateApplicationMeta,
          ErrorType.EMAIL_APPLICATION_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public EmailApplicationDetailDto updateArn(final UUID applicationId, final String fromArn) {
    try {
      var entity = emailApplicationRepository.findByIdAndEnabled(applicationId, true);
      if (entity == null) {
        throw EmailException.of(ErrorType.EMAIL_APPLICATION_LOAD_ERROR);
      }
      entity.setFromArn(fromArn);

      var updatedEntity = emailApplicationRepository.save(entity);
      return toDetailDto(updatedEntity);
    } catch (PersistenceException e) {
      log.debug("Email application update arn failed; applicationId: {}", applicationId, e);
      throw EmailException.of(ErrorType.EMAIL_APPLICATION_UPDATING_ARN_ERROR);
    }
  }

  @Transactional
  public EmailApplicationDetailDto updateArn(
      final UpdateEmailApplicationFrom updateEmailApplicationFrom) {
    try {
      var entity = emailApplicationRepository.findByIdAndEnabled(
          updateEmailApplicationFrom.applicationId(), true);
      if (entity == null) {
        throw EmailException.of(ErrorType.EMAIL_APPLICATION_LOAD_ERROR);
      }
      entity.setFromArn(updateEmailApplicationFrom.fromArn());
      entity.setFromEmail(updateEmailApplicationFrom.fromEmail());
      entity.setFromName(updateEmailApplicationFrom.fromName());
      entity.setIsDomainOnly(updateEmailApplicationFrom.isDomainOnly() == null ?
          entity.getIsDomainOnly() : updateEmailApplicationFrom.isDomainOnly());

      var updatedEntity = emailApplicationRepository.save(entity);

      return toDetailDto(updatedEntity);
    } catch (PersistenceException e) {
      log.debug("Email application update sender arn failed; updateEmailApplicationFrom: {}",
          updateEmailApplicationFrom);
      throw EmailException.of(
          "Failed to update email sender arn",
          ErrorType.EMAIL_APPLICATION_UPDATING_ARN_ERROR,
          e);
    }
  }

  @Transactional
  public EmailLocalPartDetailDto upsertLocalPart(
      final UUID applicationId,
      final String localPart,
      final String fromName) {
    try {
      var entity = localPartRepository.findByApplicationIdAndLocalPart(applicationId, localPart);

      if (entity != null) {
        entity.setFromName(fromName);
      } else {
        entity = EmailLocalPartEntity.builder()
            .applicationId(applicationId)
            .localPart(localPart)
            .fromName(fromName)
            .build();
      }

      entity = localPartRepository.save(entity);

      return toDetailDto(entity);
    } catch (PersistenceException e) {
      log.debug("Email local-part register failed; applicationId: {}, localPart: {}; fromName: {}",
          applicationId, localPart, fromName);
      throw EmailException.of(
          "Failed to create local-part", ErrorType.EMAIL_APPLICATIONS_LOCAL_PART_CREATING_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public EmailLocalPartDetailDto getEmailLocalPart(
      final UUID applicationId,
      final String localPart
  ) {
    try {
      var entity = localPartRepository.findByApplicationIdAndLocalPart(applicationId, localPart);

      if (entity == null) {
        log.debug("Email local-part not found; applicationId: {}; localPart: {}", applicationId, localPart);
        throw EmailException.of(
            "Email local-part not found",
            ErrorType.EMAIL_APPLICATIONS_LOCAL_PART_LOAD_ERROR
        );
      }

      return toDetailDto(entity);
    } catch (PersistenceException e) {
      log.debug("Failed to get email local-part; applicationId: {}, localPart: {}", applicationId, localPart);
      throw EmailException.of(
          "Failed to get local-part",
          ErrorType.EMAIL_APPLICATIONS_LOCAL_PART_LOAD_ERROR
      );
    }
  }
}
