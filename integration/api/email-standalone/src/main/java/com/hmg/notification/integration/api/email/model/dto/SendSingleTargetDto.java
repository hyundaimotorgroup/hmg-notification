package com.hmg.notification.integration.api.email.model.dto;

import com.hmg.notification.base.common.dto.email.model.send.EmailSendSingleTarget;
import java.util.Map;
import lombok.Builder;

@Builder
public record SendSingleTargetDto(String email, String name, String localPart, Map<String, String> parameters)
    implements EmailSendSingleTarget {

}
