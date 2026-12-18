package com.hmg.notification.base.common.dto.admin.model.applications.email;

import com.hmg.notification.base.common.dto.admin.model.applications.CreateApplication;
import com.hmg.notification.base.common.dto.admin.model.applications.RegisterApplication;
import java.util.UUID;

public interface RegisterEmailApplication extends RegisterApplication {

  String fromEmail();

  String fromName();

  String fromArn();

  UpdateEmailApplicationFrom toUpdateFrom(UUID applicationId);

  Boolean isDomainOnly();

}
