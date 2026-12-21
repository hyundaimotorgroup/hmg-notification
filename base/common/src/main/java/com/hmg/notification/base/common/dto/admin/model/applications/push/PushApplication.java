package com.hmg.notification.base.common.dto.admin.model.applications.push;

import com.hmg.notification.base.common.dto.admin.model.applications.Application;

public interface PushApplication extends Application {

  String apnsAwsPlatformApplicationArn();

  String gcmAwsPlatformApplicationArn();

  Boolean apnsSandbox();

}
