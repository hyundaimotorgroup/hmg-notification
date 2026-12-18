package com.hmg.notification.base.common.dto.sms.model.setting.advertisement;

import com.hmg.notification.base.common.support.Creatable;
import com.hmg.notification.base.common.support.Updatable;
import java.util.List;

public interface SmsAdvertisementSettingResult extends SmsAdvertisementSetting, Creatable, Updatable {

  List<? extends SmsAdvertisementOptOutSettingResult> optOutSettings();

}
