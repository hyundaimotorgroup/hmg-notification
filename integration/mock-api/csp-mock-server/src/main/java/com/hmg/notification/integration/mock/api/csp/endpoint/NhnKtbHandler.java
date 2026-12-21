package com.hmg.notification.integration.mock.api.csp.endpoint;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
public class NhnKtbHandler {

  @Value("classpath:mock-response/send-raw-alimtalk-single.json")
  private Resource sendRawAlimtalkSingleResponse;

  public Mono<ServerResponse> sendRawAlimtalkSingle(ServerRequest request) {
    return ServerResponse.ok()
        .contentType(MediaType.APPLICATION_JSON)
        .body(BodyInserters.fromResource(sendRawAlimtalkSingleResponse));
  }
}
