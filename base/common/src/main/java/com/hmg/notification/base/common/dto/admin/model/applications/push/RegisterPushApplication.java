package com.hmg.notification.base.common.dto.admin.model.applications.push;

import com.hmg.notification.base.common.dto.admin.model.applications.RegisterApplication;

public interface RegisterPushApplication extends RegisterApplication {

  UpdatePushPlatformApplicationApns apns();

  UpdatePushPlatformApplicationGcm gcm();

}
