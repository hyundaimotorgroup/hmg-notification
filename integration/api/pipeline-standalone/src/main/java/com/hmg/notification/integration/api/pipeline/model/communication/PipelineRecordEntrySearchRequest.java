package com.hmg.notification.integration.api.pipeline.model.communication;

import com.hmg.notification.base.common.constraints.annotation.DateTime;
import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestParam;

@Validated
public record PipelineRecordEntrySearchRequest(
    @RequestParam(name = "from", required = false) @DateTime(message = "[Query Parameter] {from} must be datetime") String from,
    @RequestParam(name = "to", required = false) @DateTime(message = "[Query Parameter] {to} must be datetime") String to,
    @RequestParam(name = "status", required = false)
    @Enum(clazz = PipelineRecordStatus.class, message = "[Query Parameter] {status} must be one of {PENDING, IN_PROGRESS, SUCCESS, FAILED}", setDefaultValue = true)
    String status,
    @RequestParam(name = "page", required = false) Integer page,
    @RequestParam(name = "size", required = false) Integer size,
    @RequestParam(name = "recordId", required = false) @Uuid(message = "[Query Parameter] {recordId} must be UUID") String recordId,
    @RequestParam(name = "pipelineId", required = false) @Uuid(message = "[Query Parameter] {pipelineId} must be UUID") String pipelineId,
    @RequestParam(name = "pipelineName", required = false) String pipelineName,
    @RequestParam(name = "phoneNumber", required = false) String phoneNumber,
    @RequestParam(name = "billingKey", required = false) String billingKey
) {

}