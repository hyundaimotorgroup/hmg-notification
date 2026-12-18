package com.hmg.notification.base.common.dto.admin.model.applications.kakaotalk;

import java.util.UUID;

public interface UpdateKakaotalkApplicationChannelMeta {

  UUID applicationId();

  String channelId();

  String adminPhoneNumber();

  String categoryCode();
}
