package com.hmg.notification.base.common.dto.push.model.template;

import com.hmg.notification.base.common.dto.admin.model.resource.sector.SectoredResourceRepresentative;
import java.util.Set;
import java.util.UUID;

public interface PushTemplateEntry extends SectoredResourceRepresentative {

  UUID entryId();

  UUID productId();

  UUID applicationId();

  String name();

  String description();

  String defaultLocale();

  Boolean isBasicMode();

  Set<String> tags();
}
