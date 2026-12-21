package com.hmg.notification.base.common.utils;

import jakarta.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.web.util.ContentCachingRequestWrapper;

public class HttpServletRequestUtils {

  private HttpServletRequestUtils() {
  }

  public static Map<String, String> getParameterMap(HttpServletRequest request) {
    return request.getParameterMap()
        .entrySet()
        .stream()
        .collect(Collectors.toMap(Map.Entry::getKey, entry -> Arrays.deepToString(entry.getValue())));
  }

  public static Map<String, String> getHeaderMap(HttpServletRequest request) {
    return Collections.list(request.getHeaderNames())
        .stream()
        .collect(Collectors.toMap(key -> key, request::getHeader));
  }

  public static String getBodyToString(HttpServletRequest request) {
    ContentCachingRequestWrapper wrapper = (ContentCachingRequestWrapper) request;
    byte[] buf = wrapper.getContentAsByteArray();
    try {
      return new String(buf, request.getCharacterEncoding());
    } catch (UnsupportedEncodingException e) {
      return "Unsupported encoding";
    }
  }

}
