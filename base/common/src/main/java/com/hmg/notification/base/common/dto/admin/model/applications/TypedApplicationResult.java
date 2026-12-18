package com.hmg.notification.base.common.dto.admin.model.applications;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;

public interface TypedApplicationResult extends ApplicationResult {

  ApplicationType type();
}
