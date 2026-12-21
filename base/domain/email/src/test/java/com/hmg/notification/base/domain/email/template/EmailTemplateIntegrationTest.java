package com.hmg.notification.base.domain.email.template;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import com.hmg.notification.infra.datasource.rdbms.RdbmsConfig;
import com.hmg.notification.base.domain.email.record.EmailRecordService;
import jakarta.persistence.EntityManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

@Slf4j
@DataJpaTest
@AutoConfigureTestDatabase
@Import({RdbmsConfig.class, EmailRecordService.class})
public class EmailTemplateIntegrationTest {

  private final EmailTemplateService service;
  private final EntityManager entityManager;
  private final ObjectMapper objectMapper;

  public EmailTemplateIntegrationTest(
      @Autowired final EmailTemplateService emailTemplateService,
      @Autowired final EntityManager entityManager) {
    this.service = emailTemplateService;
    this.entityManager = entityManager;
    this.objectMapper = JsonMapper.builder().build();
  }
}
