package com.hmg.notification.base.domain.kakaotalk.template.model.entity;

import com.hmg.notification.base.common.dto.kakaotalk.enumerate.TemplateRegistrationStatus;
import com.hmg.notification.base.domain.kakaotalk.template.model.dto.KakaotalkTemplateDetailDto;
import java.time.ZonedDateTime;
import java.util.UUID;

public interface KakaotalkTemplateEntitySimple {

  UUID getId();

  UUID getApplicationId();

  UUID getProductId();

  String getName();

  String getTemplateCode();

  String getChannelId();

  TemplateRegistrationStatus getRegistrationStatus();

  ZonedDateTime getCreatedAt();

  ZonedDateTime getUpdatedAt();

  default KakaotalkTemplateDetailDto toDetailDto() {
    return KakaotalkTemplateDetailDto.simple(
        getId(),
        getApplicationId(),
        getProductId(),
        getName(),
        getTemplateCode(),
        getChannelId(),
        getRegistrationStatus(),
        getCreatedAt(),
        getUpdatedAt()
    );
  }
}
