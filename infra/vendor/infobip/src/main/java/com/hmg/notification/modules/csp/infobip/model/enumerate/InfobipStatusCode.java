package com.hmg.notification.modules.csp.infobip.model.enumerate;

import com.hmg.notification.base.common.dto.rcs.enumerate.RcsRecordStatusType;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppRecordStatusType;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum InfobipStatusCode {

  PENDING_WAITING_DELIVERY(1, 3,
      "Message has been successfully sent from our platform to the operator's end, but we are awaiting a delivery report from their end. In case the delivery itself is impacted, the causes can be the availability of the destination, network issues, congestion, or additional setup requirements."),
  PENDING_ENROUTE(1, 7, "Message has been successfully accepted and processed by our platform and forwarded to the next instance, which specifically involves the mobile operator."),
  PENDING_ACCEPTED(1, 26, "Message is pending after being accepted by the system and waiting for further processing or delivery confirmation from the operator."),
  UNDELIVERABLE_REJECTED_OPERATOR(2, 4,
      "Message was rejected by the operator and deemed undeliverable, possibly due to a network glitch or restrictions imposed by the operator. Resolution steps include contacting Support for further clarification or resolution."),
  UNDELIVERABLE_NOT_DELIVERED(2, 9,
      "Message was not delivered to the intended recipient and considered undeliverable, typically due to factors such as an invalid or unreachable destination number. Resolution steps involve verifying the accuracy of the recipient's number. If the issue persists, contact Support for assistance."),
  UNDELIVERABLE_NOT_SENT(2, 31, "The message has not been sent."),
  NO_ANSWER(2, 96, "The call was successfully delivered to the end user device; however, it was not answered by the end user."),
  BUSY(2, 97, "The call has been successfully delivered to the end user's device, but the end user's device indicates that they are currently busy and unable to answer the incoming call."),
  CANCELLED(2, 98, "The call was canceled at the origination end before it could be successfully routed to the end user."),
  DELIVERED_TO_OPERATOR(3, 2,
      "Message has been successfully delivered to the operator's system and awaits further processing or delivery to the recipient's handset."),
  DELIVERED_TO_HANDSET(3, 5, "Message has been successfully delivered to the recipient's handset."),
  EXPIRED_EXPIRED(4, 15,
      "Message was received and sent to the operator. However, it has been pending until the validity period has expired or the operator returns the EXPIRED status. Resolution steps include contacting Support for further clarification or resolution."),
  EXPIRED_DLR_UNKNOWN(4, 29,
      "Message has expired, and the delivery status is unknown, indicating that the delivery report or confirmation was not received or could not be determined. Resolution steps involve contacting Support to resolve the unknown delivery status."),
  SIGNALS_BLOCKED_4(4, 87, "Message has been rejected due to an anti-fraud mechanism. The message is charged to the customer."),
  REJECTED_NETWORK(5, 6,
      "Message has been received, but the network is either out of our coverage or is not set up on your account. Your account manager can inform you about the coverage status or set up the network in question. Otherwise, reach out to Support."),
  REJECTED_PREFIX_MISSING(5, 8,
      "Message has been received but rejected as the number is not recognized due to an incorrect number prefix or length. This information is different for each network and is regularly updated."),
  REJECTED_DND(5, 10, "Message has been received and rejected because the user is subscribed to DND (Do Not Disturb) services, disabling any service traffic to their number."),
  REJECTED_SOURCE(5, 11, "Your account is set to accept only registered sender IDs, and the sender ID defined in the request has not been registered on your account."),
  REJECTED_NOT_ENOUGH_CREDITS(5, 12,
      "Your account is out of credits for further submission. Top up your account. For assistance in topping up or applying for an online account top-up service, contact your account manager or Support."),
  REJECTED_SENDER(5, 13, "The sender ID has been blocklisted on your account through the web interface. Remove the blocklist on your account or contact Support for further assistance."),
  REJECTED_DESTINATION_BLOCKLISTED(5, 14,
      "The destination address has been blocklisted either at the operator's request or on your account through the web interface. Remove the blocklist on your account through the web interface or contact Support for more information."),
  REJECTED_PREPAID_PACKAGE_EXPIRED(5, 17, "Account credits are past their validity period. Top up your subaccount with credits to extend the validity period."),
  REJECTED_DESTINATION_NOT_REGISTERED(5, 18,
      "Your account has been set up for submission only to a single number for testing purposes. Contact your account manager or reach out to Support to remove the limitation."),
  REJECTED_ROUTE_NOT_AVAILABLE(5, 19,
      "Message has been received on the system. However, your account has not been set up to send messages, that is, no routes on your account are available for further submission. Your account manager can set up your account based on your preference. Otherwise, reach out to Support for more information."),
  REJECTED_FLOODING_FILTER(5, 20,
      "Message has been rejected due to an anti-flooding mechanism. By default, a single number can only receive 20 varied and 6 identical messages per hour. If a requirement exists, the limitation can be extended per account on request to your account manager or Support."),
  REJECTED_SYSTEM_ERROR(5, 21, "The request has been rejected due to an expected system error. Retry the submission or contact Support for more details."),
  REJECTED_DUPLICATE_MESSAGE_ID(5, 23,
      "The request has been rejected due to a duplicate message ID specified in the submit request; the message IDs should be a unique value. For more information, see the SMS section on the Infobip API Developer Hub."),
  REJECTED_INVALID_UDH(5, 24,
      "Message has been received and our system detected the message was formatted incorrectly because of either an invalid ESM class parameter or an inaccurate amount of characters when using esmclass:64 (UDH). For more information, see User Data Header and Concatenated SMS or contact Support for clarification."),
  REJECTED_MESSAGE_TOO_LONG(5, 25, "Message has been received, but the total message length is more than 25 parts, or the message text exceeds 4000 bytes as per our system limitation."),
  MISSING_TO(5, 51, "The request has been received, but the to parameter has not been set, or it is empty, that is, there must be a valid recipient to send the message to."),
  REJECTED_DESTINATION(5, 52,
      "The request has been received, but the destination is invalid—the number prefix is incorrect as it does not match a valid number prefix by any mobile operator. Number length is also taken into consideration when verifying number validity."),
  SIGNALS_BLOCKED_5(5, 87, "Message has been rejected due to an anti-fraud mechanism. If the message is deemed fraudulent, it will not be charged."),
  REJECTED(5, 99, "The call was rejected/declined by the end user at the receiving end."),
  UNDELIVERABLE_REJECTED_PLATFORM(5, 100,
      "The request was rejected due to being invalid, malformed, or because the service is temporarily unavailable. Review the request parameters and structure, and try again when the service is accessible."),
  UNKNOWN(-1, -1, "Unknown status");

  private final Integer groupId;
  private final Integer id;
  private final String description;

  public static InfobipStatusCode of(final Integer groupId, final Integer id) {
    for (final var value : values()) {
      if (value.groupId.equals(groupId) && value.id.equals(id)) {
        return value;
      }
    }
    return UNKNOWN;
  }

  public String getStatusId() {
    return groupId + ":" + id;
  }

  public WhatsAppRecordStatusType getWhatsAppStatus() {
    if (this.groupId == 1) {
      return WhatsAppRecordStatusType.REQUEST_SUBMITTED;
    } else if (this.groupId == 3) {
      return WhatsAppRecordStatusType.DELIVERED;
    } else {
      return WhatsAppRecordStatusType.REQUEST_FAILED;
    }
  }

  /*
    | Infobip Group Id | Meaning        | hmg-Notification Status |
    |   Group ID: 1    | Pending        | REQUEST_SUBMITTED       |
    |   Group ID: 2    | Undeliverable  | DELIVERY_FAILED         |
    |.  Group ID: 3    | Delivered      | DELIVERED               |
    |.  Group ID: 4    | Expired        | DELIVERY_FAILED         |
    |.  Group ID: 5    | Rejected       | REQUEST_FAILED          |
    https://www.infobip.com/docs/essentials/api-essentials/response-status-and-error-codes#api-status-codes
   */
  public RcsRecordStatusType getRcsStatus() {
    return switch (this.groupId) {
      case 1 -> RcsRecordStatusType.REQUEST_SUBMITTED;
      case 2, 4 -> RcsRecordStatusType.DELIVERY_FAILED;
      case 3 -> RcsRecordStatusType.DELIVERED;
      default -> RcsRecordStatusType.REQUEST_FAILED;
    };
  }
}
