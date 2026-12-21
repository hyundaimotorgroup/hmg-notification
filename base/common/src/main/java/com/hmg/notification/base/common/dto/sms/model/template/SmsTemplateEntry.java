package com.hmg.notification.base.common.dto.sms.model.template;

import com.hmg.notification.base.common.dto.admin.model.resource.sector.SectoredResourceRepresentative;
import java.util.UUID;

public interface SmsTemplateEntry extends SectoredResourceRepresentative {

  UUID entryId();

  UUID productId();

  String name();

  String description();

  Boolean enabled();
}
