package com.hmg.notification.base.domain.email.template.model.dto;

import com.hmg.notification.base.common.dto.email.enumerate.EmailDeliveryType;
import java.util.UUID;
import lombok.Builder;

@Builder
public record CreateTemplatePayloadDto(
    UUID productId, UUID entryId, EmailDeliveryType deliveryType, String subject, String text,
    String html) {

}
