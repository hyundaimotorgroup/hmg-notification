package com.hmg.notification.integration.api.sms.config.validator;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class SmsTypeConverter implements Converter<String, SmsType> {

  @Override
  public SmsType convert(String source) {
    return SmsType.fromString(source);
  }
}
