package com.hmg.notification.infra.datasource.rdbms.privacy;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.util.buf.HexUtils;
import org.springframework.stereotype.Component;

@Slf4j
@Converter
@Component
public class HexStringColumnConverter implements AttributeConverter<String, byte[]> {

  @Override
  public byte[] convertToDatabaseColumn(String encryptedHexString) {
    return HexUtils.fromHexString(encryptedHexString);
  }

  @Override
  public String convertToEntityAttribute(byte[] dbData) {
    return HexUtils.toHexString(dbData);
  }
}
