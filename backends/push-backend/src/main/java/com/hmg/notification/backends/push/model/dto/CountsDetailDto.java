package com.hmg.notification.backends.push.model.dto;

import com.hmg.notification.base.common.support.CountsResult;
import lombok.Builder;

@Builder
public record CountsDetailDto(Long success, Long failure, Long total) implements CountsResult {

}
