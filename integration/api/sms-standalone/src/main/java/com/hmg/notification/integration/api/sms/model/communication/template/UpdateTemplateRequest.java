package com.hmg.notification.integration.api.sms.model.communication.template;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.hmg.notification.base.common.constraints.annotation.ByteSize;
import com.hmg.notification.base.common.constraints.annotation.ConditionalNotBlank;
import com.hmg.notification.base.common.constraints.annotation.ConditionalNotBlanks;
import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsDeliveryType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.Objects;
import java.util.Set;

@ConditionalNotBlanks({
    @ConditionalNotBlank(message = "[Request Body] {title} must be given if type is LMS or MMS", conditionalField = "type", conditionalValues = {
        "LMS", "MMS"}, notBlankRequiredField = "title"),
    @ConditionalNotBlank(message = "[Request Body] {advertisementOptOutSettingId} must be given if deliveryType is ADVERTISEMENT", conditionalField = "deliveryType", conditionalValues = {
        "ADVERTISEMENT"}, notBlankRequiredField = "advertisementOptOutSettingId")})
public record UpdateTemplateRequest(
    @NotBlank(message = "[Request Body] {name} must be given")
    @ByteSize(value = 100, message = "[Request Body] byte size of {name} must be less than 100 bytes")
    String name,
    @ByteSize(value = 1000, message = "[Request Body] byte size of {description} must be less than 1000 bytes")
    String description,
    String title,
    @NotBlank(message = "[Request Body] {body} must be given") String body,
    @Enum(message = "[Request Body] {type} must be on of SMS, LMS, MMS", clazz = SmsType.class) String type,
    Set<@NotNull(message = "[Request Body] element of {attachmentIds} must be given") @Positive(message = "[Request Body] element of {attachmentIds} must be positive") Integer> attachmentIds,
    @Enum(message = "[Request Body] {deliveryType} must be on of GENERAL, ADVERTISEMENT", clazz = SmsDeliveryType.class, setDefaultValue = true)
    @JsonSetter(nulls = Nulls.SKIP) String deliveryType,
    Long advertisementOptOutSettingId) {

    public UpdateTemplateRequest(
        final String name,
        final String description,
        final String title,
        final String body,
        final String type,
        final Set<Integer> attachmentIds,
        final String deliveryType,
        final Long advertisementOptOutSettingId) {
        this.name = name;
        this.description = description;
        this.title = title;
        this.body = body;
        this.type = type;
        this.attachmentIds = attachmentIds;
        this.deliveryType = Objects.isNull(deliveryType) ?
                            SmsDeliveryType.GENERAL.name() :
                            deliveryType;
        this.advertisementOptOutSettingId = advertisementOptOutSettingId;
    }

}
