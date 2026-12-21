package com.hmg.notification.integration.api.admin.model.communication.applications.kakaotalk;

import jakarta.validation.constraints.NotBlank;

public record UpdateKakaotalkApplicationChannelRequest(
    @NotBlank(message = "[Request Body] {channelId} must be given")
    String channelId,
    @NotBlank(message = "[Request Body] {adminPhoneNumber} must be given")
    String adminPhoneNumber,
    @NotBlank(message = "[Request Body] {categoryCode} must be given")
    String categoryCode) {

}
