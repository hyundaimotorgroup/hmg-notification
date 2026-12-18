package com.hmg.notification.base.common.dto.sms.model.setting.advertisement;

import java.util.UUID;

public interface SmsAdvertisementSetting {

  Long advertisementSettingId();

  UUID productId();

  String countryCode();

  Boolean sendAdvertisement();

  Boolean sendAfterNight();

}
