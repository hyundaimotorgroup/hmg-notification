package com.hmg.notification.base.common.dto.sms.model.setting.advertisement;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsOptOutType;
import java.util.UUID;

public interface SmsAdvertisementOptOutSetting {

  Long advertisementOptOutSettingId();

  UUID productId();

  Long advertisementSettingId();

  SmsOptOutType type();

  String number();

}
