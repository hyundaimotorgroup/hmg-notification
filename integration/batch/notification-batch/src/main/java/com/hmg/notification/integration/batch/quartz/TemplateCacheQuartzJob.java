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

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@DisallowConcurrentExecution
public class TemplateCacheQuartzJob extends QuartzJobBean {

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    @Qualifier("templateCacheJob")
    private Job templateCacheJob;

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        String regionKey = context.getMergedJobDataMap().getString("region");
        Region region = Region.fromKey(regionKey);
        try {
            RegionContextHolder.setRegion(region);
            JobParameters params = new JobParametersBuilder()
                    .addString("startTime", ZonedDateTime.now(ZoneOffset.UTC).format(DateTimeFormatter.ISO_ZONED_DATE_TIME))
                    .addString("region", regionKey)
                    .addLong("chunkSize", 100L)
                    .toJobParameters();
            log.info("[TemplateCacheQuartzJob] Launching templateCacheJob, region={}", regionKey);
            jobLauncher.run(templateCacheJob, params);
        } catch (Exception e) {
            throw new JobExecutionException(e);
        } finally {
            RegionContextHolder.clear();
        }
    }
}
