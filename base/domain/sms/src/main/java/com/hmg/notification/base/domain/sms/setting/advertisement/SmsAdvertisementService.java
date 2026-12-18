package com.hmg.notification.base.domain.sms.setting.advertisement;

import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.SmsException;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsOptOutType;
import com.hmg.notification.base.domain.sms.setting.advertisement.model.dto.AdvertisementSettingDetailDto;
import com.hmg.notification.base.domain.sms.setting.advertisement.model.dto.SmsAdvertisementOptOutSettingDetailDto;
import jakarta.persistence.PersistenceException;
import jakarta.validation.ConstraintViolationException;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class SmsAdvertisementService {

  private final SmsAdvertisementSettingRepository settingRepository;
  private final SmsAdvertisementOptOutSettingRepository optOutSettingRepository;

  SmsAdvertisementService(
      final SmsAdvertisementSettingRepository settingRepository,
      final SmsAdvertisementOptOutSettingRepository optOutSettingRepository) {
    this.settingRepository = settingRepository;
    this.optOutSettingRepository = optOutSettingRepository;
  }

  @Transactional
  public AdvertisementSettingDetailDto saveSetting(
      final UUID productId,
      final String countryCode,
      final Boolean sendAdvertisement,
      final Boolean sendAfterNight) {
    try {
      var entity = settingRepository.findByProductIdAndCountryCode(productId, countryCode);
      if (entity == null) {
        entity = SmsAdvertisementSettingEntity.of(productId, countryCode);
      }

      if (!sendAdvertisement) {
        if (CollectionUtils.isNotEmpty(entity.getOptOutSettings())) {
          throw SmsException.of(
              "Advertisement opt out setting is not empty",
              ErrorType.SMS_SETTINGS_ADVERTISEMENT_DELETE_OPT_OUT_STILL_IN_USE_ERROR);
        }
      }

      entity.setSendAdvertisement(sendAdvertisement);
      entity.setSendAfterNight(sendAfterNight);

      final var savedEntity = settingRepository.save(entity);

      return SmsAdvertisementSettingEntity.toDetailDto(savedEntity);
    } catch (final PersistenceException e) {
      log.debug("Save SMS advertisement setting failure", e);
      throw SmsException.of(
          "Failed to save SMS advertisement setting",
          ErrorType.SMS_SETTINGS_ADVERTISEMENT_SAVE_ERROR,
          e);
    } catch (final ConstraintViolationException | DataIntegrityViolationException e) {
      log.debug("Duplicate SMS advertisement setting", e);
      throw SmsException.of(
          "Failed to save SMS advertisement setting; duplicate",
          ErrorType.SMS_SETTINGS_ADVERTISEMENT_DUPLICATE_ERROR,
          e);
    }
  }

  @Transactional
  public SmsAdvertisementOptOutSettingDetailDto insertOptOutSetting(
      final UUID productId,
      final Long advertisementSettingId,
      final SmsOptOutType type,
      final String optOutNumber) {
    try {
      final var advertisementSetting = settingRepository.findByIdAndProductId(
          advertisementSettingId,
          productId);
      if (advertisementSetting == null ||
          BooleanUtils.isNotTrue(advertisementSetting.getSendAdvertisement())) {
        log.debug("Get SMS advertisement setting failure");
        throw SmsException.of(
            "Failed to get SMS advertisement setting; productId: " + productId +
            ", advertisementSettingId: " + advertisementSettingId,
            ErrorType.SMS_SETTINGS_ADVERTISEMENT_LOAD_ERROR);
      }
      final var entity = SmsAdvertisementOptOutSettingEntity.of(
          productId,
          advertisementSettingId,
          type,
          optOutNumber);

      final var savedEntity = optOutSettingRepository.save(entity);

      return SmsAdvertisementOptOutSettingEntity.toDetailDto(savedEntity);
    } catch (final PersistenceException e) {
      log.debug("Save SMS advertisement opt out setting failure", e);
      throw SmsException.of(
          "Failed to save SMS advertisement opt out setting",
          ErrorType.SMS_SETTINGS_ADVERTISEMENT_SAVE_ERROR,
          e);
    } catch (final ConstraintViolationException | DataIntegrityViolationException e) {
      log.debug("Duplicate SMS advertisement opt out setting", e);
      throw SmsException.of(
          "Failed to save SMS advertisement opt out setting; duplicate",
          ErrorType.SMS_SETTINGS_ADVERTISEMENT_OPT_OUT_DUPLICATE_ERROR,
          e);
    }
  }

  @Transactional
  public void deleteOptOutSetting(
      final UUID productId,
      final Long advertisementOptOutSettingId) {
    try {
      final var entity = optOutSettingRepository.findByIdAndProductId(advertisementOptOutSettingId, productId);
      if (entity == null) {
        throw SmsException.of(
            "SMS advertisement opt out setting not found",
            ErrorType.SMS_SETTINGS_ADVERTISEMENT_OPT_OUT_DELETE_ERROR);
      }
      optOutSettingRepository.delete(entity);
    } catch (final PersistenceException e) {
      log.debug("Failed to disable SMS advertisement opt out setting", e);
      throw SmsException.of(
          "Failed to disable SMS advertisement opt out setting",
          ErrorType.SMS_SETTINGS_ADVERTISEMENT_OPT_OUT_DELETE_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public AdvertisementSettingDetailDto getSetting(
      final UUID productId,
      final String countryCode,
      final SmsOptOutType type) {
    try {
      final var entity = type == null ?
                         settingRepository.findByProductIdAndCountryCode(productId, countryCode) :
                         settingRepository.findByProductIdAndCountryCodeAndOptOutSettings_Type(
                             productId,
                             countryCode,
                             type);
      if (entity == null) {
        throw SmsException.of(
            "SMS advertisement setting not found",
            ErrorType.SMS_SETTINGS_ADVERTISEMENT_NOT_FOUND_ERROR);
      }
      return SmsAdvertisementSettingEntity.toDetailDto(entity);
    } catch (final PersistenceException e) {
      log.debug("Failed to get SMS advertisement setting", e);
      throw SmsException.of(
          "Failed to get SMS advertisement setting",
          ErrorType.SMS_SETTINGS_ADVERTISEMENT_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public SmsAdvertisementOptOutSettingDetailDto getOptOutSetting(
      final UUID productId,
      final Long advertisementOptOutSettingId) {
    try {
      final var entity = optOutSettingRepository.findByIdAndProductId(
          advertisementOptOutSettingId,
          productId);
      if (entity == null) {
        throw SmsException.of(
            "SMS advertisement setting not found",
            ErrorType.SMS_SETTINGS_ADVERTISEMENT_NOT_FOUND_ERROR);
      }

      return SmsAdvertisementOptOutSettingEntity.toDetailDto(entity);
    } catch (final PersistenceException e) {
      log.debug("Failed to get SMS advertisement opt out setting", e);
      throw SmsException.of(
          "Failed to get SMS advertisement opt-out setting",
          ErrorType.SMS_SETTINGS_ADVERTISEMENT_OPT_OUT_LOAD_ERROR,
          e);
    }
  }
}
