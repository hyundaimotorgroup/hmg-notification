package com.hmg.notification.base.domain.admin.applications.sms;

import static com.hmg.notification.base.domain.admin.payer.VendorPayerService.toEntity;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.model.applications.CreateApplication;
import com.hmg.notification.base.common.dto.admin.model.applications.sms.SmsApplicationResult;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetPropertyType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.SmsException;
import com.hmg.notification.base.domain.admin.applications.model.dto.UpdateApplicationMetaDto;
import com.hmg.notification.base.domain.admin.applications.sms.model.dto.SmsApplicationDetailDto;
import com.hmg.notification.base.domain.admin.payer.VendorPayerService;
import com.hmg.notification.base.domain.admin.resource.sector.AdminResourceSectorEntity;
import jakarta.persistence.PersistenceException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class SmsApplicationService {

  private final SmsApplicationRepository repository;

  public SmsApplicationService(@NonNull final SmsApplicationRepository smsApplicationRepository) {
    this.repository = smsApplicationRepository;
  }

  private static SmsApplicationDetailDto toDetailDto(final SmsApplicationEntity entity) {
    return SmsApplicationDetailDto.builder()
        .productId(entity.getProductId())
        .applicationId(entity.getId())
        .name(entity.getName())
        .description(entity.getDescription())
        .applicationRegion(entity.getRegion()) // TODO: need to be changed into using 'getApplicationRegion'
        .vendorRegion(entity.getVendorRegion())
        .senderNumber(entity.getSenderNumber())
        .awsResourceName(entity.getAwsResourceName())
        .internationalSendingEnabled(entity.getInternationalSendingEnabled())
        .smsTargetType(EnumUtils.getEnumIgnoreCase(SmsTargetType.class, entity.getSmsTargetType()))
        .smsTargetPropertyType(EnumUtils.getEnumIgnoreCase(SmsTargetPropertyType.class, entity.getSmsTargetPropertyType()))
        .vendorPayer(VendorPayerService.toDetailDto(entity.getVendorPayer()))
        .sectors(Streams.of(entity.getSectors())
            .map(AdminResourceSectorEntity::getName)
            .collect(Collectors.toSet()))
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .updatedAt(entity.getUpdatedAt())
        .updatedBy(entity.getUpdatedBy())
        .build();
  }

  @Transactional
  public SmsApplicationDetailDto create(
      final CreateApplication createApplication,
      final String senderNumber,
      final String awsResourceName,
      final Boolean internationalSendingEnabled,
      final SmsTargetType smsTargetType,
      final SmsTargetPropertyType smsTargetPropertyType) {
    try {
      final var vendorPayer = createApplication.vendorPayer();
      final var entity =
          SmsApplicationEntity.builder()
              .productId(createApplication.productId())
              .name(createApplication.name())
              .description(createApplication.description())
              .region(createApplication.applicationRegion()) // TODO: need to be deleted
              .applicationRegion(createApplication.applicationRegion())
              .vendorRegion(createApplication.vendorRegion())
              .enabled(true)
              .senderNumber(senderNumber)
              .awsResourceName(awsResourceName)
              .internationalSendingEnabled(internationalSendingEnabled)
              .smsTargetType(smsTargetType.name())
              .smsTargetPropertyType(smsTargetPropertyType != null ? smsTargetPropertyType.name() : null)
              .vendorPayer(VendorPayerService.toEntity(vendorPayer.payerId(), vendorPayer))
              .build();

      final var insertedEntity = repository.save(entity);

      return toDetailDto(insertedEntity);
    } catch (PersistenceException e) {
      log.debug("Sms application creation failed; createApplication: {}", createApplication, e);
      throw SmsException.of(
          "Failed to create sms application; " + createApplication,
          ErrorType.SMS_APPLICATION_CREATING_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public SmsApplicationResult getFromId(final UUID applicationId) {
    try {
      final var entity = repository.findByIdAndEnabled(applicationId, true);

      return toDetailDto(entity);
    } catch (PersistenceException e) {
      log.debug("Sms application load failed ; applicationId: {}", applicationId, e);
      throw SmsException.of(
          "Failed to load sms application; " + applicationId,
          ErrorType.SMS_APPLICATION_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public List<SmsApplicationDetailDto> getFromProductId(final UUID productId) {
    try {
      var entities = repository.findByProductIdAndEnabledIsTrue(productId);
      if (entities == null) {
        entities = List.of();
      }

      return entities.stream().map(SmsApplicationService::toDetailDto).toList();
    } catch (PersistenceException e) {
      log.debug("Sms application load failed ; applicationId: {}", productId, e);
      throw SmsException.of(
          "Failed to load sms application; " + productId,
          ErrorType.SMS_APPLICATION_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public List<SmsApplicationDetailDto> getFromProductId(
      final UUID productId,
      final ApplicationRegion region) {
    try {
      var entities = repository.findByProductIdAndRegionAndEnabledIsTrue(productId, region);
      if (entities == null) {
        entities = List.of();
      }

      return entities.stream().map(SmsApplicationService::toDetailDto).toList();
    } catch (PersistenceException e) {
      log.debug("Sms application load failed ; applicationId: {}", productId, e);
      throw SmsException.of(
          "Failed to load sms application; " + productId,
          ErrorType.SMS_APPLICATION_LOAD_ERROR,
          e);
    }
  }

  @Transactional
  public SmsApplicationResult disable(final UUID applicationId) {
    try {
      var entity = repository.findById(applicationId).orElse(null);

      if (entity == null) {
        throw AdminException.of(ErrorType.ADMIN_PRODUCT_LOAD_ERROR.getMessage(), ErrorType.ADMIN_PRODUCT_LOAD_ERROR);
      }

      entity.setEnabled(false);
      var updatedEntity = repository.save(entity);

      return toDetailDto(updatedEntity);
    } catch (PersistenceException e) {
      log.debug("Sms application disabling failed; applicationId: {}", applicationId, e);
      throw SmsException.of(
          "Failed to disable sms application; " + applicationId,
          ErrorType.SMS_APPLICATION_DISABLING_ERROR,
          e);
    }
  }

  @Transactional
  public SmsApplicationDetailDto updateMeta(
      final UUID applicationId, final UpdateApplicationMetaDto updateMeta) {
    try {
      var entity = repository.findById(applicationId).orElse(null);

      if (entity == null) {
        throw AdminException.of(ErrorType.ADMIN_PRODUCT_LOAD_ERROR.getMessage(), ErrorType.ADMIN_PRODUCT_LOAD_ERROR);
      }

      if (StringUtils.isNotBlank(updateMeta.name())) {
        entity.setName(updateMeta.name());
      }

      if (StringUtils.isNotBlank(updateMeta.description())) {
        entity.setDescription(updateMeta.description());
      }

      if (updateMeta.region() != null) {
        entity.setRegion(updateMeta.region()); // TODO: need to be deleted
        entity.setApplicationRegion(updateMeta.region());
      }

      if (updateMeta.vendorPayer() != null) {
        entity.setVendorPayer(toEntity(updateMeta.vendorPayer().payerId(), updateMeta.vendorPayer()));
      }

      if (updateMeta.vendorRegion() != null) {
        entity.setVendorRegion(updateMeta.vendorRegion());
      }

      var updatedEntity = repository.save(entity);

      return toDetailDto(updatedEntity);
    } catch (PersistenceException e) {
      log.debug(
          "Sms application update meta failed; applicationId: {}, updateMeta: {}",
          applicationId,
          updateMeta,
          e);
      throw SmsException.of(
          "Failed to update sms application meta; " + applicationId + ", " + updateMeta,
          ErrorType.EMAIL_APPLICATION_UPDATING_ERROR,
          e);
    }
  }

  @Transactional
  public SmsApplicationResult updateSenderNumber(
      final UUID applicationId,
      final String senderNumber,
      final SmsTargetType smsTargetType,
      final SmsTargetPropertyType smsTargetPropertyType,
      final Boolean internationalSendingEnabled) {
    try {
      var entity = repository.findById(applicationId).orElse(null);

      if (entity == null) {
        throw SmsException.of(ErrorType.SMS_APPLICATION_LOAD_ERROR.getMessage(), ErrorType.SMS_APPLICATION_LOAD_ERROR);
      }

      entity.setSenderNumber(senderNumber);
      entity.setSmsTargetType(smsTargetType.name());
      entity.setSmsTargetPropertyType(smsTargetPropertyType != null ? smsTargetPropertyType.name() : null);
      entity.setInternationalSendingEnabled(internationalSendingEnabled);

      var updatedEntity = repository.save(entity);

      return toDetailDto(updatedEntity);
    } catch (PersistenceException e) {
      log.debug(
          "Sms application update sender number failed; applicationId: {}, senderNumber: {}",
          applicationId,
          senderNumber,
          e);
      throw SmsException.of(
          "Failed to update sender number of sms application; "
              + applicationId
              + ", "
              + senderNumber,
          ErrorType.SMS_APPLICATION_UPDATING_ERROR,
          e);
    }
  }
}
