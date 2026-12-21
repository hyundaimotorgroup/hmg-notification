package com.hmg.notification.base.common.dto.whatsapp.model.template;

import com.hmg.notification.base.common.dto.admin.model.resource.sector.SectoredResourceRepresentative;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateCategory;
import java.util.UUID;

public interface WhatsAppTemplateEntry extends SectoredResourceRepresentative {

  UUID id();

  UUID productId();

  UUID applicationId();

  String sender();

  String name();

  WhatsAppTemplateCategory category();

  Long businessAccountId();
}