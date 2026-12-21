package com.hmg.notification.integration.batch.notification;

import com.hmg.notification.integration.batch.config.AbstractBatchIntegrationTest;
import com.hmg.notification.integration.batch.config.AwsTestConfig;
import com.hmg.notification.integration.batch.config.BatchTestConfig;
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
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

@SpringBatchTest
@SpringBootTest(properties = {"spring.batch.job.name=templateCacheJob"})
@SpringJUnitConfig(classes = {AwsTestConfig.class, BatchTestConfig.class})
class TemplateCacheTest extends AbstractBatchIntegrationTest {

  @Autowired
  private JobLauncherTestUtils jobLauncherTestUtils;

  @Autowired
  private JobRepositoryTestUtils jobRepositoryTestUtils;

  @BeforeEach
  void init() {
    jobRepositoryTestUtils.removeJobExecutions();
  }

  @Test
  @DisplayName("템플릿 캐싱 배치 작업이 동작하는지")
  void templateCacheJobTest_Success(@Autowired Job templateCacheJob) throws Exception {
    // given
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
    Assertions.assertThat(jobExecution.getExitStatus().getExitCode()).isEqualTo("COMPLETED");
  }
}
