package com.hmg.notification.base.common.dto.admin.model.product;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;

public interface FullyQualifiedApiKeyResult extends ApiKeyResult {

  ApplicationRegion region();

  ApplicationType applicationType();

}
