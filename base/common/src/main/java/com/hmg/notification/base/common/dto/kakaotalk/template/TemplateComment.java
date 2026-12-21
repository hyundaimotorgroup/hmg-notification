package com.hmg.notification.base.common.dto.kakaotalk.template;

import lombok.Builder;

@Builder
public record TemplateComment(
    Integer id,
    String content,
    String userName,
    String createdAt,
    String status
) {

}
