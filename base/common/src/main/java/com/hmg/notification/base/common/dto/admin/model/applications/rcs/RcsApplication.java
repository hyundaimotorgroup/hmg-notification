package com.hmg.notification.base.common.dto.admin.model.applications.rcs;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsSenderUseCase;
import java.util.UUID;

public interface RcsApplication {

  UUID productId();

  UUID applicationId();

  ApplicationRegion applicationRegion();

  String name();

  String description();

  Boolean enabled();

  String sender();

  String brand();

  RcsSenderUseCase useCase();

}
