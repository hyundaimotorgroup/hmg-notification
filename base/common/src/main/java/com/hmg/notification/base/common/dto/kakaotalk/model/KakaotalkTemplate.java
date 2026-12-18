package com.hmg.notification.base.common.dto.kakaotalk.model;

import com.hmg.notification.base.common.dto.admin.model.resource.sector.SectoredResourceRepresentative;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.TemplateRegistrationStatus;
import com.hmg.notification.base.common.dto.kakaotalk.template.TemplateComment;
import java.util.List;
import java.util.UUID;

public interface KakaotalkTemplate extends SectoredResourceRepresentative {

  UUID templateId();

  UUID applicationId();

  UUID productId();

  String name();

  String description();

  String templateCode();

  String channelId();

  String content();

  String imageUrl();

  String messageType();

  String emphasizeType();

  Boolean securityFlag();

  String categoryCode();

  TemplateRegistrationStatus registrationStatus();

  Boolean enabled();

  List<TemplateComment> comments();
}
