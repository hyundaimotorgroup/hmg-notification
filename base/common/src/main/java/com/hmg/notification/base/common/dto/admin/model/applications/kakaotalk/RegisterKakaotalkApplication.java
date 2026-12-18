package com.hmg.notification.base.common.dto.admin.model.applications.kakaotalk;

import com.hmg.notification.base.common.dto.admin.model.applications.CreateApplication;
import com.hmg.notification.base.common.dto.admin.model.applications.RegisterApplication;
import java.util.UUID;

public interface RegisterKakaotalkApplication extends RegisterApplication {

  String channelId();

  String adminPhoneNumber();

  String categoryCode();

  UpdateKakaotalkApplicationChannelMeta toUpdateChannel(UUID applicationId);
}
