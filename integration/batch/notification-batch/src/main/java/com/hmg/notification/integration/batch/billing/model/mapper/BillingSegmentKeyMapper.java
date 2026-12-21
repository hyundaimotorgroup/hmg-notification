package com.hmg.notification.integration.batch.billing.model.mapper;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.BillingType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.integration.batch.billing.model.entity.BillingSegmentVoKey;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.jdbc.core.RowMapper;

public class BillingSegmentKeyMapper implements RowMapper<BillingSegmentVoKey> {

  private static final String PRODUCT_ID_COLUMN = "product_id";
  private static final String APPLICATION_ID_COLUMN = "application_id";
  private static final String BILLING_KEY_COLUMN = "billing_key";
  private static final String REGION_COLUMN = "region";
  private static final String VENDOR_COLUMN = "vendor";
  private static final String APPLICATION_TYPE_COLUMN = "application_type";
  private static final String BILLING_TYPE_COLUMN = "billing_type";
  private static final String COUNTER_UNIT_COLUMN = "counter_unit";

  @Override
  public BillingSegmentVoKey mapRow(ResultSet rs, int rowNum) throws SQLException {
    return new BillingSegmentVoKey(
        UUID.fromString(rs.getString(PRODUCT_ID_COLUMN)),
        UUID.fromString(rs.getString(APPLICATION_ID_COLUMN)),
        rs.getString(BILLING_KEY_COLUMN),
        EnumUtils.getEnumIgnoreCase(ApplicationRegion.class, rs.getString(REGION_COLUMN)),
        EnumUtils.getEnumIgnoreCase(VendorType.class, rs.getString(VENDOR_COLUMN)),
        EnumUtils.getEnumIgnoreCase(ApplicationType.class, rs.getString(APPLICATION_TYPE_COLUMN)),
        EnumUtils.getEnumIgnoreCase(BillingType.class, rs.getString(BILLING_TYPE_COLUMN)),
        rs.getString(COUNTER_UNIT_COLUMN));
  }
}
