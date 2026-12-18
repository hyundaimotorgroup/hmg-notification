package com.hmg.notification.integration.batch.billing.jobs.billing;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.integration.batch.billing.jobs.BillingBatchJobParameter;
import com.hmg.notification.integration.batch.billing.model.entity.BillingSegmentVoKey;
import com.hmg.notification.integration.batch.billing.model.entity.BillingVo;
import com.hmg.notification.integration.batch.billing.model.mapper.BillingSegmentCounterMapper;
import com.hmg.notification.integration.batch.billing.model.mapper.UnitPriceMapper;
import java.math.BigDecimal;
import javax.sql.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Slf4j
@Configuration
public class BillingAggregationProcessorConfig {

  private static final String COUNTER_QUERY = /*language=SQL*/ """
      SELECT counter_unit, counter, pre_calculated_price, country_code
      FROM billing_segments
      WHERE product_id = UUID_TO_BIN(?)
        AND application_id = UUID_TO_BIN(?)
        AND billing_key = ?
        AND region = ?
        AND vendor = ?
        AND billing_type = ?
        AND counter_unit = ?
        AND segment LIKE ?
        AND status = 'SUCCESS'
      """;

  private static final String UNIT_PRICE_QUERY = /*language=SQL*/ """
      SELECT price, currency
      FROM unit_prices
      WHERE application_type = ?
        AND vendor = ?
        AND billing_type = ?
        AND applied_from <= ?
      ORDER BY applied_from DESC
      LIMIT 1;
      """;

  @Bean
  @StepScope
  public ItemProcessor<BillingSegmentVoKey, BillingVo> billingAggregationProcessor(
      final DataSource adminDataSource,
      final BillingBatchJobParameter billingBatchJobParameter) {
    final var template = new JdbcTemplate(adminDataSource);
    final var billingSegmentCounterMapper = new BillingSegmentCounterMapper();
    final var unitPriceMapper = new UnitPriceMapper();

    return key -> {
      BigDecimal counter = BigDecimal.ZERO;
      BigDecimal preCalculatetdPrice = BigDecimal.ZERO;
      String countryCode = null;
      final var billingSegmentEntityCounters = template.query(
          COUNTER_QUERY,
          billingSegmentCounterMapper,
          key.productId()
              .toString(),
          key.applicationId()
              .toString(),
          key.billingKey(),
          key.region()
              .toString(),
          key.vendor()
              .toString(),
          key.billingType()
              .toString(),
          key.counterUnit(),
          billingBatchJobParameter.datetimeAsSegmentQueryParam() + "%");
      for (final var billingSegmentEntityCounter : billingSegmentEntityCounters) {
        counter = billingSegmentEntityCounter.counter()
            .add(counter);
        if (billingSegmentEntityCounter.preCalculatedPrice() != null) {
          preCalculatetdPrice = billingSegmentEntityCounter.preCalculatedPrice()
              .add(preCalculatetdPrice);
        }
        countryCode = billingSegmentEntityCounter.countryCode();
      }
      final var unitPrice = template.queryForObject(
          UNIT_PRICE_QUERY,
          unitPriceMapper,
          key.applicationType()
              .toString(),
          key.vendor()
              .toString(),
          key.billingType()
              .toString(),
          billingBatchJobParameter.datetimeForQueryParam());
      if (unitPrice == null) {
        throw new IllegalStateException(
            "unit price is null; " + key + ", " + billingBatchJobParameter.datetimeForQueryParam());
      }
      return BillingVo.of(
          key,
          counter,
          key.counterUnit(),
          preCalculatetdPrice,
          unitPrice,
          countryCode == null ? "" : countryCode,
          billingBatchJobParameter.year(),
          billingBatchJobParameter.month());
    };
  }

}
