package com.hmg.notification.base.web.auth.model;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import java.util.Set;
import java.util.UUID;

public abstract class RequestBinding {
  public abstract boolean isApi();
  
  public UUID applicationId() {
    return null;
  }

  public UUID productId() {
    return null;
  }

  public ApplicationRegion region() { return ApplicationRegion.KR; }

  public Set<String> sectors() {
    return Set.of(PredefinedSector.UNKNOWN.name());
  }

  public String projectCode() {
    return null;
  }

  public String siteCode() {
    return null;
  }
}
