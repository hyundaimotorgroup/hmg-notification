package com.hmg.notification.backends.admin.model.application.email;

import com.hmg.notification.base.common.dto.admin.model.applications.email.UpdateEmailApplicationFrom;
import java.util.UUID;
import lombok.Builder;

@Builder
public record UpdateEmailApplicationFromDto(
    UUID applicationId,
    String fromArn,
    String fromEmail,
    String fromName,
    Boolean isDomainOnly) implements UpdateEmailApplicationFrom {

}
