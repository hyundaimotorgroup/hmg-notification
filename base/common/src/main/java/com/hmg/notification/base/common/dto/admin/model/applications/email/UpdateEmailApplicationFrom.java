package com.hmg.notification.base.common.dto.admin.model.applications.email;

import java.util.UUID;

public interface UpdateEmailApplicationFrom {

  UUID applicationId();

  String fromArn();

  String fromEmail();

  String fromName();

  Boolean isDomainOnly();
}
