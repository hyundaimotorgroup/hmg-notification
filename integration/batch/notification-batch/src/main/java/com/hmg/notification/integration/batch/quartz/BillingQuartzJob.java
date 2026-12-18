package com.hmg.notification.integration.batch.quartz;

import com.hmg.notification.integration.batch.billing.BillingBatchProperties;
import com.hmg.notification.integration.batch.billing.model.enumerate.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.quartz.QuartzJobBean;

@Slf4j
@DisallowConcurrentExecution
public class BillingQuartzJob extends QuartzJobBean {

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    @Qualifier("billingJob")
    private Job billingJob;

    @Autowired
    private BillingBatchProperties billingBatchProperties;

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        try {
            TimeUnit timeUnit = billingBatchProperties.timeUnit();
            JobParameters params = new JobParametersBuilder()
                    // datetime=null이면 BillingBatchJobParameter가 LocalDateTime.now()로 처리
                    .addString("timeUnit", timeUnit != null ? timeUnit.name() : TimeUnit.DAILY.name())
                    .addString("region", billingBatchProperties.region() != null ? billingBatchProperties.region().name() : "KR")
                    .addLong("run.id", System.currentTimeMillis())
                    .toJobParameters();
            log.info("[BillingQuartzJob] Launching billingJob with params={}", params);
            jobLauncher.run(billingJob, params);
        } catch (Exception e) {
            throw new JobExecutionException(e);
        }
    }
}
