package com.hmg.notification.integration.api.email.model.communication.template;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.hmg.notification.base.common.constraints.annotation.ByteSize;
import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.dto.email.enumerate.EmailDeliveryType;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;

@Validated
public record RegisterRichTemplateRequest(
    @NotBlank(message = "[Request Body] {name} must be given") String name,
    String description,
    @Enum(message = "[Request Body] {deliveryType} must be one of (GENERAL, ADVERTISEMENT, AUTHENTICATION)", clazz = EmailDeliveryType.class, setDefaultValue = true)
    @JsonSetter(nulls = Nulls.SKIP)
    String deliveryType,
    @NotBlank(message = "[Request Body] {subject} must be given") String subject,
    @ByteSize(value = 1024*128, message = "[Request Body] byte size of {text} must be less than 128 KiB") String text,
    @ByteSize(value = 1024*128, message = "[Request Body] byte size of {html} must be less than 128 KiB")
    @NotBlank(message = "[Request Body] {isHtml} must be given") String html) {

  public RegisterRichTemplateRequest(String name, String description, String deliveryType,
      String subject, String text, String html) {
    this.name = name;
    this.description = description;
    this.deliveryType = deliveryType == null ? EmailDeliveryType.GENERAL.name() : deliveryType;
    this.subject = subject;
    this.html = html;
    this.text = text;
  }
}
