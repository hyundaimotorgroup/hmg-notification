package com.hmg.notification.integration.batch.billing.model.mapper;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordStatusType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import com.hmg.notification.integration.batch.billing.model.entity.SmsRecordVo;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.jdbc.core.RowMapper;

public class SmsRecordMapper implements RowMapper<SmsRecordVo> {

  private static final String PRODUCT_ID_COLUMN = "product_id";
  private static final String APPLICATION_ID_COLUMN = "application_id";
  private static final String RECORD_ENTRY_ID_COLUMN = "record_entry_id";
  private static final String RECORD_ID_COLUMN = "id";
  private static final String REQUEST_TARGET_COLUMN = "request_target";
  private static final String TYPE_COLUMN = "type";
  private static final String CSP_MESSAGE_ID_COLUMN = "csp_message_id";
  private static final String CSP_RECIPIENT_SEQ_COLUMN = "csp_recipient_seq";
  private static final String CREATED_AT_COLUMN = "created_at";

  public SmsRecordVo mapRow(ResultSet rs, int rowNum) throws SQLException {
    return new SmsRecordVo(
        UUID.fromString(rs.getString(PRODUCT_ID_COLUMN)),
        UUID.fromString(rs.getString(APPLICATION_ID_COLUMN)),
        UUID.fromString(rs.getString(RECORD_ENTRY_ID_COLUMN)),
        rs.getLong(RECORD_ID_COLUMN),
        EnumUtils.getEnumIgnoreCase(SmsTargetType.class, rs.getString(REQUEST_TARGET_COLUMN)),
        EnumUtils.getEnumIgnoreCase(SmsType.class, rs.getString(TYPE_COLUMN)),
        rs.getString(CSP_MESSAGE_ID_COLUMN),
        rs.getLong(CSP_RECIPIENT_SEQ_COLUMN),
        SmsRecordStatusType.REQUEST_SUBMITTED,
        null,
        null,
        null,
        null,
        null,
        rs.getString(CREATED_AT_COLUMN)
    );
  }

}
