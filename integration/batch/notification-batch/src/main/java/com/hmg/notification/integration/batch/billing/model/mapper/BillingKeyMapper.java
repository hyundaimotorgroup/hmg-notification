package com.hmg.notification.integration.batch.billing.model.mapper;

import com.hmg.notification.integration.batch.billing.model.entity.BillingKeyVo;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;
import org.springframework.jdbc.core.RowMapper;

public class BillingKeyMapper implements RowMapper<BillingKeyVo> {

  private static final String ID_COLUMN = "id";
  private static final String PRODUCT_ID_COLUMN = "product_id";
  private static final String BILLING_KEY_COLUMN = "billing_key";

  public BillingKeyVo mapRow(ResultSet rs, int rowNum) throws SQLException {
    return new BillingKeyVo(
        UUID.fromString(rs.getString(ID_COLUMN)),
        UUID.fromString(rs.getString(PRODUCT_ID_COLUMN)),
        rs.getString(BILLING_KEY_COLUMN));
  }

}
