package com.hmg.notification.integration.batch.config;

import com.hmg.notification.integration.batch.quartz.*;
import org.quartz.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.quartz.autoconfigure.QuartzProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;
import org.springframework.scheduling.quartz.SpringBeanJobFactory;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.List;

@Configuration
@EnableConfigurationProperties(QuartzScheduleProperties.class)
@Profile("!test")
public class QuartzConfig {

    @Bean
    public SpringBeanJobFactory springBeanJobFactory(ApplicationContext applicationContext) {
        var jobFactory = new SpringBeanJobFactory();
        jobFactory.setApplicationContext(applicationContext);
        return jobFactory;
    }

    @Bean
    public SchedulerFactoryBean notificationBatchSchedulerFactoryBean(
            @Qualifier(BatchDatasourceConfig.BATCH_DATASOURCE) DataSource dataSource,
            SpringBeanJobFactory springBeanJobFactory,
            QuartzProperties quartzProperties,
            QuartzScheduleProperties quartzScheduleProperties) {

        var factory = new SchedulerFactoryBean();
        factory.setSchedulerName("notification-batch-scheduler");
        factory.setDataSource(dataSource);
        factory.setJobFactory(springBeanJobFactory);
        factory.setOverwriteExistingJobs(quartzProperties.isOverwriteExistingJobs());
        factory.setWaitForJobsToCompleteOnShutdown(quartzProperties.isWaitForJobsToCompleteOnShutdown());
        factory.setAutoStartup(quartzProperties.isAutoStartup());

        List<JobDetail> jobDetails = new ArrayList<>();
        List<Trigger> triggers = new ArrayList<>();

        addRegionalJob(jobDetails, triggers,
                TemplateCacheQuartzJob.class, "templateCacheJob", "templateCacheTrigger", quartzScheduleProperties.templateCache());
        addRegionalJob(jobDetails, triggers,
                SmsScheduledMessageQuartzJob.class, "smsScheduledMessageJob", "smsScheduledMessageTrigger", quartzScheduleProperties.smsScheduledMessage());
        addRegionalJob(jobDetails, triggers,
                EmailScheduledMessageQuartzJob.class, "emailScheduledMessageJob", "emailScheduledMessageTrigger", quartzScheduleProperties.emailScheduledMessage());
        addRegionalJob(jobDetails, triggers,
            PushScheduledMessageQuartzJob.class, "pushScheduledMessageJob", "pushScheduledMessageTrigger", quartzScheduleProperties.pushScheduledMessage());
        addRegionalJob(jobDetails, triggers,
                ApiKeyCacheQuartzJob.class, "apiKeyCacheJob", "apiKeyCacheTrigger", quartzScheduleProperties.apiKeyCache());
        addRegionalJob(jobDetails, triggers,
                BillingQuartzJob.class, "billingJob", "billingTrigger", quartzScheduleProperties.billing());

        factory.setJobDetails(jobDetails.toArray(JobDetail[]::new));
        factory.setTriggers(triggers.toArray(Trigger[]::new));

        return factory;
    }

    private <T extends Job> void addRegionalJob(
            List<JobDetail> details,
            List<Trigger> triggers,
            Class<T> jobClass,
            String jobName,
            String triggerName,
            QuartzScheduleProperties.JobScheduleConfig config) {
        addRegionalJob(details, triggers, jobClass, jobName, triggerName, config, new JobDataMap());
    }

    private <T extends Job> void addRegionalJob(
            List<JobDetail> details,
            List<Trigger> triggers,
            Class<T> jobClass,
            String jobName,
            String triggerName,
            QuartzScheduleProperties.JobScheduleConfig config,
            JobDataMap extraDataMap) {
        config.enabledRegionKeys().forEach(regionKey -> {
            Region region = Region.fromKey(regionKey);
            JobDetail jd = regionalJobDetail(jobClass, jobName, region, extraDataMap);
            details.add(jd);
            triggers.add(regionalTrigger(config.cron(), triggerName, jd));
        });
    }

    private <T extends Job> JobDetail regionalJobDetail(Class<T> jobClass, String jobName, Region region, JobDataMap extra) {
        return JobBuilder.newJob(jobClass)
                .withIdentity(jobName + "-" + region.getKey(), "batch")
                .usingJobData("region", region.getKey())
                .usingJobData(extra)
                .storeDurably()
                .build();
    }

    private Trigger regionalTrigger(String cron, String triggerName, JobDetail jobDetail) {
        String regionKey = jobDetail.getJobDataMap().getString("region");
        return TriggerBuilder.newTrigger()
                .forJob(jobDetail)
                .withIdentity(triggerName + "-" + regionKey, "batch")
                .withSchedule(CronScheduleBuilder.cronSchedule(cron))
                .build();
    }
}
