package com.hmg.notification.integration.batch.quartz;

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

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@DisallowConcurrentExecution
public class ApiKeyCacheQuartzJob extends QuartzJobBean {

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    @Qualifier("apiKeyCacheJob")
    private Job apiKeyCacheJob;

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        try {
            JobParameters params = new JobParametersBuilder()
                    .addString("startTime", ZonedDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME))
                    .addLong("chunkSize", 100L)
                    .toJobParameters();
            log.info("[ApiKeyCacheQuartzJob] Launching apiKeyCacheJob");
            jobLauncher.run(apiKeyCacheJob, params);
        } catch (Exception e) {
            throw new JobExecutionException(e);
        }
    }
}
