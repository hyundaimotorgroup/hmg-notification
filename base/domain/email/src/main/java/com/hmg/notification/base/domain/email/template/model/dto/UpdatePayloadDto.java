package com.hmg.notification.base.domain.email.template.model.dto;

import lombok.Builder;

@Builder
public record UpdatePayloadDto(String subject, String text, String html) {

}
