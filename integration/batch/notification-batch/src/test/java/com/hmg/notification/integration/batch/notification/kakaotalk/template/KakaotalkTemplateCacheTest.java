package com.hmg.notification.integration.batch.notification.kakaotalk.template;

import com.hmg.notification.base.common.dto.admin.enumerate.PhaseType;
import com.hmg.notification.base.common.dto.admin.model.applications.kakaotalk.KakaotalkApplicationResult;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.EmphasizeType;
import com.hmg.notification.base.common.dto.kakaotalk.model.KakaotalkTemplateResult;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import com.hmg.notification.base.domain.admin.applications.kakaotalk.KakaotalkApplicationService;
import com.hmg.notification.base.domain.admin.applications.model.dto.CreateApplicationDto;
import com.hmg.notification.base.domain.admin.payer.VendorPayerService;
import com.hmg.notification.base.domain.admin.payer.model.dto.VendorPayerDetailDto;
import com.hmg.notification.base.domain.admin.product.ProductService;
import com.hmg.notification.base.domain.admin.product.model.dto.CreateProductDto;
import com.hmg.notification.base.domain.admin.product.model.dto.ProductDetailDto;
import com.hmg.notification.base.domain.kakaotalk.template.KakaotalkTemplateService;
import com.hmg.notification.base.domain.kakaotalk.template.model.dto.CreateKakaotalkTemplateDto;
import com.hmg.notification.base.domain.kakaotalk.template.model.dto.KakaotalkTemplateDetailDto;
import com.hmg.notification.base.domain.kakaotalk.template.model.dto.SafeSearchTemplateDto;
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
public class KakaotalkTemplateCacheTest extends AbstractBatchIntegrationTest {

  @Autowired
  private JobLauncherTestUtils jobLauncherTestUtils;

  @Autowired
  private JobRepositoryTestUtils jobRepositoryTestUtils;

  @Autowired
  private KakaotalkTemplateService kakaotalkTemplateService;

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
  @DisplayName("Kakaotalk Template 배치가 제대로 Entry, Payload를 저장해야 한다")
  @Rollback
  void kakaotalkTemplateCacheJob_Success(@Autowired Job templateCacheJob)
      throws Exception {
    // given
    ProductDetailDto savedProduct = createProduct(1);
    KakaotalkApplicationResult application = createApplication(1, savedProduct.productId());
    KakaotalkTemplateResult template = createTemplate(1, savedProduct.productId(),
        application.applicationId());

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
        "templates:kakaotalk:{" + savedProduct.productId() + "}:" + template.templateId();
    KakaotalkTemplateDetailDto payload = simpleCacheRepository.get(payloadKey,
        KakaotalkTemplateDetailDto.class);
    assertThat(payload.name()).isEqualTo(template.name());
  }

  @Test
  @DisplayName("Kakotalk Template 배치가 제대로 만료된 Entry, Payload를 삭제해야 한다")
  @Rollback
  void kakaotalkTemplateCacheJobInvalidTest_Success(
      @Autowired Job templateCacheJob) throws Exception {
    // given
    ProductDetailDto product1 = createProduct(1);
    ProductDetailDto product2 = createProduct(2);
    KakaotalkApplicationResult application1 = createApplication(1, product1.productId());
    KakaotalkApplicationResult application2 = createApplication(2, product2.productId());
    KakaotalkTemplateResult template1 = createTemplate(1, product1.productId(),
        application1.applicationId());
    KakaotalkTemplateResult template2 = createTemplate(2, product2.productId(),
        application2.applicationId());

    this.jobLauncherTestUtils.setJob(templateCacheJob);

    var startTime = ZonedDateTime.now()
        .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    JobParameters jobParameter = new JobParametersBuilder()
        .addString("startTime", startTime)
        .toJobParameters();

    // when
    kakaotalkTemplateService.disableTemplate(
        new SafeSearchTemplateDto(application1.applicationId(), template1.templateId(),
            product1.productId()));

    JobExecution jobExecution = jobLauncherTestUtils.launchJob(jobParameter);

    // then
    Assertions.assertThat(jobExecution.getExitStatus().getExitCode()).isEqualTo("COMPLETED");

    Set<String> keys = redisTemplate.keys("*");
    Assertions.assertThat(keys).hasSize(1);

    String payloadKey =
        "templates:kakaotalk:{" + product2.productId() + "}:" + template2.templateId();
    KakaotalkTemplateDetailDto payload = simpleCacheRepository.get(payloadKey,
        KakaotalkTemplateDetailDto.class);
    Assertions.assertThat(payload.name()).isEqualTo(template2.name());
  }

  private ProductDetailDto createProduct(int seq) {
    CreateProductDto newProduct = CreateProductDto.builder()
        .name("test_" + seq)
        .phase(PhaseType.DEV)
        .description("test_" + seq)
        .build();
    return productService.create(newProduct);
  }

  private KakaotalkApplicationResult createApplication(int seq, UUID productId) {
    CreateApplicationDto applicationDto = CreateApplicationDto.builder()
        .productId(productId)
        .name("application name_" + seq)
        .description("description name_" + seq)
        .phase(PhaseType.DEV)
        .vendorPayer(testVendorPayer)
        .build();
    return applicationService.createApplication(applicationDto);
  }

  private KakaotalkTemplateResult createTemplate(int seq, UUID productId, UUID applicationId) {
    CreateKakaotalkTemplateDto kakaotalkTemplateDto = CreateKakaotalkTemplateDto.of(applicationId,
        productId, "name_" + seq, "description_" + seq,
        "templateCode_" + seq, "channelId_" + seq,
        "content_" + seq, "messageType_" + seq,
        "emphasizeType_" + seq, EmphasizeType.NONE.name(),
        false, "category_" + seq);

    return kakaotalkTemplateService.create(kakaotalkTemplateDto, List.of(), null);
  }
}
