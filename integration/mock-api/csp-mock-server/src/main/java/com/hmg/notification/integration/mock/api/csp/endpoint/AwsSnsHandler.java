package com.hmg.notification.integration.mock.api.csp.endpoint;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyExtractors;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class AwsSnsHandler {

  @Value("classpath:mock-response/register-push-token.xml")
  private Resource registerPushToken;

  @Value("classpath:mock-response/send-push-single.xml")
  private Resource sendPushSingleResponse;

  public Mono<ServerResponse> handleRoot(ServerRequest request) {
    return request.body(BodyExtractors.toFormData())
        .flatMap(this::handleRequest);
  }

  private Mono<ServerResponse> handleRequest(MultiValueMap<String, String> form) {
    final var action = form.getFirst("Action");
    if (action == null) {
      throw new RuntimeException("No action defined");
    }
    if (StringUtils.equalsIgnoreCase(action, "Publish")) {
      return ServerResponse.ok()
          .contentType(MediaType.APPLICATION_XML)
          .body(BodyInserters.fromResource(sendPushSingleResponse));
    } else if (StringUtils.equalsIgnoreCase(action, "CreatePlatformEndpoint")) {
      return ServerResponse.ok()
          .contentType(MediaType.APPLICATION_XML)
          .body(BodyInserters.fromResource(registerPushToken));
    } else {
      throw new RuntimeException("No such action");
    }
  }
}
