package com.hmg.notification.integration.mock.api.csp.endpoint;

import java.time.Duration;
import lombok.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

@Component
public class MockApiRouter {

  private final AwsSesHandler awsSesHandler;
  private final AwsSnsHandler awsSnsHandler;
  private final NhnSmsHandler nhnSmsHandler;
  private final NhnKtbHandler nhnKtbHandler;

  private final Duration delayDuration;

  public MockApiRouter(
      @NonNull AwsSesHandler awsSesHandler,
      @NonNull AwsSnsHandler awsSnsHandler,
      @NonNull NhnSmsHandler nhnSmsHandler,
      @NonNull NhnKtbHandler nhnKtbHandler,
      @NonNull @Value("${mock-api.delay-duration}") Duration delayDuration) {
    this.awsSesHandler = awsSesHandler;
    this.awsSnsHandler = awsSnsHandler;
    this.nhnSmsHandler = nhnSmsHandler;
    this.nhnKtbHandler = nhnKtbHandler;
    this.delayDuration = delayDuration;
  }

  @Bean
  public RouterFunction<ServerResponse> routerFunction() {
    return RouterFunctions.route()
        .POST("/", awsSnsHandler::handleRoot)
        .POST("/v2/email/outbound-emails", awsSesHandler::sendEmailSingle)
        .POST("/sms/v3.0/appKeys/{appKey}/sender/sms", nhnSmsHandler::sendSmsSingle)
        .POST("/alimtalk/v2.3/appkeys/{appkey}/raw-messages", nhnKtbHandler::sendRawAlimtalkSingle)
        .filter((request, next) -> next.handle(request).delayElement(delayDuration))
        .build();
  }
}
