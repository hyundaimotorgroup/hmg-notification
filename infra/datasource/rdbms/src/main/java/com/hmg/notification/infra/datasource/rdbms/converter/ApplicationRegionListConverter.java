package com.hmg.notification.infra.datasource.rdbms.converter;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.stream.Streams;

@Converter
public class ApplicationRegionListConverter implements
    AttributeConverter<List<ApplicationRegion>, String> {

  @Override
  public String convertToDatabaseColumn(final List<ApplicationRegion> ts) {
    return Streams.of(ts).map(Enum::name).collect(Collectors.joining(","));
  }

  @Override
  public List<ApplicationRegion> convertToEntityAttribute(final String s) {
    return Arrays.stream(s.split(","))
        .map(val -> EnumUtils.getEnumIgnoreCase(ApplicationRegion.class, val))
        .toList();
  }
}
