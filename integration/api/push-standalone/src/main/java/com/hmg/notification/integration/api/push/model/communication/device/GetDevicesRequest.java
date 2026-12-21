package com.hmg.notification.integration.api.push.model.communication.device;

import com.hmg.notification.base.common.constraints.annotation.Uuid;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestParam;

@Validated
public record GetDevicesRequest(
    @RequestParam(name = "deviceId", required = false) @Uuid(message = "[Query Parameter] {deviceId} must be UUID") String deviceId,
    @RequestParam(name = "alias", required = false) String alias,
    @RequestParam(name = "page") @NotNull(message = "[Query Parameter] {page} must be given") Integer page,
    @RequestParam(name = "size") @NotNull(message = "[Query Parameter] {size} must be given") Integer size
) {
  // TODO deviceId, alias - only one can be given

  @Hidden
  public boolean isSearchByDeviceId() {
    return deviceId != null;
  }

  @Hidden
  public boolean isSearchByAlias() {
    return alias != null;
  }
}
