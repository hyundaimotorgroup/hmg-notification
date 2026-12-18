package com.hmg.notification.integration.api.webhook.model.communication.infobip.rcs;

public record InfobipRcsTrackingEvent(
    String notificationType,
    String recipient,
    String url,
    Long sendDateTime,
    String messageId,
    String bulkId,
    String callbackData,
    InfobipRcsTrackingRecipientInfo recipientInfo,
    InfobipRcsGeoLocationInfo geoLocationInfo,
    String applicationId,
    String entityId
) {

  public record InfobipRcsTrackingRecipientInfo(
      String deviceType,
      String os,
      String deviceName
  ) {}

  public record InfobipRcsGeoLocationInfo(
      String countryName,
      String city
  ) {}

}
