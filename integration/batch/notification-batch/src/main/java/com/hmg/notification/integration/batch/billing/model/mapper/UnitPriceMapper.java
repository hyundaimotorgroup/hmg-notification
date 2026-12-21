package com.hmg.notification.integration.batch.billing.model.mapper;

import com.hmg.notification.integration.batch.billing.model.entity.UnitPriceVo;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.jdbc.core.RowMapper;

public class UnitPriceMapper implements RowMapper<UnitPriceVo> {

  private static final String PRICE_COLUMN = "price";
  private static final String CURRENCY_COLUMN = "currency";

  public UnitPriceVo mapRow(ResultSet rs, int rowNum) throws SQLException {
    return new UnitPriceVo(
        rs.getBigDecimal(PRICE_COLUMN),
        rs.getString(CURRENCY_COLUMN));
  }
}
