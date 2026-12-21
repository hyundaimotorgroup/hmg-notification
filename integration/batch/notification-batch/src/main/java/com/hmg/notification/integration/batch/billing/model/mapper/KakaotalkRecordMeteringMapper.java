package com.hmg.notification.integration.batch.billing.model.mapper;

import com.hmg.notification.integration.batch.billing.model.entity.KakaotalkRecordMeteringVo;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;
import org.springframework.jdbc.core.RowMapper;

public class KakaotalkRecordMeteringMapper implements RowMapper<KakaotalkRecordMeteringVo> {

  private static final String PRODUCT_ID_COLUMN = "product_id";
  private static final String APPLICATION_ID_COLUMN = "application_id";
  private static final String TOTAL_COUNT_COLUMN = "total_count";

  public KakaotalkRecordMeteringVo mapRow(final ResultSet rs, final int rowNum) throws SQLException {
    return new KakaotalkRecordMeteringVo(
        UUID.fromString(rs.getString(PRODUCT_ID_COLUMN)),
        UUID.fromString(rs.getString(APPLICATION_ID_COLUMN)),
        (Long) rs.getObject(TOTAL_COUNT_COLUMN)
    );
  }

}
