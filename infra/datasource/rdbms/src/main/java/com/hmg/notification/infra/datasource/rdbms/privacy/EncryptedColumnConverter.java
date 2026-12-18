package com.hmg.notification.infra.datasource.rdbms.privacy;

import io.micrometer.common.util.StringUtils;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.nio.charset.StandardCharsets;
import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.util.buf.HexUtils;
import org.springframework.stereotype.Component;

@Slf4j
@Converter
@Component
public class EncryptedColumnConverter implements AttributeConverter<String, byte[]> {

  private final CipherService cipherService;

  public EncryptedColumnConverter(CipherService cipherService) {
    this.cipherService = cipherService;
  }

  @Override
  public byte[] convertToDatabaseColumn(String plainText) {
    return encrypt(plainText);
  }

  @Override
  public String convertToEntityAttribute(byte[] dbData) {
    var decryptedText = decrypt(dbData);

    if (StringUtils.isNotBlank(decryptedText)) {
      return maskedDecrypt(decryptedText);
    }

    return decryptedText;
  }

  public String convertToDatabaseColumnHex(String plainText) {
    return HexUtils.toHexString(encrypt(plainText));
  }

  private byte[] encrypt(String plainText) {
    try {
      return plainText == null ?
          null
          : cipherService.encrypt(plainText.getBytes(StandardCharsets.UTF_8));
    } catch (IllegalBlockSizeException | BadPaddingException e) {
      log.error("Failed to encrypt column.", e);
      throw new EncryptedEntityException(e);
    }
  }

  private String decrypt(byte[] dbData) {
    try {
      return dbData == null ?
          null
          : new String(cipherService.decrypt(dbData), StandardCharsets.UTF_8);
    } catch (IllegalBlockSizeException | BadPaddingException e) {
      log.error("Failed to decrypt column.", e);
      throw new EncryptedEntityException(e);
    }
  }

  protected String maskedDecrypt(String decryptedText) {
    return decryptedText;
  }
}
