package com.hmg.notification.base.common.dto.admin.model.applications.push;

import java.util.UUID;

public interface UpdatePushPlatformApplicationGcm {

  UUID applicationId();

  String serviceKeyJson();

}
