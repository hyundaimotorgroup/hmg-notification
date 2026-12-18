package com.hmg.notification.integration.api.push.model.communication.device;

import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.dto.push.enumerate.PlatformType;
import com.hmg.notification.base.common.dto.push.enumerate.PushCredentialType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.hibernate.validator.constraints.Length;
import org.springframework.validation.annotation.Validated;

@Validated
public record RegisterDeviceRequest(
    @Size(max = 10)
    List<@Length(max = 255,
        message = "[Request Body] length of {alias} must be between 5 and 255")
    @NotBlank(message = "[Request Body] {aliases} must be given") String> aliases,
    @NotBlank(message = "[Request Body] {token} must be given") String token,
    @Length(max = 7, message = "[Request Body] length of {locale} must be smaller than 7")
    String locale,
    @NotBlank(message = "[Request Body] {platform} must be given")
    @Enum(
        clazz = PlatformType.class,
        message =
            "[Request Body] {platform} must be one of IOS, IOS_SANDBOX or ANDROID with case insensitive")
    String platform,
    @NotBlank(message = "[Request Body] {deviceUuid} must be given") String deviceUuid,
    @Length(max = 63, message = "[Request Body] {model} of locale must be smaller than 63")
    String model,
    @Length(max = 15, message = "[Request Body] {os} of locale must be smaller than 15") String os,
    @Length(max = 127, message = "[Request Body] {osVersion} of locale must be smaller than 127")
    String osVersion,
    @Length(max = 127, message = "[Request Body] {appVersion} of locale must be smaller than 127")
    String appVersion,
    @Enum(
        clazz = PushCredentialType.class,
    message = "[Request Body] {pushCredential} must be one of FCM, APNS with case insensitive",
    setDefaultValue = true) String pushCredential) {

}
