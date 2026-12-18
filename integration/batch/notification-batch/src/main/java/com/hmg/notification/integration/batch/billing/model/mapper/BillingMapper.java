package com.hmg.notification.integration.batch.billing.model.mapper;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.BillingType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.integration.batch.billing.model.entity.BillingVo;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.jdbc.core.RowMapper;

public class BillingMapper implements RowMapper<BillingVo> {

  private static final String ID_COLUMN = "id";
  private static final String PRODUCT_ID_COLUMN = "product_id";
  private static final String APPLICATION_ID_COLUMN = "application_id";
  private static final String BILLING_KEY_COLUMN = "billing_key";
  private static final String REGION_COLUMN = "region";
  private static final String VENDOR_COLUMN = "vendor";
  private static final String APPLICATION_TYPE_COLUMN = "application_type";
  private static final String BILLING_TYPE_COLUMN = "billing_type";
  private static final String COUNTRY_CODE_COLUMN = "country_code";
  private static final String COUNTER_UNIT_COLUMN = "counter_unit";
  private static final String COUNTER_COLUMN = "counter";
  private static final String PRICE_COLUMN = "price";
  private static final String CURRENCY_COLUMN = "currency";
  private static final String BILLING_YEAR_COLUMN = "billing_year";
  private static final String BILLING_MONTH_COLUMN = "billing_month";

  @Override
  public BillingVo mapRow(ResultSet rs, int rowNum) throws SQLException {
    return new BillingVo(
        rs.getLong(ID_COLUMN),
        UUID.fromString(rs.getString(PRODUCT_ID_COLUMN)),
        UUID.fromString(rs.getString(APPLICATION_ID_COLUMN)),
        rs.getString(BILLING_KEY_COLUMN),
        EnumUtils.getEnumIgnoreCase(ApplicationRegion.class, rs.getString(REGION_COLUMN)),
        EnumUtils.getEnumIgnoreCase(VendorType.class, rs.getString(VENDOR_COLUMN)),
        EnumUtils.getEnumIgnoreCase(ApplicationType.class, rs.getString(APPLICATION_TYPE_COLUMN)),
        EnumUtils.getEnumIgnoreCase(BillingType.class, rs.getString(BILLING_TYPE_COLUMN)),
        rs.getString(COUNTRY_CODE_COLUMN),
        rs.getString(COUNTER_UNIT_COLUMN),
        rs.getBigDecimal(COUNTER_COLUMN),
        rs.getBigDecimal(PRICE_COLUMN),
        rs.getString(CURRENCY_COLUMN),
        rs.getInt(BILLING_YEAR_COLUMN),
        rs.getInt(BILLING_MONTH_COLUMN));
  }
}
