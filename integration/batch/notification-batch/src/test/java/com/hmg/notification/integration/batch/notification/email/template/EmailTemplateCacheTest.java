package com.hmg.notification.integration.batch.notification.email.template;

import com.hmg.notification.base.common.dto.admin.enumerate.PhaseType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailDeliveryType;
import com.hmg.notification.base.common.dto.email.model.template.EmailTemplateEntryResult;
import com.hmg.notification.base.domain.admin.product.ProductService;
import com.hmg.notification.base.domain.admin.product.model.dto.CreateProductDto;
import com.hmg.notification.base.domain.admin.product.model.dto.ProductDetailDto;
import com.hmg.notification.base.domain.email.template.EmailTemplateService;
import com.hmg.notification.base.domain.email.template.model.dto.*;
import com.hmg.notification.infra.datasource.redis.SimpleCacheRepository;
import com.hmg.notification.integration.batch.config.AbstractBatchIntegrationTest;
import com.hmg.notification.integration.batch.config.AwsTestConfig;
import com.hmg.notification.integration.batch.config.BatchTestConfig;
import com.hmg.notification.integration.batch.config.DatabaseCleaner;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.test.JobLauncherTestUtils;
import org.springframework.batch.test.JobRepositoryTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBatchTest
@SpringBootTest(properties = {"spring.batch.job.name=templateCacheJob"})
@SpringJUnitConfig(classes = {AwsTestConfig.class, BatchTestConfig.class})
class EmailTemplateCacheTest extends AbstractBatchIntegrationTest {

  @Autowired
  private JobLauncherTestUtils jobLauncherTestUtils;

  @Autowired
  private JobRepositoryTestUtils jobRepositoryTestUtils;

  @Autowired
  private EmailTemplateService emailTemplateService;

  @Autowired
  private StringRedisTemplate redisTemplate;

  @Autowired
  private SimpleCacheRepository simpleCacheRepository;

  @Autowired
  private ProductService productService;

  @Autowired
  private DatabaseCleaner databaseCleaner;

  @BeforeEach
  public void setUp() {
    jobRepositoryTestUtils.removeJobExecutions();
    Objects.requireNonNull(redisTemplate.getConnectionFactory()).getConnection().serverCommands()
        .flushAll();
    databaseCleaner.cleanup();
  }

  @Test
  @DisplayName("Email Template 배치가 제대로 Entry, Payload를 저장해야 한다")
  @Rollback
  void emailTemplateCacheJobTest_Success(@Autowired Job templateCacheJob)
      throws Exception {
    // given
    ProductDetailDto savedProduct = createProduct(1);
    EmailTemplateEntryResult savedTemplate = createEmailTemplate(1, savedProduct.productId());
    EmailTemplatePayloadDetailDto savedPayload = createEmailPayload(1, savedProduct.productId(),
        savedTemplate.entryId());

    this.jobLauncherTestUtils.setJob(templateCacheJob);

    var startTime = ZonedDateTime.now()
        .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    JobParameters jobParameter = new JobParametersBuilder()
        .addString("startTime", startTime)
        .addLong("chunkSize", 10L)
        .toJobParameters();

    // when
    JobExecution jobExecution = jobLauncherTestUtils.launchJob(jobParameter);

    // then
    assertThat(jobExecution.getExitStatus().getExitCode()).isEqualTo("COMPLETED");

    Set<String> keys = redisTemplate.keys("*");
    assertThat(keys).hasSize(1);

    String entryKey =
        "templates:email:{" + savedTemplate.productId() + "}:" + savedTemplate.entryId();
    EmailTemplateEntryPayloadsDetailDto entry = simpleCacheRepository.get(entryKey,
        EmailTemplateEntryPayloadsDetailDto.class);
    assertThat(entry.name()).isEqualTo(savedTemplate.name());
  }

  @Test
  @DisplayName("Email Template 배치가 제대로 만료된 Entry, Payload를 삭제해야 한다")
  @Rollback
  void emailTemplateCacheJobInvalidTest_Success(
      @Autowired Job templateCacheJob) throws Exception {
    // given
    ProductDetailDto savedProduct = createProduct(1);
    EmailTemplateEntryResult savedTemplate1 = createEmailTemplate(1, savedProduct.productId());
    EmailTemplateEntryResult savedTemplate2 = createEmailTemplate(2, savedProduct.productId());
    EmailTemplatePayloadDetailDto savedPayload1 = createEmailPayload(1, savedProduct.productId(),
        savedTemplate1.entryId());
    EmailTemplatePayloadDetailDto savedPayload2 = createEmailPayload(2, savedProduct.productId(),
        savedTemplate2.entryId());

    this.jobLauncherTestUtils.setJob(templateCacheJob);

    var startTime = ZonedDateTime.now()
        .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    JobParameters jobParameter = new JobParametersBuilder()
        .addString("startTime", startTime.toString())
        .addLong("chunkSize", 10L)
        .toJobParameters();

    // when
    emailTemplateService.disableEntry(
        new SafeSearchByTemplateEntryDto(savedProduct.productId(), savedTemplate1.entryId()));
    JobExecution jobExecution = jobLauncherTestUtils.launchJob(jobParameter);

    // then
    Assertions.assertThat(jobExecution.getExitStatus().getExitCode()).isEqualTo("COMPLETED");

    Set<String> keys = redisTemplate.keys("*");
    Assertions.assertThat(keys).hasSize(1);

    String key =
        "templates:email:{" + savedTemplate2.productId() + "}:" + savedTemplate2.entryId();
    var template = simpleCacheRepository.get(key,
        EmailTemplateEntryPayloadsDetailDto.class);
    Assertions.assertThat(template.name()).isEqualTo(savedTemplate2.name());
  }

  private ProductDetailDto createProduct(int seq) {
    CreateProductDto newProduct = CreateProductDto.builder()
        .name("test_" + seq)
        .phase(PhaseType.DEV)
        .description("test_" + seq)
        .build();
    return productService.create(newProduct);
  }

  private EmailTemplateEntryResult createEmailTemplate(int seq, UUID productId) {
    CreateEmailTemplateDto newTemplate = CreateEmailTemplateDto.builder()
        .productId(productId)
        .name("template_" + seq)
        .description("template description_" + seq)
        .build();

    return emailTemplateService.createTemplate(newTemplate);
  }

  private EmailTemplatePayloadDetailDto createEmailPayload(int seq, UUID productId, UUID entryId) {
    CreateTemplatePayloadDto payload = CreateTemplatePayloadDto.builder()
        .productId(productId)
        .entryId(entryId)
        .text("text_" + seq)
        .html("html_" + seq)
        .subject("subject_" + seq)
        .deliveryType(EmailDeliveryType.GENERAL)
        .build();
    return emailTemplateService.createPayload(payload);
  }
}
