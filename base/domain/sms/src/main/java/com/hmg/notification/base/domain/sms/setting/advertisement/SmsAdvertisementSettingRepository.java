package com.hmg.notification.base.domain.sms.setting.advertisement;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsOptOutType;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface SmsAdvertisementSettingRepository extends
    JpaRepository<SmsAdvertisementSettingEntity, Long> {

  SmsAdvertisementSettingEntity findByProductIdAndCountryCode(UUID productId, String countryCode);

  SmsAdvertisementSettingEntity findByProductIdAndCountryCodeAndOptOutSettings_Type(UUID productId, String countryCode, SmsOptOutType type);

  SmsAdvertisementSettingEntity findByIdAndProductId(Long id, UUID productId);

}
