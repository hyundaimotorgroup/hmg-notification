package com.hmg.notification.integration.api.push.model.communication.template;

import org.hibernate.validator.constraints.Length;
import org.springframework.validation.annotation.Validated;

@Validated
public record UpdateTokenRequest(
    @Length(max = 7, message = "[Request Body] length of {locale} must be smaller than 7")
    String locale,
    @Length(max = 127, message = "[Request Body] {osVersion} of locale must be smaller than 127")
    String osVersion,
    @Length(max = 127, message = "[Request Body] {appVersion} of locale must be smaller than 127")
    String appVersion) {

}
