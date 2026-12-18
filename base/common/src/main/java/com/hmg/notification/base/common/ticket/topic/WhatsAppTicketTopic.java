package com.hmg.notification.base.common.ticket.topic;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum WhatsAppTicketTopic {
  // InfoBip -> hmg-Notification
  WHATSAPP_TEMPLATE_FEEDBACK_TOPIC("infobip-whatsapp-template-feedback"),
  WHATSAPP_DELIVERY_REPORT_FEEDBACK_TOPIC("infobip-whatsapp-delivery-report-feedback"),
  WHATSAPP_SEEN_FEEDBACK_TOPIC("infobip-whatsapp-seen-feedback"),
  WHATSAPP_INBOUND_FEEDBACK_TOPIC("infobip-whatsapp-inbound-feedback"),

  // hmg-Notification -> Client endpoint
  WHATSAPP_DELIVERY_REPORT_WEBHOOK_TOPIC("whatsapp-delivery-report-webhook"),
  WHATSAPP_SEEN_WEBHOOK_TOPIC("whatsapp-seen-webhook"),
  WHATSAPP_INBOUND_WEBHOOK_TOPIC("whatsapp-inbound-webhook");


  private final String topic;
}
