package com.hmg.notification.backends.admin.model.nhn.sms;

import com.hmg.notification.base.common.dto.admin.model.applications.sms.SmsSenderNumberStatusResult;
import lombok.Builder;

@Builder
public record SmsSenderNumberStatusDetailDto(
    Boolean use,
    Boolean block,
    String blockReason) implements SmsSenderNumberStatusResult {

}
