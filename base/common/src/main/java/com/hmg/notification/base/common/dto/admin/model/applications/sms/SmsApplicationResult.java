package com.hmg.notification.base.common.dto.admin.model.applications.sms;

import com.hmg.notification.base.common.dto.admin.model.applications.ApplicationResult;
import java.util.UUID;

public interface SmsApplicationResult extends SmsApplication, ApplicationResult {

  UUID applicationId();

}
