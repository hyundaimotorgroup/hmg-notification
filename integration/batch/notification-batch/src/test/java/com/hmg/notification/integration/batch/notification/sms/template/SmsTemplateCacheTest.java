package com.hmg.notification.integration.batch.notification.sms.template;

import com.hmg.notification.base.common.dto.admin.enumerate.PhaseType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import com.hmg.notification.base.domain.admin.product.ProductService;
import com.hmg.notification.base.domain.admin.product.model.dto.CreateProductDto;
import com.hmg.notification.base.domain.admin.product.model.dto.ProductDetailDto;
import com.hmg.notification.base.domain.sms.template.SmsTemplateService;
import com.hmg.notification.base.domain.sms.template.model.dto.*;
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
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBatchTest
@SpringBootTest(properties = {"spring.batch.job.name=templateCacheJob"})
@SpringJUnitConfig(classes = {AwsTestConfig.class, BatchTestConfig.class})
class SmsTemplateCacheTest extends AbstractBatchIntegrationTest {

  @Autowired
  private JobLauncherTestUtils jobLauncherTestUtils;

  @Autowired
  private JobRepositoryTestUtils jobRepositoryTestUtils;

  @Autowired
  private SmsTemplateService smsTemplateService;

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
  @DisplayName("Sms Template 배치가 제대로 Entry, Payload를 저장해야 한다")
  @Rollback
  void smsTemplateCacheJobTest_Success(@Autowired Job templateCacheJob)
      throws Exception {
    // given
    ProductDetailDto savedProduct = createProduct(1);
    SmsTemplateEntryDetailDto savedTemplate = createSmsTemplateEntry(1, savedProduct.productId());
    SmsTemplatePayloadDetailDto savedPayload = createSmsTemplatePayload(1, savedProduct.productId(),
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

    var key = "templates:sms:{" + savedTemplate.productId() + "}:" + savedTemplate.entryId();
    var entry = simpleCacheRepository.get(key, SmsTemplateWithPayloadsDetailDto.class);
    assertThat(entry.name()).isEqualTo(savedTemplate.name());
  }

  @Test
  @DisplayName("Sms Template 배치가 제대로 만료된 Entry, Payload를 삭제해야 한다")
  @Rollback
  void smsTemplateCacheJobInvalidTest_Success(
      @Autowired Job templateCacheJob) throws Exception {
    // given
    ProductDetailDto savedProduct = createProduct(1);
    SmsTemplateEntryDetailDto savedTemplate1 = createSmsTemplateEntry(1, savedProduct.productId());
    SmsTemplateEntryDetailDto savedTemplate2 = createSmsTemplateEntry(2, savedProduct.productId());
    SmsTemplatePayloadDetailDto savedPayload1 = createSmsTemplatePayload(1,
        savedProduct.productId(), savedTemplate1.entryId());
    SmsTemplatePayloadDetailDto savedPayload2 = createSmsTemplatePayload(2,
        savedProduct.productId(), savedTemplate2.entryId());

    this.jobLauncherTestUtils.setJob(templateCacheJob);

    var startTime = ZonedDateTime.now()
        .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    JobParameters jobParameter = new JobParametersBuilder()
        .addString("startTime", startTime)
        .addLong("chunkSize", 10L)
        .toJobParameters();

    // when
    smsTemplateService.disableEntry(new SafeSearchByTemplateEntryIdsDto(savedProduct.productId(),
        List.of(savedTemplate1.entryId())));
    JobExecution jobExecution = jobLauncherTestUtils.launchJob(jobParameter);

    // then
    Assertions.assertThat(jobExecution.getExitStatus().getExitCode()).isEqualTo("COMPLETED");

    Set<String> keys = redisTemplate.keys("*");
    Assertions.assertThat(keys).hasSize(1);

    String entryKey =
        "templates:sms:{" + savedTemplate2.productId() + "}:" + savedTemplate2.entryId();
    var entry = simpleCacheRepository.get(entryKey,
        SmsTemplateWithPayloadsDetailDto.class);
    Assertions.assertThat(entry.name()).isEqualTo(savedTemplate2.name());
  }

  private ProductDetailDto createProduct(int seq) {
    CreateProductDto newProduct = CreateProductDto.builder()
        .name("test_" + seq)
        .phase(PhaseType.DEV)
        .description("test_" + seq)
        .build();
    return productService.create(newProduct);
  }

  private SmsTemplateEntryDetailDto createSmsTemplateEntry(int seq, UUID productId) {
    CreateSmsTemplateDto result = CreateSmsTemplateDto.builder()
        .name("sms entry_" + seq)
        .productId(productId)
        .description("description_" + seq)
        .build();

    return smsTemplateService.create(result);
  }

  private SmsTemplatePayloadDetailDto createSmsTemplatePayload(int seq, UUID productId,
      UUID entryId) {
    CreateSmsTemplatePayloadDto result = CreateSmsTemplatePayloadDto.builder()
        .productId(productId)
        .entryId(entryId)
        .title("title_" + seq)
        .body("body_" + seq)
        .type(SmsType.SMS)
        .build();

    return smsTemplateService.createPayload(result);
  }
}
