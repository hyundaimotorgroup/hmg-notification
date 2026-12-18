package com.hmg.notification.base.common.ticket.topic;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RcsWebhookTicketTopic {
  // Infobip -> hmg-Notification
  RCS_DELIVERY_REPORT_FEEDBACK_TOPIC("infobip-rcs-delivery-report-feedback"),
  RCS_SEEN_FEEDBACK_TOPIC("infobip-rcs-seen-feedback"),
  RCS_INBOUND_FEEDBACK_TOPIC("infobip-rcs-inbound-feedback"),
  RCS_TRACKING_FEEDBACK_TOPIC("infobip-rcs-tracking-feedback"),

  // hmg-Notification -> Client endpoint
  RCS_DELIVERY_REPORT_WEBHOOK_TOPIC("rcs-delivery-report-webhook"),
  RCS_SEEN_WEBHOOK_TOPIC("rcs-seen-webhook"),
  RCS_INBOUND_WEBHOOK_TOPIC("rcs-inbound-webhook"),
  RCS_CLICK_WEBHOOK_TOPIC("rcs-click-webhook");

  private final String topic;
}
