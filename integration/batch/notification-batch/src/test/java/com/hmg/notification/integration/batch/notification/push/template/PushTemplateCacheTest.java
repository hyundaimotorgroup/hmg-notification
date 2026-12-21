package com.hmg.notification.integration.batch.notification.push.template;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.PhaseType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import com.hmg.notification.base.domain.admin.applications.model.dto.CreateApplicationDto;
import com.hmg.notification.base.domain.admin.applications.push.PushApplicationService;
import com.hmg.notification.base.domain.admin.applications.push.model.dto.PushApplicationDetailDto;
import com.hmg.notification.base.domain.admin.payer.VendorPayerService;
import com.hmg.notification.base.domain.admin.payer.model.dto.VendorPayerDetailDto;
import com.hmg.notification.base.domain.admin.product.ProductService;
import com.hmg.notification.base.domain.admin.product.model.dto.CreateProductDto;
import com.hmg.notification.base.domain.admin.product.model.dto.ProductDetailDto;
import com.hmg.notification.base.domain.push.template.PushTemplateService;
import com.hmg.notification.base.domain.push.template.model.dto.*;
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
class PushTemplateCacheTest extends AbstractBatchIntegrationTest {

  @Autowired
  private JobLauncherTestUtils jobLauncherTestUtils;

  @Autowired
  private JobRepositoryTestUtils jobRepositoryTestUtils;

  @Autowired
  private PushTemplateService pushTemplateService;

  @Autowired
  private StringRedisTemplate redisTemplate;

  @Autowired
  private SimpleCacheRepository simpleCacheRepository;

  @Autowired
  private ProductService productService;

  @Autowired
  private PushApplicationService pushApplicationService;

  @Autowired
  private DatabaseCleaner databaseCleaner;

  @Autowired
  private VendorPayerService vendorPayerService;

  private VendorPayerResult testVendorPayer;

  @BeforeEach
  public void setUp() {
    jobRepositoryTestUtils.removeJobExecutions();
    Objects.requireNonNull(redisTemplate.getConnectionFactory()).getConnection().serverCommands()
        .flushAll();
    databaseCleaner.cleanup();
    testVendorPayer = vendorPayerService.insert(new VendorPayerDetailDto(
        null, "Test Payer", VendorType.NHN, List.of(NotificationType.values()),
        "test-vendor-id", List.of(ApplicationRegion.values()), List.of(VendorRegion.values())));
  }

  @Test
  @DisplayName("Push Template 배치가 제대로 Payload를 저장해야 한다")
  @Rollback
  void pushTemplateCacheJobTest_Success(@Autowired Job templateCacheJob) throws Exception {
    // given
    ProductDetailDto savedProduct = createProduct(1);
    PushApplicationDetailDto savedApplication = createPushApplication(1, savedProduct.productId());

    PushTemplateEntryDetailDto savedTemplate = createPushTemplateEntry(1, savedProduct.productId(),
        savedApplication.applicationId());
    PushTemplatePayloadDetailDto savedPayload = createPushTemplatePayload(1,
        savedTemplate.entryId(), savedApplication.applicationId(), savedProduct.productId());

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

    String payloadKey =
        "templates:push:{" + savedPayload.productId() + "}:" + savedPayload.entryId();
    var payload = simpleCacheRepository.get(payloadKey, PushTemplateDetailDto.class);
    assertThat(payload.entryId()).isEqualTo(savedTemplate.entryId());
    assertThat(payload.localizedPayloads().get("ko").payloadId()).isEqualTo(
        savedPayload.payloadId());
  }

  @Test
  @DisplayName("Push Template 배치가 제대로 만료된 Payload를 삭제해야 한다")
  @Rollback
  void pushTemplateCacheJobInvalidTest_Success(@Autowired Job templateCacheJob) throws Exception {
    // given
    ProductDetailDto savedProduct = createProduct(1);
    PushApplicationDetailDto savedApplication = createPushApplication(1, savedProduct.productId());
    PushTemplateEntryDetailDto savedTemplate1 = createPushTemplateEntry(1, savedProduct.productId(),
        savedApplication.applicationId());
    PushTemplateEntryDetailDto savedTemplate2 = createPushTemplateEntry(2, savedProduct.productId(),
        savedApplication.applicationId());
    PushTemplatePayloadDetailDto savedPayload1 = createPushTemplatePayload(1,
        savedTemplate1.entryId(), savedApplication.applicationId(), savedProduct.productId());
    PushTemplatePayloadDetailDto savedPayload2 = createPushTemplatePayload(2,
        savedTemplate2.entryId(), savedApplication.applicationId(), savedProduct.productId());

    this.jobLauncherTestUtils.setJob(templateCacheJob);

    var startTime = ZonedDateTime.now()
        .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    JobParameters jobParameter = new JobParametersBuilder()
        .addString("startTime", startTime)
        .addLong("chunkSize", 10L)
        .toJobParameters();

    // when
    pushTemplateService.disable(savedTemplate1.entryId(), savedApplication.applicationId());
    JobExecution jobExecution = jobLauncherTestUtils.launchJob(jobParameter);

    // then
    Assertions.assertThat(jobExecution.getExitStatus().getExitCode()).isEqualTo("COMPLETED");

    Set<String> keys = redisTemplate.keys("*");
    Assertions.assertThat(keys).hasSize(1);

    String payloadKey =
        "templates:push:{" + savedPayload2.productId() + "}:" + savedPayload2.entryId();
    var payload = simpleCacheRepository.get(payloadKey, PushTemplateDetailDto.class);
    assertThat(payload.entryId()).isEqualTo(savedTemplate2.entryId());
    assertThat(payload.localizedPayloads().get("ko").payloadId()).isEqualTo(
        savedPayload2.payloadId());
  }

  private ProductDetailDto createProduct(int seq) {
    CreateProductDto newProduct = CreateProductDto.builder()
        .name("test_" + seq)
        .phase(PhaseType.DEV)
        .description("test_" + seq)
        .build();
    return productService.create(newProduct);
  }

  private PushApplicationDetailDto createPushApplication(int seq, UUID productId) {
    CreateApplicationDto applicationDto = CreateApplicationDto.builder()
        .productId(productId)
        .description("application description")
        .phase(PhaseType.DEV)
        .name("application_" + seq)
        .vendorPayer(testVendorPayer)
        .build();
    return pushApplicationService.create(applicationDto);
  }

  private PushTemplateEntryDetailDto createPushTemplateEntry(int seq, UUID productId,
      UUID applicationId) {
    CreatePushTemplateDto result = CreatePushTemplateDto.builder()
        .productId(productId)
        .name("push entry_" + seq)
        .description("description")
        .applicationId(applicationId)
        .defaultLocale("ko")
        .build();
    return pushTemplateService.create(result);
  }

  private PushTemplatePayloadDetailDto createPushTemplatePayload(int seq, UUID entryId,
      UUID applicationId, UUID productId) {
    CreatePushTemplatePayloadDto result = CreatePushTemplatePayloadDto.builder()
        .productId(productId)
        .locale("ko")
        .apnsPayload("apnsPayload_" + seq)
        .applicationId(applicationId)
        .entryId(entryId)
        .defaultPayload("defaultPayload_" + seq)
        .gcmPayload("gcmPayload_" + seq)
        .build();
    return pushTemplateService.createPayload(result);
  }
}
