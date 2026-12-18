package com.hmg.notification.backends.admin.model.nhn.sms;

import com.hmg.notification.base.common.dto.admin.model.applications.sms.SmsSenderNumberStatusResult;
import org.apache.commons.lang3.StringUtils;

public record SenderNumberDetailResponse(
    Integer serviceId,
    String sendNo,
    String useYn,
    String blockYn,
    String blockReason,
    String createDate,
    String createUser,
    String updateDate,
    String updateUser
) {
  public SmsSenderNumberStatusResult toSmsSenderNumberStatusResult() {
    return SmsSenderNumberStatusDetailDto.builder()
        .use(StringUtils.equalsIgnoreCase(useYn, "y"))
        .block(StringUtils.equalsIgnoreCase(blockYn, "y"))
        .blockReason(blockReason)
        .build();
  }
}
