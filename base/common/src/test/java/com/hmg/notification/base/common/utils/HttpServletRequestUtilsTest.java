package com.hmg.notification.base.common.utils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.util.ContentCachingRequestWrapper;

class HttpServletRequestUtilsTest {

  private MockHttpServletRequest mockRequest;

  @BeforeEach
  void setUp() {
    mockRequest = new MockHttpServletRequest();
  }

  @Test
  void test_getParameterMap() {
    // Given
    Map<String, String[]> parameterMap = Map.of("key1", new String[]{"value1"});
    mockRequest.setParameters(parameterMap);

    // When
    Map<String, String> result = HttpServletRequestUtils.getParameterMap(mockRequest);

    // Then
    Assertions.assertThat(result.keySet())
        .isEqualTo(parameterMap.keySet());
    Assertions.assertThat(result.get("key1"))
        .isEqualTo(Arrays.deepToString(parameterMap.get("key1")));
  }

  @Test
  void test_getHeaderMap() {
    // Given
    mockRequest.addHeader("key1", "value1");

    // When
    Map<String, String> result = HttpServletRequestUtils.getHeaderMap(mockRequest);

    // Then
    Assertions.assertThat(result.keySet())
        .isEqualTo(new HashSet<>(Collections.list(mockRequest.getHeaderNames())));
    Assertions.assertThat(mockRequest.getHeader("key1"))
        .isEqualTo(result.get("key1"));
  }

  @Test
  void test_getBodyToString() throws IOException {
    // Given
    final String requestBody = "{\"message\": \"Hello, World!\"}";
    mockRequest.setContent(requestBody.getBytes(StandardCharsets.UTF_8));
    ContentCachingRequestWrapper requestWrapper = new ContentCachingRequestWrapper(mockRequest, Integer.MAX_VALUE);
    requestWrapper.getReader().readLine();

    // When
    String result = HttpServletRequestUtils.getBodyToString(requestWrapper);

    // Then
    Assertions.assertThat(result).isEqualTo(requestBody);
  }

}