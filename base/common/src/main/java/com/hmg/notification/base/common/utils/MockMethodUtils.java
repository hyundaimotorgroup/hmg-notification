package com.hmg.notification.base.common.utils;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Slf4j
public class MockMethodUtils {

  public static final String MOCK_RETURN_VALUE_HEADER_NAME = "X-MOCK-RETURN-VALUE-DELAY-MS";
  public static final String MOCK_SERVER_CALL_HEADER_NAME = "X-MOCK-SERVER-CALL-ENABLED";

  public static int extractMockReturnValueHeader() {
    ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
    if (requestAttributes != null) {
      HttpServletRequest request = requestAttributes.getRequest();
      String header = request.getHeader(MOCK_RETURN_VALUE_HEADER_NAME);
      if (header == null) {
        return -1;
      }
      return Integer.parseInt(header);
    }
    return -1;
  }

  public static String extractMockServerCallHeader() {
    ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
    if (requestAttributes != null) {
      HttpServletRequest request = requestAttributes.getRequest();
      return request.getHeader(MOCK_SERVER_CALL_HEADER_NAME);
    }
    return null;
  }
}
