package com.hmg.notification.base.common.utils;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import java.util.Map;

public class TemplateContentRenderUtils {

  private static final ObjectMapper objectMapper = JsonMapper.builder()
      .build();

  private TemplateContentRenderUtils() {
  }

  private static String render(String json, String key, String value) {
    if (value == null) {
      return json;
    }
    String jsonSafeValue = value.replace("\\", "\\\\").replace("\"", "\\\"");
    return json.replace("{{" + key + "}}", jsonSafeValue);
  }

  public static <T> T render(T content, Map<String, String> parameters, Class<T> clazz) {
    if (parameters == null || parameters.isEmpty()) {
      return content;
    }
    try {
      String json = objectMapper.writeValueAsString(content);
      for (var entry : parameters.entrySet()) {
        json = render(json, entry.getKey(), entry.getValue());
      }
      return objectMapper.readValue(json, clazz);
    } catch (JacksonException e) {
      throw new IllegalArgumentException("Failed to render content with parameters", e);
    }
  }

}