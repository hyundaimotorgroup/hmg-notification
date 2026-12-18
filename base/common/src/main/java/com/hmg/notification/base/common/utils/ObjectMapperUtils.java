package com.hmg.notification.base.common.utils;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ObjectMapperUtils {

  public static final TypeReference<Map<String, String>> MAP_STRING_STRING = new TypeReference<>() {
  };

  private static final ObjectMapper staticObjectMapper = JsonMapper.builder()
      .build();

  public static String serializedToString(Object data) {
    try {
      return staticObjectMapper.writeValueAsString(data);
    } catch (JacksonException e) {
      log.debug("Can't serialize this value data: {}", data);
    }
    return null;
  }

  public static <T> T deserialize(TypeReference<T> typeReference, String data) {
    try {
      return staticObjectMapper.readValue(data, typeReference);
    } catch (JacksonException e) {
      log.error("Can't deserialize this value data: {}", data);
    }
    return null;
  }

}
