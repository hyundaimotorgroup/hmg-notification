package com.hmg.notification.integration.batch.billing.model.mapper;

import com.hmg.notification.integration.batch.billing.model.entity.BillingSegmentVoMeter;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.jdbc.core.RowMapper;

public class BillingSegmentCounterMapper implements RowMapper<BillingSegmentVoMeter> {

  private static final String COUNTER_UNIT_COLUMN = "counter_unit";
  private static final String COUNTER_COLUMN = "counter";
  private static final String PRE_CALCULATED_PRICE_COLUMN = "pre_calculated_price";
  private static final String COUNTRY_CODE_COLUMN = "country_code";

  public BillingSegmentVoMeter mapRow(ResultSet rs, int rowNum) throws SQLException {
    return new BillingSegmentVoMeter(
        rs.getString(COUNTER_UNIT_COLUMN),
        rs.getBigDecimal(COUNTER_COLUMN),
        rs.getBigDecimal(PRE_CALCULATED_PRICE_COLUMN),
        rs.getString(COUNTRY_CODE_COLUMN)
    );
  }

}
