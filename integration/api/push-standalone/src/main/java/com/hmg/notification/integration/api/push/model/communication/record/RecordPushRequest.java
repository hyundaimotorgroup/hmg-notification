package com.hmg.notification.integration.api.push.model.communication.record;

import com.hmg.notification.base.common.constraints.annotation.DateTime;
import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.dto.push.enumerate.PushRecordStatusType;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestParam;

@Validated
public record RecordPushRequest(
    @RequestParam(name = "from", required = false) @DateTime(message = "[Query Parameter] {from} must be datetime") String from,
    @RequestParam(name = "to", required = false) @DateTime(message = "[Query Parameter] {to} must be datetime") String to,
    @RequestParam(name = "status", required = false) @Enum(clazz = PushRecordStatusType.class, message = "[Query Parameter] {status} must be PushRecordStatusType (ex. REQUEST_FAILED)", setDefaultValue = true) String status,
    @RequestParam(name = "applicationId", required = false) @Uuid(message = "[Query Parameter] {applicationId} must be UUID type") String applicationId,
//    @RequestParam(name = "deviceId", required = false) @Uuid(message = "[Query Parameter] {deviceId} must be UUID type") String deviceId,
//    @RequestParam(name = "alias", required = false) String alias,
//    @RequestParam(name = "templateId", required = false) @Uuid(message = "[Query Parameter] {templateId} must be UUID type") String templateId,
//    @RequestParam(name = "templateName", required = false) String templateName,
    @RequestParam(name = "page") @NotNull(message = "[Query Parameter] {page} must be given") Integer page,
    @RequestParam(name = "size") @NotNull(message = "[Query Parameter] {size} must be given") Integer size,
    @RequestParam(name = "queryTarget", required = false) String queryTarget,
    @RequestParam(name = "query", required = false) String query
) {

}
