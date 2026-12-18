package com.hmg.notification.base.web.auth.model;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import java.util.Set;
import java.util.UUID;
import lombok.Builder;
import lombok.ToString;

@ToString
@Builder
public class RequestBoundForApi extends RequestBinding {

  private final UUID productId;
  private final UUID applicationId;
  private final ApplicationRegion region;
  private final Boolean isApi;
  private final Set<String> sectors;

  @Override
  public boolean isApi() {
    return isApi;
  }

  @Override
  public UUID productId() {
    return this.productId;
  }

  @Override
  public UUID applicationId() {
    return this.applicationId;
  }

  @Override
  public ApplicationRegion region() {
    return this.region;
  }

  @Override
  public Set<String> sectors() {
    return this.sectors;
  }
}
