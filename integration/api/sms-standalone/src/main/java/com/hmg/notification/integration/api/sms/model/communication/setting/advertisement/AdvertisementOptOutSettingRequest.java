package com.hmg.notification.integration.api.sms.model.communication.setting.advertisement;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsOptOutType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AdvertisementOptOutSettingRequest(
    @NotNull(message = "[Request Body] {advertisementSettingId} must be given") Long advertisementSettingId,
    @Enum(message = "[Request Body] {type} must be one of EXTERNAL, NHN", setDefaultValue = true, clazz = SmsOptOutType.class)
    @JsonSetter(nulls = Nulls.SKIP) String type,
    @NotNull(message = "[Request Body] {number} must be given") @NotBlank(message = "[Request Body] {number} must be given") String number) {

  public AdvertisementOptOutSettingRequest(
      final Long advertisementSettingId,
      final String type,
      final String number) {
    this.advertisementSettingId = advertisementSettingId;
    this.type = type == null ? SmsOptOutType.EXTERNAL.name() : type;
    this.number = number;
  }

}
