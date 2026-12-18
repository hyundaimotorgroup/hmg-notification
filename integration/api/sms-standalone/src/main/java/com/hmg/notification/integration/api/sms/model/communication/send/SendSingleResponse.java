package com.hmg.notification.integration.api.sms.model.communication.send;

import java.time.ZonedDateTime;
import lombok.Builder;

@Builder
public record SendSingleResponse(String recordId, String type, String title, String body,
                                 String status,
                                 ZonedDateTime publishedAt, String publishedBy,
                                 ZonedDateTime requestedAt, ZonedDateTime submittedAt,
                                 ZonedDateTime deliveredAt, ZonedDateTime failedAt,
                                 String failedReason) {

}
