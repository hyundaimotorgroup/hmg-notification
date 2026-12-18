package com.hmg.notification.integration.api.send;

import com.hmg.notification.integration.api.send.config.AbstractIntegrationTest;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@Slf4j
@SpringBootTest
@ActiveProfiles(profiles = "test")
class HmgNotificationApplicationTests extends AbstractIntegrationTest {

  @Test
  void contextLoads() {
  }

}
