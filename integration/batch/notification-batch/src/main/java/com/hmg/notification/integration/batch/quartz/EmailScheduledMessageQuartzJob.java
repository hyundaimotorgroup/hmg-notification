package com.hmg.notification.integration.batch.quartz;

import com.hmg.notification.integration.batch.config.Region;
import com.hmg.notification.integration.batch.config.RegionContextHolder;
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
public class EmailScheduledMessageQuartzJob extends QuartzJobBean {

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    @Qualifier("emailScheduledMessageJob")
    private Job emailScheduledMessageJob;

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        String regionKey = context.getMergedJobDataMap().getString("region");
        Region region = Region.fromKey(regionKey);
        try {
            RegionContextHolder.setRegion(region);
            JobParameters params = new JobParametersBuilder()
                    .addString("startTime", ZonedDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME))
                    .addString("region", regionKey)
                    .addLong("chunkSize", 100L)
                    .toJobParameters();
            log.info("[EmailScheduledMessageQuartzJob] Launching emailScheduledMessageJob, region={}", regionKey);
            jobLauncher.run(emailScheduledMessageJob, params);
        } catch (Exception e) {
            throw new JobExecutionException(e);
        } finally {
            RegionContextHolder.clear();
        }
    }
}
