package com.hmg.notification.base.web.auth.utils;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

@Slf4j
public class FilterResponseUtils {

  public static void createUnauthorizedErrorResponse(
      final HttpServletResponse response,
      final String body) {
    response.setStatus(HttpStatus.UNAUTHORIZED.value());
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    final PrintWriter writer;
    try {
      writer = response.getWriter();
    } catch (IOException e) {
      log.error("Failed to write unauthorized error response body; ", e);
      return;
    }
    writer.write(body);
    writer.flush();
  }

}
