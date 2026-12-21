package com.hmg.notification.integration.batch.billing.model.mapper;

import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import com.hmg.notification.integration.batch.billing.model.entity.SmsRecordMeteringVo;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.RowMapper;

public class SmsRecordMeteringMapper implements RowMapper<SmsRecordMeteringVo> {

  private static final String PRODUCT_ID_COLUMN = "product_id";
  private static final String APPLICATION_ID_COLUMN = "application_id";
  private static final String BILLING_KEY_COLUMN = "billing_key";
  private static final String REQUEST_TARGET_COLUMN = "request_target";
  private static final String TYPE_COLUMN = "type";
  private static final String COUNTRY_CODE_COLUMN = "country_code";
  private static final String TOTAL_COUNT_COLUMN = "total_count";
  private static final String TOTAL_MESSAGE_PARTS_COLUMN = "total_message_parts";
  private static final String TOTAL_MESSAGE_PRICE_COLUMN = "total_message_price";
  private static final String TOTAL_CARRIER_FEE_COLUMN = "total_carrier_fee";

  public SmsRecordMeteringVo mapRow(final ResultSet rs, final int rowNum) throws SQLException {
    final var billingKey = rs.getString(BILLING_KEY_COLUMN);
    return new SmsRecordMeteringVo(
        UUID.fromString(rs.getString(PRODUCT_ID_COLUMN)),
        UUID.fromString(rs.getString(APPLICATION_ID_COLUMN)),
        StringUtils.isBlank(billingKey) ? "" : billingKey,
        EnumUtils.getEnum(VendorType.class, rs.getString(REQUEST_TARGET_COLUMN)),
        EnumUtils.getEnum(SmsType.class, rs.getString(TYPE_COLUMN)),
        (Integer) rs.getObject(COUNTRY_CODE_COLUMN),
        (Long) rs.getObject(TOTAL_COUNT_COLUMN),
        (Integer) rs.getObject(TOTAL_MESSAGE_PARTS_COLUMN),
        (Double) rs.getObject(TOTAL_MESSAGE_PRICE_COLUMN),
        (Double) rs.getObject(TOTAL_CARRIER_FEE_COLUMN)
    );
  }

}
