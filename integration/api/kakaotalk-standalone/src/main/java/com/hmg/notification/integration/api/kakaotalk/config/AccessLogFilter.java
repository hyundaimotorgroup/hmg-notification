package com.hmg.notification.integration.api.kakaotalk.config;

import com.hmg.notification.base.common.constant.LogConstant;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import net.logstash.logback.marker.Markers;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpMethod;
import org.springframework.web.filter.OncePerRequestFilter;

public class AccessLogFilter extends OncePerRequestFilter {

  private static final Logger accessLogger = LoggerFactory.getLogger("ACCESS_LOG");

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    long start = System.currentTimeMillis();
    String requestId = request.getHeader(LogConstant.TRACE_ID);
    if (StringUtils.isBlank(requestId)) {
      requestId = UUID.randomUUID().toString();
    }

    filterChain.doFilter(request, response);

    if (StringUtils.equalsIgnoreCase(request.getMethod(), HttpMethod.GET.name())
        && StringUtils.startsWithIgnoreCase(request.getRequestURI(), "/actuator")) {
      return;
    }
    long elapsed = System.currentTimeMillis() - start;

    OffsetDateTime requestedTime = Instant.ofEpochMilli(start).atOffset(ZoneOffset.UTC);
    Map<String, Object> fields = new LinkedHashMap<>();
    fields.put(LogConstant.TRACE_ID, requestId);
    fields.put("protocol", request.getProtocol());
    fields.put("method", request.getMethod());
    fields.put("status_code", response.getStatus());
    fields.put("requested_url", request.getMethod() + " " + request.getRequestURI() + " " + request.getProtocol());
    fields.put("requested_uri", request.getRequestURI());
    fields.put("remote_host", request.getRemoteAddr());
    fields.put("requested_time", requestedTime);
    fields.put("elapsed_time", elapsed);
    fields.put("request_content_length", request.getContentLength());
    fields.put("response_content_length", response.getBufferSize());
    fields.put("request_headers", extractHeaders(request));
    fields.put("response_headers", extractHeaders(response));
    if (accessLogger.isInfoEnabled()) {
      accessLogger.info(
          Markers.appendEntries(fields),
          "{} - [{}] \"{} {}\" {}",
          request.getRemoteAddr(), requestedTime, request.getMethod(), request.getRequestURI(), response.getStatus()
      );
    }
  }

  private static final java.util.Set<String> SENSITIVE_REQUEST_HEADERS = java.util.Set.of(
      "x-hmg-notification-api-key", "authorization", "cookie");

  private Map<String, String> extractHeaders(HttpServletRequest request) {
    return Collections.list(request.getHeaderNames()).stream()
        .filter(h -> !SENSITIVE_REQUEST_HEADERS.contains(h.toLowerCase()))
        .collect(Collectors.toMap(h -> h, request::getHeader, (a, b) -> b, LinkedHashMap::new));
  }

  private Map<String, String> extractHeaders(HttpServletResponse response) {
    return response.getHeaderNames().stream()
        .filter(h -> !"set-cookie".equalsIgnoreCase(h))
        .collect(Collectors.toMap(h -> h, response::getHeader, (a, b) -> b, LinkedHashMap::new));
  }
}