package com.hmg.notification.integration.api.pipeline.model.communication;

import com.hmg.notification.base.common.api.privacy.Masking;
import com.hmg.notification.base.common.api.privacy.MaskingType;
import lombok.Builder;
import org.springframework.validation.annotation.Validated;

@Builder
@Validated
public record PipelineRecordEntryReceiver(
    @Masking(type = MaskingType.PHONE_NUMBER)
    String phoneNumber
) {

}
