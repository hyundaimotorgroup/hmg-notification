package com.hmg.notification.infra.datasource.rdbms.converter;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.stream.Streams;

@Converter
public class VendorRegionListConverter implements
    AttributeConverter<List<VendorRegion>, String> {

  @Override
  public String convertToDatabaseColumn(final List<VendorRegion> ts) {
    return Streams.of(ts).map(Enum::name).collect(Collectors.joining(","));
  }

  @Override
  public List<VendorRegion> convertToEntityAttribute(final String s) {
    return Arrays.stream(s.split(","))
        .map(val -> EnumUtils.getEnumIgnoreCase(VendorRegion.class, val))
        .toList();
  }
}
