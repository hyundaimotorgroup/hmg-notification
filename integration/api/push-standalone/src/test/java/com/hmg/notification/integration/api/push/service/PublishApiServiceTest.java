package com.hmg.notification.integration.api.push.service;

import static org.mockito.Mockito.mock;

import com.hmg.notification.backends.admin.AdminService;
import com.hmg.notification.backends.push.PushService;
import com.hmg.notification.backends.push.PushV2Service;
import com.hmg.notification.integration.api.push.model.dto.PushCommonPayloadDto;
import com.hmg.notification.integration.api.push.model.dto.PushPayloadDto;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

@Slf4j
public class PublishApiServiceTest {

  private final AdminService adminService;
  private final PushV2Service pushV2Service;
  private final PushService pushService;

  private final PublishApiService publishApiService;

  public PublishApiServiceTest() {
    adminService = mock(AdminService.class);
    pushService = mock(PushService.class);
    pushV2Service = mock(PushV2Service.class);

    publishApiService = new PublishApiService(adminService, pushService, pushV2Service, System.currentTimeMillis());
  }

  @Test
  public void makePayloadTest_Success() {
    // given
    var keys = new String[]{"wow", "foo"};

    // when
    var payload = PushPayloadDto.builder()
        .apnsPayload("{\"aps\":{\"alert\":{\"title\":\"wow\"}}}")
        .gcmPayload("{\"android\":{\"notification\":{\"body\":\"wow\"}}}")
        .defaultPayload("wow")
        .commonPayload(PushCommonPayloadDto.builder()
            .title("title")
            .body("body")
            .sound("sound")
            .badge("1")
            .build())
        .build();

    // then
    log.info("Payload: {}", pushV2Service.makePayload(payload, Map.of(), true));
  }
}
