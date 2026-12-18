package com.hmg.notification.base.common.dto.admin.model.applications.kakaotalk;

import com.hmg.notification.base.common.dto.admin.model.applications.Application;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkChannelRegistrationStatus;

public interface KakaotalkApplication extends Application {

  String channelId();

  String channelSenderKey();

  String channelCategoryCode();

  KakaotalkChannelRegistrationStatus channelRegistrationStatus();

}
