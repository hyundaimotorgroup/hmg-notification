package com.hmg.notification.integration.api.sms.model.communication;

import com.hmg.notification.base.common.constraints.annotation.ConditionalNotBlank;
import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import jakarta.validation.constraints.NotBlank;


@ConditionalNotBlank(
    message = "[Request Body] {title} must be given if type is LMS or MMS",
    conditionalField = "type",
    conditionalValues = {"LMS", "MMS"},
    notBlankRequiredField = "title"
)
public record RegisterTemplateRequest(
    @NotBlank(message = "[Request Body] {name} must be given")
    String name,
    String description,
    String title,
    @NotBlank(message = "[Request Body] {body} must be given")
    String body,
    @Enum(message = "[Request Body] {type} must be on of SMS, LMS, MMS", clazz = SmsType.class)
    String type) {

}
