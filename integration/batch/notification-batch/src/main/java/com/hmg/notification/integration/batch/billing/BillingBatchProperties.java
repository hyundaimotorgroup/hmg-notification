package com.hmg.notification.integration.batch.billing;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.integration.batch.billing.model.enumerate.TimeUnit;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("notification.batch.billing")
public record BillingBatchProperties(
        ApplicationRegion region,
        TimeUnit timeUnit) {

}
