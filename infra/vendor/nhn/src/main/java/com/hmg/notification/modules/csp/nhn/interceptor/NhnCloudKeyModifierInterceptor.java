package com.hmg.notification.modules.csp.nhn.interceptor;

import com.hmg.notification.modules.csp.nhn.NhnCloudProperties;
import java.io.IOException;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpRequest;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

@Slf4j
public class NhnCloudKeyModifierInterceptor implements ClientHttpRequestInterceptor {

  private static final String X_SECRET_KEY = "X-Secret-Key";
  private static final String JSON_UTF8_VALUE = "application/json;charset=UTF-8";

  private final String secretKey;

  public NhnCloudKeyModifierInterceptor(final String secretKey) {
    this.secretKey = secretKey;
  }

  @Override
  public ClientHttpResponse intercept(
      HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
    var headers = request.getHeaders();
    headers.set(X_SECRET_KEY, secretKey);
    headers.set("Content-Type", JSON_UTF8_VALUE);
    headers.setAccept(List.of(MediaType.APPLICATION_JSON));

    String maskedUri = request.getURI().toString().replaceAll("/appKeys/[^/]+/", "/appKeys/****/");
    log.info("Request URL: {}", maskedUri);

    return execution.execute(request, body);
  }
}
