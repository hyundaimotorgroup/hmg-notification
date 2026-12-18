package com.hmg.notification.base.common.dto.admin.model.applications.email;

import com.hmg.notification.base.common.dto.admin.model.applications.Application;

public interface EmailApplication extends Application {

  String fromArn();

  String fromEmail();

  String fromName();

  Boolean isDomainOnly();

}
