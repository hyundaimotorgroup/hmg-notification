package com.hmg.notification.integration.batch.notification.auth;

import static org.assertj.core.api.Assertions.assertThat;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.PhaseType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.dto.admin.model.applications.kakaotalk.KakaotalkApplicationResult;
import com.hmg.notification.base.domain.admin.applications.kakaotalk.KakaotalkApplicationService;
import com.hmg.notification.base.domain.admin.applications.model.dto.CreateApplicationDto;
import com.hmg.notification.base.domain.admin.payer.model.dto.VendorPayerDetailDto;
import com.hmg.notification.base.domain.admin.product.ProductService;
import com.hmg.notification.base.domain.admin.product.model.dto.ApiKeyDetailDto;
import com.hmg.notification.base.domain.admin.product.model.dto.CreateProductDto;
import com.hmg.notification.base.domain.admin.product.model.dto.ProductDetailDto;
import com.hmg.notification.infra.datasource.redis.SimpleCacheRepository;
import com.hmg.notification.integration.batch.config.AbstractBatchIntegrationTest;
import com.hmg.notification.integration.batch.config.AwsTestConfig;
import com.hmg.notification.integration.batch.config.BatchTestConfig;
import com.hmg.notification.integration.batch.config.DatabaseCleaner;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.ExitStatus;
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

@SpringBatchTest
@SpringBootTest(properties = {"spring.batch.job.name=apiKeyCacheJob"})
@SpringJUnitConfig(classes = {AwsTestConfig.class, BatchTestConfig.class})
public class ApiKeyCacheStepTest extends AbstractBatchIntegrationTest {

  @Autowired
  private JobLauncherTestUtils jobLauncherTestUtils;

  @Autowired
  private JobRepositoryTestUtils jobRepositoryTestUtils;

  @Autowired
  private StringRedisTemplate redisTemplate;

  @Autowired
  private SimpleCacheRepository simpleCacheRepository;

  @Autowired
  private ProductService productService;

  @Autowired
  private DatabaseCleaner databaseCleaner;

  @Autowired
  private KakaotalkApplicationService applicationService;

  @BeforeEach
  public void setUp() {
    jobRepositoryTestUtils.removeJobExecutions();
    Objects.requireNonNull(redisTemplate.getConnectionFactory()).getConnection().serverCommands()
        .flushAll();
    databaseCleaner.cleanup();
  }

  @Test
  @DisplayName("API Key 캐싱 배치 정상 동작 후 캐시에 저장되어야 한다.")
  @Rollback
  void apiKeyCacheJob_Success(@Autowired Job apiKeyCacheJob)
      throws Exception {
    // given
    ProductDetailDto savedProduct = createProduct(1);
    KakaotalkApplicationResult application = createApplication(1, savedProduct.productId());
    UUID savedApiKey = createApiKey(savedProduct.productId(), application.applicationId());
    enableApiKey(savedProduct.productId(), savedApiKey);

    this.jobLauncherTestUtils.setJob(apiKeyCacheJob);

    var startTime = ZonedDateTime.now().minusDays(1)
        .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    JobParameters jobParameter = new JobParametersBuilder()
        .addString("startTime", startTime)
        .addLong("chunkSize", 10L)
        .toJobParameters();

    // when
    JobExecution jobExecution = jobLauncherTestUtils.launchJob(jobParameter);

    // then
    assertThat(jobExecution.getExitStatus().getExitCode()).isEqualTo("COMPLETED");

    Set<String> keys = redisTemplate.keys("auth:*");
    assertThat(keys).hasSize(1);

    String apiKeyCacheKey = "auth:" + savedApiKey;
    ApiKeyDetailDto cachedApiKey = simpleCacheRepository.get(apiKeyCacheKey, ApiKeyDetailDto.class);
    assertThat(cachedApiKey.apiKey()).isEqualTo(savedApiKey);
  }

  @Test
  @DisplayName("API Key 캐싱 배치 동작 시 disabled 상태의 API Key는 캐시에서 제외한다.")
  @Rollback
  void apiKeyTemplateCacheJobIncludeDisabledTest_Success(
      @Autowired Job apiKeyCacheJob) throws Exception {
    // given
    ProductDetailDto savedProduct = createProduct(1);
    KakaotalkApplicationResult application1 = createApplication(1, savedProduct.productId());
    KakaotalkApplicationResult application2 = createApplication(2, savedProduct.productId());
    UUID savedApiKey1 = createApiKey(savedProduct.productId(), application1.applicationId());
    enableApiKey(savedProduct.productId(), savedApiKey1);
    UUID savedApiKey2 = createApiKey(savedProduct.productId(),
        application2.applicationId()); // remain disabled status of apiKey2

    this.jobLauncherTestUtils.setJob(apiKeyCacheJob);

    var startTime = ZonedDateTime.now().minusDays(1)
        .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    JobParameters jobParameter = new JobParametersBuilder()
        .addString("startTime", startTime)
        .toJobParameters();

    // when
    JobExecution jobExecution = jobLauncherTestUtils.launchJob(jobParameter);

    // then
    Assertions.assertThat(jobExecution.getExitStatus().getExitCode())
        .isEqualTo(ExitStatus.COMPLETED.getExitCode());

    Set<String> keys = redisTemplate.keys("*");
    Assertions.assertThat(keys).hasSize(1);

    String apiKeyCacheKey1 = "auth:" + savedApiKey1;
    ApiKeyDetailDto cachedApiKey1 = simpleCacheRepository.get(apiKeyCacheKey1,
        ApiKeyDetailDto.class);
    assertThat(cachedApiKey1.apiKey()).isEqualTo(savedApiKey1);

    String apiKeyCacheKey2 = "auth:" + savedApiKey2;
    ApiKeyDetailDto cachedApiKey2 = simpleCacheRepository.get(apiKeyCacheKey2,
        ApiKeyDetailDto.class);
    assertThat(cachedApiKey2).isNull();
  }

  private ProductDetailDto createProduct(int seq) {
    CreateProductDto newProduct = CreateProductDto.builder()
        .name("test_" + seq)
        .phase(PhaseType.DEV)
        .description("test_" + seq)
        .build();
    return productService.create(newProduct);
  }

  private UUID createApiKey(UUID productId, UUID applicationId) {
    return productService.addApiKey(productId, applicationId);
  }

  private void enableApiKey(UUID productId, UUID apiKey) {
    productService.updateApiKeyState(productId, apiKey, true);
  }

  private KakaotalkApplicationResult createApplication(int seq, UUID productId) {
    CreateApplicationDto applicationDto = CreateApplicationDto.builder()
        .productId(productId)
        .name("application name_" + seq)
        .description("description name_" + seq)
        .phase(PhaseType.DEV)
        .vendorPayer(new VendorPayerDetailDto(
            0L,
            "NHN ICT Payer",
            VendorType.NHN,
            List.of(NotificationType.KAKAOTALK),
            "1234",
            List.of(ApplicationRegion.KR),
            List.of(VendorRegion.KR)))
        .build();

    return applicationService.createApplication(applicationDto);
  }
}
