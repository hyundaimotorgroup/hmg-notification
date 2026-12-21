package com.hmg.notification.base.common.dto.admin.model.applications.push;

import java.util.UUID;

public interface UpdatePushPlatformApplicationApns {

  UUID applicationId();

  Boolean sandbox();

  String teamId();

  String bundleId();

  String signingKeyId();

  String signingKeyContent();

}
