package com.hmg.notification.base.common.dto.email.model.record;

import com.hmg.notification.base.common.dto.email.model.template.EmailPayloadAttachment;

public interface EmailRecordAttachment extends EmailPayloadAttachment {

  Integer recordId();
}
