package com.hmg.notification.base.common.dto.email.model.template;

import com.hmg.notification.base.common.dto.admin.model.resource.sector.SectoredResourceRepresentative;
import java.util.UUID;

public interface EmailTemplateEntry extends SectoredResourceRepresentative {

  UUID entryId();

  UUID productId();

  String name();

  String description();

  Boolean enabled();
}
