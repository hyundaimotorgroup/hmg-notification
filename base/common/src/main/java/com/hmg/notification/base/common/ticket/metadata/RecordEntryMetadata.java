package com.hmg.notification.base.common.ticket.metadata;

import java.time.ZonedDateTime;
import java.util.StringJoiner;
import java.util.UUID;

public interface RecordEntryMetadata extends SendMetadata {

  UUID productId();

  UUID applicationId();

  UUID recordEntryId();

  UUID templateId();

  ZonedDateTime publishedAt();

  ZonedDateTime requestClosedAt();

  ZonedDateTime submitClosedAt();

  ZonedDateTime scheduledAt();

  // TODO: resend flag must be implemented when developing resend logic
  default Boolean resend() {
    return false;
  }

  Boolean dryRun();

  String getNotificationType();

  default String slot() {
    return "{" + productId().toString() + "}";
  }

  default String getTemplateOriginalKey() {
    // ex) templates:sms:{productId}:templateId
    return new StringJoiner(":")
        .add("templates")
        .add(getNotificationType())
        .add(slot())
        .add(templateId().toString())
        .toString();
  }

  default String getTemplateSnapshotKey() {
    // ex) send:sms:{productId}:applicationId:recordEntryId:template
    return new StringJoiner(":")
        .add("send")
        .add(getNotificationType())
        .add(slot())
        .add(applicationId().toString())
        .add(recordEntryId().toString())
        .add("template")
        .toString();
  }

  default String getPublishedAtKey() {
    // ex) send:sms:{productId}:applicationId:recordEntryId:publishedAt
    return new StringJoiner(":")
        .add("send")
        .add(getNotificationType())
        .add(slot())
        .add(applicationId().toString())
        .add(recordEntryId().toString())
        .add("publishedAt")
        .toString();
  }

  default String getRequestClosedAtKey() {
    // ex) send:sms:{productId}:applicationId:recordEntryId:requestClosedAt
    return new StringJoiner(":")
        .add("send")
        .add(getNotificationType())
        .add(slot())
        .add(applicationId().toString())
        .add(recordEntryId().toString())
        .add("requestClosedAt")
        .toString();
  }

  default String getSubmitClosedAtKey() {
    // ex) send:sms:{productId}:applicationId:recordEntryId:submitClosedAt
    return new StringJoiner(":")
        .add("send")
        .add(getNotificationType())
        .add(slot())
        .add(applicationId().toString())
        .add(recordEntryId().toString())
        .add("submitClosedAt")
        .toString();
  }

  default String getScheduledAtKey() {
    // ex) send:sms:{productId}:applicationId:recordEntryId:scheduledAt
    return new StringJoiner(":")
        .add("send")
        .add(getNotificationType())
        .add(slot())
        .add(applicationId().toString())
        .add(recordEntryId().toString())
        .add("scheduledAt")
        .toString();
  }

  // NOTE for integration test
  default String getRecordsKeyPattern() {
    // ex) send:sms:{productId}:applicationId:recordEntryId:records:*
    return new StringJoiner(":")
        .add("send")
        .add(getNotificationType())
        .add(slot())
        .add(applicationId().toString())
        .add(recordEntryId().toString())
        .add("records")
        .add("*")
        .toString();
  }

  default String getResendKey() {
    // ex) send:sms:{productId}:applicationId:recordEntryId:resend
    return new StringJoiner(":")
        .add("send")
        .add(getNotificationType())
        .add(slot())
        .add(applicationId().toString())
        .add(recordEntryId().toString())
        .add("resend")
        .toString();
  }

  default String getDryRunKey() {
    // ex) send:sms:{productId}:applicationId:recordEntryId:mocking
    return new StringJoiner(":")
        .add("send")
        .add(getNotificationType())
        .add(slot())
        .add(applicationId().toString())
        .add(recordEntryId().toString())
        .add("dryRun")
        .toString();
  }

  default String getCountKey() {
    // ex) send:sms:{productId}:applicationId:recordEntryId:count
    return new StringJoiner(":")
        .add("send")
        .add(getNotificationType())
        .add(slot())
        .add(applicationId().toString())
        .add(recordEntryId().toString())
        .add("count")
        .toString();
  }
}
