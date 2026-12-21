package com.hmg.notification.backends.push.model.dto;

import lombok.Builder;

@Builder
public record AwsPublishResultDto(String msgId, String payload) {

  public static AwsPublishResultDto EMPTY = AwsPublishResultDto.builder().msgId("UNSENT").build();
}
