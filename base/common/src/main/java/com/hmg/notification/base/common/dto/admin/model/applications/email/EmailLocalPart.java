package com.hmg.notification.base.common.dto.admin.model.applications.email;

import java.time.ZonedDateTime;
import java.util.UUID;

public interface EmailLocalPart {

  UUID id();

  UUID applicationId();

  String localPart();

  String fromName();

}
