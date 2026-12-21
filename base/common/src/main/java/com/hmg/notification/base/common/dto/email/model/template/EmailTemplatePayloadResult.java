package com.hmg.notification.base.common.dto.email.model.template;

import com.hmg.notification.base.common.support.Creatable;
import java.util.List;

public interface EmailTemplatePayloadResult extends EmailTemplatePayload, Creatable {

  EmailTemplatePayloadResult withAttachments(List<? extends EmailPayloadAttachment> attachments);

  EmailTemplatePayloadResult withContents(List<? extends EmailPayloadAttachment> contents);
}
