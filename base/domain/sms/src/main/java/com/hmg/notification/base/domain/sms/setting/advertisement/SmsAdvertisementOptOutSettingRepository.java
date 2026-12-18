package com.hmg.notification.base.domain.sms.setting.advertisement;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SmsAdvertisementOptOutSettingRepository extends
    JpaRepository<SmsAdvertisementOptOutSettingEntity, Long> {

  SmsAdvertisementOptOutSettingEntity findByAdvertisementSettingIdAndProductId(Long advertisementSettingId, UUID productId);

  SmsAdvertisementOptOutSettingEntity findByIdAndProductId(Long id, UUID productId);
}
