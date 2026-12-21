package com.hmg.notification.infra.datasource.rdbms.converter;

import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.stream.Streams;

@Converter
public class NotificationListConverter implements
    AttributeConverter<List<NotificationType>, String> {

  @Override
  public String convertToDatabaseColumn(final List<NotificationType> ts) {
    return Streams.of(ts).map(Enum::name).collect(Collectors.joining(","));
  }

  @Override
  public List<NotificationType> convertToEntityAttribute(final String s) {
    return Arrays.stream(s.split(","))
        .map(val -> EnumUtils.getEnumIgnoreCase(NotificationType.class, val))
        .toList();
  }
}
