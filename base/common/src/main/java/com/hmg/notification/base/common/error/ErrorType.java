package com.hmg.notification.base.common.error;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.NonNull;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorType {
  // Common
  /*
    Request:                101xx
    AWS:                    102xx
    NHN Cloud:              103xx
    Redis:                  104xx
    Kafka:                  105xx
    Other:                  106xx
  */
  //// Request
  UNKNOWN_ERROR(10100, HttpStatus.INTERNAL_SERVER_ERROR, "Unknown issue occurs. Please contact system administrator or hmg-Notification"),
  URI_NOT_FOUND(10101, HttpStatus.NOT_FOUND, "Invalid URI"),
  NOT_ALLOWED_METHOD(10102, HttpStatus.METHOD_NOT_ALLOWED, "Invalid HTTP Method"),
  ARGUMENT_NOT_VALID(10103, HttpStatus.BAD_REQUEST, "Invalid Argument" /* replaced by ExceptionController */),
  PARAMETER_NOT_VALID(10104, HttpStatus.BAD_REQUEST, "Invalid Parameter" /* replaced by ExceptionController */),
  MEDIA_TYPE_NOT_VALID(10105, HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Invalid Media Type"),
  TIME_RANGE_FROM_AFTER_TO_ERROR(10106, HttpStatus.FORBIDDEN, "Time range is not set correctly"),
  INVALID_API_ERROR(10107, HttpStatus.FORBIDDEN, "Invalid API request"),
  UNRECOGNIZED_API_ERROR(10108, HttpStatus.INTERNAL_SERVER_ERROR, "Request context not found"),
  INVALID_EMAIL_FORMAT_ERROR(10109, HttpStatus.BAD_REQUEST, "Invalid email format"),
  //// AWS
  AWS_SNS_CLIENT_ERROR(10200, HttpStatus.INTERNAL_SERVER_ERROR, "AWS SNS client error"),
  AWS_SNS_REQUEST_BUILD_ERROR(10201, HttpStatus.BAD_REQUEST, "AWS SNS request build error"),
  AWS_SNS_TPS_ERROR(10202, HttpStatus.TOO_MANY_REQUESTS, "AWS SNS exceed TPS"),
  AWS_STS_CLIENT_ERROR(10203, HttpStatus.INTERNAL_SERVER_ERROR, "AWS STS client error"),
  AWS_SES_CLIENT_ERROR(10204, HttpStatus.INTERNAL_SERVER_ERROR, "AWS SES client error"),
  AWS_SES_LIST_IDENTITIES_ERROR(10205, HttpStatus.INTERNAL_SERVER_ERROR, "AWS SES list identities error"),
  AWS_SES_GET_IDENTITY_ERROR(10206, HttpStatus.INTERNAL_SERVER_ERROR, "AWS SES get identity error"),
  AWS_SES_CREATE_IDENTITY_ERROR(10207, HttpStatus.INTERNAL_SERVER_ERROR, "AWS SES create identity error"),
  AWS_SES_CREATE_CONFIGURATION_SET_ERROR(10208, HttpStatus.INTERNAL_SERVER_ERROR, "AWS SES create configuration set error"),
  AWS_SES_PUT_MAIL_FROM_ERROR(10209, HttpStatus.INTERNAL_SERVER_ERROR, "AWS SES put mail error error"),
  AWS_SES_REQUEST_BUILD_ERROR(10210, HttpStatus.INTERNAL_SERVER_ERROR, "AWS SES request build error"),
  AWS_SES_DAILY_MESSAGE_EXCEEDED_ERROR(10211, HttpStatus.TOO_MANY_REQUESTS, "AWS SES daily message quota exceeded error"),
  AWS_SES_SENDING_RATE_EXCEEDED_ERROR(10212, HttpStatus.TOO_MANY_REQUESTS, "AWS SES sending rate exceeded error"),
  AWS_SES_UNKNOWN_QUOTA_ERROR(10213, HttpStatus.TOO_MANY_REQUESTS, "AWS SES unknown quota error"),
  AWS_S3_CLIENT_ERROR(10214, HttpStatus.INTERNAL_SERVER_ERROR, "AWS S3 client error"),
  AWS_EXTERNAL_CREDENTIAL_ERROR(10215, HttpStatus.BAD_REQUEST, "No credential information mapped to the application"),
  AWS_INVALID_REGION_ERROR(10216, HttpStatus.INTERNAL_SERVER_ERROR, "Invalid AWS region error"),
  AWS_SES_GET_CONFIGURATION_SET_ERROR(10217, HttpStatus.INTERNAL_SERVER_ERROR, "No configuration set found error"),
  AWS_ARN_ILLEGAL_FORMAT_ERROR(10218, HttpStatus.BAD_REQUEST, "Invalid ARN format"),
  AWS_IAM_ASSUME_ROLE_NOT_CONFIGURED_ERROR(10219, HttpStatus.NOT_IMPLEMENTED, "Assume role not configured yet"),
  //// NHN Cloud
  NHNCLOUD_CLIENT_RESPONSE_FORMAT_ERROR(10300, HttpStatus.INTERNAL_SERVER_ERROR, "NHN Cloud client error"),
  NHNCLOUD_SMS_SENDER_NUMBER_NOT_FOUND(10301, HttpStatus.NOT_FOUND, "NHN Cloud SMS sender number not found error"),
  //// Redis
  TEMPLATE_CACHE_NOT_FOUND_ERROR(10400, HttpStatus.NOT_FOUND, "Template cache not found"),
  TEMPLATE_SNAPSHOT_NOT_FOUND_ERROR(10401, HttpStatus.INTERNAL_SERVER_ERROR, "Template snapshot not found"),
  TEMPLATE_SNAPSHOT_DESERIALIZATION_ERROR(10402, HttpStatus.INTERNAL_SERVER_ERROR, "Template snapshot json deserialization error"),
  BULK_REQUEST_NOT_FOUND_ERROR(10403, HttpStatus.NOT_FOUND, "Send request not found"),
  BULK_SUBMIT_CLOSED_AT_FORMAT_ERROR(10404, HttpStatus.INTERNAL_SERVER_ERROR, "submitClosedAt format error"),
  BULK_REQUEST_CLOSED_ERROR(10405, HttpStatus.BAD_REQUEST, "Send request closed"),
  BULK_SUBMIT_CLOSED_ERROR(10406, HttpStatus.BAD_REQUEST, "Send attempted after close"),
  REDIS_ACCESS_ERROR(10407, HttpStatus.INTERNAL_SERVER_ERROR, "Redis access error"),
  BULK_REQUEST_RESENDING_ERROR(10408, HttpStatus.CONFLICT, "Bulk request is resending"),
  //// Kafka
  SEND_RECORD_ENTRY_TICKET_ERROR(10500, HttpStatus.INTERNAL_SERVER_ERROR, "Send record entry ticket error"),
  SEND_RECORD_TICKET_ERROR(10501, HttpStatus.INTERNAL_SERVER_ERROR, "Send record ticket error"),
  SEND_HAE_SEND_REQUEST_TICKET_ERROR(10502, HttpStatus.INTERNAL_SERVER_ERROR, "Send HAE send request ticket error"),
  SEND_RECORD_ENTRY_RESEND_TICKET_ERROR(10503, HttpStatus.INTERNAL_SERVER_ERROR, "Send record entry resend ticket error"),
  SEND_RECORD_ENTRY_SCHEDULE_TICKET_ERROR(10504, HttpStatus.INTERNAL_SERVER_ERROR, "Send record entry schedule ticket error"),
  SEND_RECIPIENT_GROUP_SEND_TICKET_ERROR(10505, HttpStatus.INTERNAL_SERVER_ERROR, "Send recipient group send ticket error"),
  //// Other
  UNKNOWN_MOBILE_PLATFORM_ERROR(10600, HttpStatus.INTERNAL_SERVER_ERROR, "Unknown mobile platform error"),
  APNS_UNRECOGNIZED_PUSH_TYPE(10601, HttpStatus.BAD_REQUEST, "Unrecognized apns push type"),
  JIRA_UNAVAILABLE(10602, HttpStatus.INTERNAL_SERVER_ERROR, "JIRA is currently unavailable"),
  APPLICATION_ID_REQUIRED(10603, HttpStatus.BAD_REQUEST, "Application ID is required"),
  FILE_IO_ERROR(10604, HttpStatus.INTERNAL_SERVER_ERROR, "An error occurred while reading/writing the file."),
  INVALID_RECEIVER_NUMBER_FORMAT_ERROR(10605, HttpStatus.BAD_REQUEST, "Invalid receiver number format error: %s"),
  IDEMPOTENCY_DUPLICATE_REQUEST(10606, HttpStatus.CONFLICT, "Duplicate request detected by idempotency key"),

  // Admin
  /*
    common:                 201xx
    auth:                   202xx
    product:                203xx
    api key:                204xx
    push application:       205xx
    email application:      206xx
    sms application:        207xx
    kakaotalk application:  208xx
    resource sector:        209xx
    billing key:            210xx
    whatsapp application:   211xx
    webhook:                212xx
    rcs application:        213xx
    vendor payer:           214xx
    event subscription:     215xx
  */
  //// Initialization
  ADMIN_INITIALIZATION_ERROR(20100, HttpStatus.INTERNAL_SERVER_ERROR, "Admin server application initialization error"),
  //// Auth
  ADMIN_HMG_UNAUTHORIZED_ERROR(20200, HttpStatus.UNAUTHORIZED, "hmg-Admin authorization error"),
  ADMIN_HMG_NOT_ALLOWED_IP_ERROR(20201, HttpStatus.UNAUTHORIZED, "Not allowed IP"),
  ADMIN_HMG_NOT_SUPPORTED_ERROR(20202, HttpStatus.NOT_ACCEPTABLE, "This API is only supported for hmg-Notification console"),
  //// Product
  ADMIN_PRODUCT_CREATING_ERROR(20300, HttpStatus.INTERNAL_SERVER_ERROR, "Create product error"),
  ADMIN_PRODUCT_DISABLING_ERROR(20301, HttpStatus.INTERNAL_SERVER_ERROR, "Delete product error"),
  ADMIN_PRODUCT_UPDATING_META_ERROR(20302, HttpStatus.INTERNAL_SERVER_ERROR, "Update product error"),
  ADMIN_PRODUCT_LOAD_ERROR(20303, HttpStatus.INTERNAL_SERVER_ERROR, "Load product error"),
  ADMIN_PRODUCTS_LOAD_ERROR(20304, HttpStatus.INTERNAL_SERVER_ERROR, "Load products error"),
  //// API Key
  ADMIN_PRODUCT_KEY_VALIDATION_ERROR(20400, HttpStatus.FORBIDDEN, "Invalid API error"),
  ADMIN_PRODUCT_KEY_ADDITION_ERROR(20401, HttpStatus.INTERNAL_SERVER_ERROR, "Add API key error"),
  ADMIN_PRODUCT_KEY_DELETION_ERROR(20402, HttpStatus.INTERNAL_SERVER_ERROR, "Delete API key error"),
  ADMIN_PRODUCT_KEYS_LOAD_ERROR(20403, HttpStatus.NOT_FOUND, "Get key list error"),
  ADMIN_PRODUCT_KEY_LOAD_ERROR(20404, HttpStatus.NOT_FOUND, "Load key error"),
  //// Push Application
  PUSH_APPLICATION_CREATING_ERROR(20500, HttpStatus.INTERNAL_SERVER_ERROR, "Create push application error"),
  PUSH_APPLICATION_DISABLING_ERROR(20501, HttpStatus.INTERNAL_SERVER_ERROR, "Delete push application error"),
  PUSH_APPLICATION_UPDATING_ERROR(20502, HttpStatus.INTERNAL_SERVER_ERROR, "Update push application error"),
  PUSH_APPLICATION_UPDATING_APNS_SANDBOX_ERROR(20503, HttpStatus.INTERNAL_SERVER_ERROR, "Update push application apns sandbox error"),
  PUSH_APPLICATION_UPDATING_APNS_ERROR(20504, HttpStatus.INTERNAL_SERVER_ERROR, "Update push application apns error"),
  PUSH_APPLICATION_UPDATING_GCM_ERROR(20505, HttpStatus.INTERNAL_SERVER_ERROR, "Update push application fcm error"),
  PUSH_APPLICATION_LOAD_ERROR(20506, HttpStatus.NOT_FOUND, "Get push application error"),
  PUSH_APPLICATIONS_LOAD_ERROR(20507, HttpStatus.NOT_FOUND, "Get push applications error"),
  PUSH_APPLICATION_APNS_CREDENTIAL_ERROR(20508, HttpStatus.BAD_REQUEST, "Insufficient APNS credentials; All of teamId, bundleId, signingKeyId, signingKeyContent must be given"),
  PUSH_APPLICATION_GCM_CREDENTIAL_ERROR(20509, HttpStatus.BAD_REQUEST, "Insufficient APNS credentials; All of serviceKey must be given"),
  //// Email Application
  EMAIL_APPLICATION_ID_NOT_VALID(20600, HttpStatus.UNAUTHORIZED, "Given applicationId not valid"),
  EMAIL_APPLICATION_CREATING_ERROR(20601, HttpStatus.INTERNAL_SERVER_ERROR, "Create email application error"),
  EMAIL_APPLICATION_DISABLING_ERROR(20602, HttpStatus.INTERNAL_SERVER_ERROR, "Delete email application error"),
  EMAIL_APPLICATION_UPDATING_ERROR(20603, HttpStatus.INTERNAL_SERVER_ERROR, "Update email application error"),
  EMAIL_APPLICATION_UPDATING_ARN_ERROR(20604, HttpStatus.INTERNAL_SERVER_ERROR, "Update email application AWS ARN error"),
  EMAIL_APPLICATION_LOAD_ERROR(20605, HttpStatus.NOT_FOUND, "Get email application error"),
  EMAIL_APPLICATIONS_LOAD_ERROR(20606, HttpStatus.NOT_FOUND, "Get email applications error"),
  EMAIL_APPLICATIONS_LOCAL_PART_VALIDATION_ERROR(20607, HttpStatus.BAD_REQUEST, "Invalid local-part format. Use dot-atom or quoted-string (RFC5322)"),
  EMAIL_APPLICATIONS_LOCAL_PART_NOT_ALLOWED_ERROR(20608, HttpStatus.BAD_REQUEST, "This application can't use local-part feature. Please contact to hmg-Notification admin"),
  EMAIL_APPLICATIONS_LOCAL_PART_CREATING_ERROR(20609, HttpStatus.INTERNAL_SERVER_ERROR, "Create email local part error"),
  EMAIL_APPLICATIONS_LOCAL_PART_LOAD_ERROR(20610, HttpStatus.INTERNAL_SERVER_ERROR, "Get email local-part error"),
  EMAIL_APPLICATIONS_LOCAL_PART_SEND_MULTIPLE_EMAIL_ERROR(20611, HttpStatus.BAD_REQUEST, "Application which use local-part feature can't use multiple send API"),
  EMAIL_APPLICATIONS_LOCAL_PART_SEND_BULK_EMAIL_ERROR(20612, HttpStatus.BAD_REQUEST, "Application which use local-part feature can't use bulk send API"),
  //// SMS Application
  SMS_APPLICATION_ID_NOT_VALID(20700, HttpStatus.UNAUTHORIZED, "Given applicationId not valid"),
  SMS_APPLICATION_CREATING_ERROR(20701, HttpStatus.INTERNAL_SERVER_ERROR, "Create sms application error"),
  SMS_APPLICATION_DISABLING_ERROR(20702, HttpStatus.INTERNAL_SERVER_ERROR, "Delete sms application error"),
  SMS_APPLICATION_UPDATING_ERROR(20703, HttpStatus.INTERNAL_SERVER_ERROR, "Update sms application error"),
  SMS_APPLICATION_LOAD_ERROR(20704, HttpStatus.NOT_FOUND, "Get sms application error"),
  SMS_APPLICATIONS_LOAD_ERROR(20705, HttpStatus.NOT_FOUND, "Get sms applications error"),
  //// Kakaotalk Application
  KAKAOTALK_APPLICATION_CREATING_ERROR(20800, HttpStatus.INTERNAL_SERVER_ERROR, "Create kakaotalk application error"),
  KAKAOTALK_APPLICATION_DISABLING_ERROR(20801, HttpStatus.INTERNAL_SERVER_ERROR, "Delete kakaotalk application error"),
  KAKAOTALK_APPLICATION_UPDATING_ERROR(20802, HttpStatus.INTERNAL_SERVER_ERROR, "Update kakaotalk application error"),
  KAKAOTALK_APPLICATION_UPDATING_CHANNEL_META_ERROR(20803, HttpStatus.INTERNAL_SERVER_ERROR, "Update kakaotalk application channel meta error"),
  KAKAOTALK_APPLICATION_UPDATING_CHANNEL_SENDER_KEY_ERROR(20804, HttpStatus.INTERNAL_SERVER_ERROR, "Update kakaotalk application channel sender key error"),
  KAKAOTALK_APPLICATION_LOAD_ERROR(20805, HttpStatus.NOT_FOUND, "Get kakaotalk application error"),
  KAKAOTALK_APPLICATIONS_LOAD_ERROR(20806, HttpStatus.NOT_FOUND, "Get kakaotalk applications error"),
  KAKAOTALK_APPLICATION_CHANNEL_NOT_READY_TO_SEND(20807, HttpStatus.CONFLICT, "Kakaotalk channel is not ready to send message"),
  //// Resource
  RESOURCE_SECTOR_CREATING_ERROR(20900, HttpStatus.INTERNAL_SERVER_ERROR, "Create resource sector error"),
  RESOURCE_SECTOR_UPDATING_ERROR(20901, HttpStatus.INTERNAL_SERVER_ERROR, "Update resource sector error"),
  RESOURCE_SECTORS_UPDATING_ERROR(20902, HttpStatus.INTERNAL_SERVER_ERROR, "Update resource sectors error"),
  RESOURCE_SECTOR_DELETING_ERROR(20903, HttpStatus.INTERNAL_SERVER_ERROR, "Delete resource sector error"),
  RESOURCE_SECTOR_LOAD_ERROR(20904, HttpStatus.NOT_FOUND, "Get resource sector error"),
  RESOURCE_SECTORS_LOAD_ERROR(20905, HttpStatus.NOT_FOUND, "Get resource sectors error"),
  RESOURCE_OWNER_LOAD_ERROR(20906, HttpStatus.NOT_FOUND, "Get resource owner error"),
  //// Billing Key
  BILLING_KEY_CREATING_ERROR(21000, HttpStatus.INTERNAL_SERVER_ERROR, "Create billing key error"),
  BILLING_KEY_DISABLING_ERROR(21001, HttpStatus.INTERNAL_SERVER_ERROR, "Delete billing key error"),
  BILLING_KEY_LOAD_ERROR(21002, HttpStatus.INTERNAL_SERVER_ERROR, "Get billing key error"),
  BILLING_KEY_DUPLICATED_ERROR(21003, HttpStatus.BAD_REQUEST, "Can't register duplicated billing key"),
  BILLING_KEY_LIMIT_EXCEEDED_ERROR(21004, HttpStatus.BAD_REQUEST, "The limit for billing key is 30"),
  BILLING_KEY_API_IS_NOT_ALLOWED(21005, HttpStatus.FORBIDDEN, "The billing key API is not allowed using API-KEY"),
  BILLING_KEY_SEARCH_MONTH_EXCEEDED_ERROR(21006, HttpStatus.BAD_REQUEST, "The search month is exceeded"),
  BILLING_KEY_NOT_REGISTERED_ERROR(21007, HttpStatus.BAD_REQUEST, "The billing key is not registered"),
  BILLING_KEY_EXCEEDED_DELETION_DATE_ERROR(21008, HttpStatus.BAD_REQUEST, "The billing key exceeded deletion date"),
  BILLING_GET_HISTORY_ERROR(21009, HttpStatus.INTERNAL_SERVER_ERROR, "Get billing history error"),
  BILLING_INSERT_UNIT_PRICE_ERROR(21010, HttpStatus.INTERNAL_SERVER_ERROR, "Insert unit price error"),
  BILLING_UPDATE_UNIT_PRICE_ERROR(21011, HttpStatus.INTERNAL_SERVER_ERROR, "Update unit price error"),
  BILLING_GET_UNIT_PRICES_ERROR(21012, HttpStatus.INTERNAL_SERVER_ERROR, "Get unit price error"),
  BILLING_DELETE_UNIT_PRICE_ERROR(21013, HttpStatus.INTERNAL_SERVER_ERROR, "Delete unit price error"),
  //// WhatsApp Application
  WHATSAPP_APPLICATION_ID_NOT_VALID(21100, HttpStatus.UNAUTHORIZED, "Given applicationId not valid"),
  WHATSAPP_APPLICATION_CREATING_ERROR(21101, HttpStatus.INTERNAL_SERVER_ERROR, "Create WhatsApp application error"),
  WHATSAPP_APPLICATION_DISABLING_ERROR(21102, HttpStatus.INTERNAL_SERVER_ERROR, "Delete WhatsApp application error"),
  WHATSAPP_APPLICATION_UPDATING_ERROR(21103, HttpStatus.INTERNAL_SERVER_ERROR, "Update WhatsApp application error"),
  WHATSAPP_APPLICATION_LOAD_ERROR(21104, HttpStatus.NOT_FOUND, "Get WhatsApp application error"),
  WHATSAPP_APPLICATIONS_LOAD_ERROR(21105, HttpStatus.NOT_FOUND, "Get WhatsApp applications error"),
  //// Webhook
  WEBHOOK_REQUESTING_ERROR(21200, HttpStatus.INTERNAL_SERVER_ERROR, "Requesting feedback webhook error"),
  WEBHOOK_REGISTERING_ENDPOINT_ERROR(21201, HttpStatus.INTERNAL_SERVER_ERROR, "Registering feedback webhook error"),
  WEBHOOK_DELETING_ENDPOINT_ERROR(21202, HttpStatus.INTERNAL_SERVER_ERROR, "Deleting feedback webhook error"),
  WEBHOOK_ENABLE_ENDPOINT_ERROR(21203, HttpStatus.INTERNAL_SERVER_ERROR, "Enabling feedback webhook error"),
  WEBHOOK_DISABLE_ENDPOINT_ERROR(21204, HttpStatus.INTERNAL_SERVER_ERROR, "Disabling feedback webhook error"),
  WEBHOOK_INVALID_ENDPOINT_ERROR(21205, HttpStatus.BAD_REQUEST, "Failed to send request to the webhook endpoint URL"),
  WEBHOOK_ENDPOINT_MUST_INCLUDE_HTTPS(21206, HttpStatus.BAD_REQUEST, "Webhook endpoint URL must include HTTPS"),
  WEBHOOK_ENDPOINT_LOAD_ERROR(21207, HttpStatus.INTERNAL_SERVER_ERROR, "Get Webhook endpoint error"),
  //// RCS application
  RCS_APPLICATION_ID_NOT_VALID(21300, HttpStatus.UNAUTHORIZED, "Given applicationId not valid"),
  RCS_APPLICATION_CREATING_ERROR(21301, HttpStatus.INTERNAL_SERVER_ERROR, "Create RCS application error"),
  RCS_APPLICATION_DISABLING_ERROR(21302, HttpStatus.INTERNAL_SERVER_ERROR, "Delete RCS application error"),
  RCS_APPLICATION_UPDATING_ERROR(21303, HttpStatus.INTERNAL_SERVER_ERROR, "Update RCS application error"),
  RCS_APPLICATION_LOAD_ERROR(21304, HttpStatus.NOT_FOUND, "Get RCS application error"),
  RCS_APPLICATIONS_LOAD_ERROR(21305, HttpStatus.NOT_FOUND, "Get RCS applications error"),
  //// Vendor Payer
  VENDOR_PAYER_NOT_FOUND_ERROR(21400, HttpStatus.NOT_FOUND, "Vendor Payer not found error"),
  VENDOR_PAYER_CREATING_ERROR(21401, HttpStatus.INTERNAL_SERVER_ERROR, "Vendor Payer creating error"),
  VENDOR_PAYER_UPDATING_ERROR(21402, HttpStatus.INTERNAL_SERVER_ERROR, "Vendor Payer updating error"),
  VENDOR_PAYER_DELETING_ERROR(21403, HttpStatus.INTERNAL_SERVER_ERROR, "Vendor Payer deleting error"),
  VENDOR_PAYER_NOT_SUPPORTED_ERROR(21404, HttpStatus.INTERNAL_SERVER_ERROR, "Vendor Payer is not supporting such notification type or region"),
  VENDOR_PAYER_LOAD_ERROR(21405, HttpStatus.NOT_FOUND, "Vendor Payer load error"),
  //// Event subscription
  EVENT_SUBSCRIPTION_REGISTERING_ERROR(21500, HttpStatus.INTERNAL_SERVER_ERROR, "Registering feedback event subscription error"),
  EVENT_SUBSCRIPTION_LOAD_ERROR(21501, HttpStatus.INTERNAL_SERVER_ERROR, "Event subscription load error"),
  EVENT_SUBSCRIPTION_DELETING_ERROR(21502, HttpStatus.INTERNAL_SERVER_ERROR, "Event subscription delete error"),
  EVENT_SUBSCRIPTION_UNSUBSCRIBE_ERROR(21503, HttpStatus.INTERNAL_SERVER_ERROR, "Event subscription unsubscribe error"),
  EVENT_SUBSCRIPTION_SUBSCRIBE_ERROR(21504, HttpStatus.INTERNAL_SERVER_ERROR, "Event subscription subscribe error"),

  // Push
  /*
    template:               301xx
    record:                 302xx
    device:                 303xx
    application:            304xx
  */
  //// Template
  PUSH_TEMPLATE_CREATING_ERROR(30100, HttpStatus.INTERNAL_SERVER_ERROR, "Create push template error"),
  PUSH_TEMPLATE_UPDATING_ERROR(30101, HttpStatus.INTERNAL_SERVER_ERROR, "Update push template error"),
  PUSH_TEMPLATE_DISABLING_ERROR(30102, HttpStatus.INTERNAL_SERVER_ERROR, "Delete push template error"),
  PUSH_TEMPLATE_LOAD_ERROR(30103, HttpStatus.NOT_FOUND, "Get push template error"),
  PUSH_TEMPLATES_LOAD_ERROR(30104, HttpStatus.NOT_FOUND, "Get push templates error"),
  PUSH_TEMPLATE_PAYLOAD_CREATING_ERROR(30105, HttpStatus.INTERNAL_SERVER_ERROR, "Create push template payload error"),
  PUSH_TEMPLATE_PAYLOAD_LOAD_ERROR(30106, HttpStatus.NOT_FOUND, "Get push template payload error"),
  PUSH_TEMPLATE_PAYLOADS_LOAD_ERROR(30107, HttpStatus.NOT_FOUND, "Get push template payloads error"),
  PUSH_TEMPLATE_DEFAULT_LOCALE_PAYLOAD_LOAD_ERROR(30108, HttpStatus.NOT_FOUND, "Get push default locale template payload error"),
  PUSH_TEMPLATE_PAYLOADS_CREATING_ERROR(30109, HttpStatus.INTERNAL_SERVER_ERROR, "Create push template payloads error"),
  //// Record
  PUSH_RECORD_ENTRY_CREATING_ERROR(30200, HttpStatus.INTERNAL_SERVER_ERROR, "Create push record entry error"),
  PUSH_RECORD_ENTRIES_CREATING_ERROR(30201, HttpStatus.INTERNAL_SERVER_ERROR, "Create push record entries error"),
  PUSH_RECORD_CREATING_ERROR(30202, HttpStatus.INTERNAL_SERVER_ERROR, "Create push record error"),
  PUSH_RECORDS_CREATING_ERROR(30203, HttpStatus.INTERNAL_SERVER_ERROR, "Create push records error"),
  PUSH_RECORD_STATUS_UPDATING_ERROR(30204, HttpStatus.INTERNAL_SERVER_ERROR, "Update status of push record error"),
  PUSH_RECORD_UNREAD_COUNTING_ERROR(30205, HttpStatus.NOT_FOUND, "Count unread push record error"),
  PUSH_RECORD_ENTRY_LOAD_ERROR(30206, HttpStatus.NOT_FOUND, "Get push record entry error"),
  PUSH_RECORDS_LOAD_ERROR(30207, HttpStatus.NOT_FOUND, "Get push records error"),
  PUSH_RECORD_LOAD_ERROR(30208, HttpStatus.NOT_FOUND, "Get push record error"),
  PUSH_RECORD_QUERY_TARGET_NOT_SUPPORTED_ERROR(30209, HttpStatus.BAD_REQUEST, "Query target is not supported"),
  PUSH_RECORD_QUERY_TARGET_AND_QUERY_IS_NOT_EXISTS(30210, HttpStatus.BAD_REQUEST, "Both query and query target must be specified together"),
  PUSH_RECORD_ENTRY_SCHEDULES_CREATING_ERROR(30211, HttpStatus.INTERNAL_SERVER_ERROR, "Create push record schedules error"),
  PUSH_RECORD_ENTRY_UPDATING_ERROR(30212, HttpStatus.INTERNAL_SERVER_ERROR, "Update push record entry error"),
  //// Device
  PUSH_DEVICE_SAVING_ERROR(30300, HttpStatus.INTERNAL_SERVER_ERROR, "Save push device error"),
  PUSH_DEVICE_SAVING_DUPLICATE_INFORMATION_ERROR(30301, HttpStatus.INTERNAL_SERVER_ERROR, "Save duplicate push token error"),
  PUSH_DEVICE_DELETING_ERROR(30302, HttpStatus.INTERNAL_SERVER_ERROR, "Delete push device error"),
  PUSH_DEVICE_LOAD_ERROR(30303, HttpStatus.NOT_FOUND, "Get push device error"),
  PUSH_DEVICES_LOAD_ERROR(30304, HttpStatus.NOT_FOUND, "Get push devices error"),
  PUSH_DEVICE_MAPPING_ERROR(30305, HttpStatus.INTERNAL_SERVER_ERROR, "Map push device and alias error"),
  PUSH_DEVICE_UNMAPPING_ERROR(30306, HttpStatus.INTERNAL_SERVER_ERROR, "Unmap push device and alias error"),
  PUSH_DEVICE_NOT_FOUND_ERROR(30307, HttpStatus.NOT_FOUND, "Push device not found error"),
  PUSH_DEVICES_NOT_FOUND_ERROR(30308, HttpStatus.NOT_FOUND, "Push devices not found error"),
  PUSH_DEVICE_TYPE_ERROR(30309, HttpStatus.BAD_REQUEST, "Push devices have only 2 types DEVICE and ALIAS"),
  PUSH_DEVICE_FORMAT_ERROR(30310, HttpStatus.BAD_REQUEST, "Push devices id must be UUID format"),
  //// Application
  PUSH_APPLICATION_CONFIGURATION_ERROR(30400, HttpStatus.INTERNAL_SERVER_ERROR, "Invalid push application configuration error"),

  // Email
  /*
    template:               401xx
    record:                 402xx
    attachment:             403xx
    retry:                  404xx
    webhook:                405xx
  */
  //// Template
  EMAIL_TEMPLATE_CONTENT_NAME_DUPLICATE_ERROR(40100, HttpStatus.BAD_REQUEST, "Duplicate file name exists"),
  EMAIL_TEMPLATE_CREATING_ERROR(40101, HttpStatus.INTERNAL_SERVER_ERROR, "Create email template error"),
  EMAIL_TEMPLATE_UPDATING_ERROR(40102, HttpStatus.INTERNAL_SERVER_ERROR, "Update email template error"),
  EMAIL_TEMPLATE_DISABLING_ERROR(40103, HttpStatus.INTERNAL_SERVER_ERROR, "Delete email template error"),
  EMAIL_TEMPLATE_LOAD_ERROR(40104, HttpStatus.NOT_FOUND, "Get email template error"),
  EMAIL_TEMPLATES_LOAD_ERROR(40105, HttpStatus.NOT_FOUND, "Get email templates error"),
  EMAIL_TEMPLATE_PAYLOAD_CREATING_ERROR(40106, HttpStatus.INTERNAL_SERVER_ERROR, "Create email template payload error"),
  EMAIL_TEMPLATE_PAYLOAD_LOAD_ERROR(40107, HttpStatus.NOT_FOUND, "Get email template payload error"),
  EMAIL_TEMPLATE_PAYLOADS_LOAD_ERROR(40108, HttpStatus.NOT_FOUND, "Get email template payloads error"),
  EMAIL_TEMPLATE_DEFAULT_LOCALE_PAYLOAD_LOAD_ERROR(40109, HttpStatus.NOT_FOUND, "Get email default locale template payload error"),
  //// Record
  EMAIL_RECORD_ENTRY_CREATING_ERROR(40200, HttpStatus.INTERNAL_SERVER_ERROR, "Create email record entry error"),
  EMAIL_RECORD_ENTRIES_CREATING_ERROR(40201, HttpStatus.INTERNAL_SERVER_ERROR, "Create email record entries error"),
  EMAIL_RECORD_ENTRY_UPDATING_ERROR(40202, HttpStatus.INTERNAL_SERVER_ERROR, "Update email record entry error"),
  EMAIL_RECORD_CREATING_ERROR(40203, HttpStatus.INTERNAL_SERVER_ERROR, "Create email record error"),
  EMAIL_RECORDS_CREATING_ERROR(40204, HttpStatus.INTERNAL_SERVER_ERROR, "Create email records error"),
  EMAIL_RECORD_STATUS_UPDATING_ERROR(40205, HttpStatus.INTERNAL_SERVER_ERROR, "Update status of email record error"),
  EMAIL_RECORD_ENTRY_LOAD_ERROR(40206, HttpStatus.NOT_FOUND, "Get record entry error"),
  EMAIL_RECORD_ENTRIES_LOAD_ERROR(40207, HttpStatus.NOT_FOUND, "Get email entries error"),
  EMAIL_RECORD_LOAD_ERROR(40208, HttpStatus.NOT_FOUND, "Get email record error"),
  EMAIL_RECORDS_LOAD_ERROR(40209, HttpStatus.NOT_FOUND, "Get email records error"),
  EMAIL_RECORD_ENTRY_SCHEDULES_CREATING_ERROR(40210, HttpStatus.INTERNAL_SERVER_ERROR, "Create email record schedules error"),
  EMAIL_RECORD_SEARCH_FIELD_AND_KEYWORD_IS_NOT_EXISTS(40211, HttpStatus.BAD_REQUEST, "Both search keyword and field must be specified together"),
  //// Attachment
  EMAIL_ATTACHMENT_CREATING_ERROR(40300, HttpStatus.INTERNAL_SERVER_ERROR, "Create email attachment error"),
  EMAIL_ATTACHMENTS_NOT_FOUND_ERROR(40301, HttpStatus.NOT_FOUND, "Get email attachments of given ids not found error"),
  EMAIL_ATTACHMENTS_INVALID_UPDATING_ERROR(40302, HttpStatus.INTERNAL_SERVER_ERROR, "Updating invalid email attachments which are already attached in other template"),
  EMAIL_ATTACHMENTS_INVALID_EXTENSION_ERROR(40303, HttpStatus.FORBIDDEN, "Invalid file format; only allowed for (\"jpeg\", \"jpg\", \"png\", \"pdf\", \"doc\", \"docx\", \"xls\", \"xlsx\")"),
  EMAIL_ATTACHMENT_UPDATING_ERROR(40304, HttpStatus.INTERNAL_SERVER_ERROR, "Update email attachment error"),
  EMAIL_ATTACHMENT_DELETING_ERROR(40305, HttpStatus.INTERNAL_SERVER_ERROR, "Delete email attachment error"),
  EMAIL_ATTACHMENT_LOAD_ERROR(40306, HttpStatus.NOT_FOUND, "Get email attachment error"),
  //// Retry
  EMAIL_RETRY_BULK_SEND_ERROR(40400, HttpStatus.BAD_REQUEST, "Email can't retry bulk send"),
  EMAIL_RETRY_BOUNCED_AND_COMPLAINTS_SEND_ERROR(40401, HttpStatus.BAD_REQUEST, "Email can't retry bounced and complaint type send"),
  EMAIL_PIPELINE_RECORD_RETRY_ERROR(40402, HttpStatus.BAD_REQUEST, "Email can't retry pipeline record"),
  //// Webhook
  EMAIL_AWS_FEEDBACK_MARSHAL_ERROR(40500, HttpStatus.BAD_REQUEST, "Marshal aws email feedback status error"),
  EMAIL_WEBHOOK_REQUESTING_ERROR(40501, HttpStatus.INTERNAL_SERVER_ERROR, "Requesting email feedback webhook error"),
  EMAIL_WEBHOOK_REGISTERING_ENDPOINT_ERROR(40502, HttpStatus.INTERNAL_SERVER_ERROR, "Registering email feedback webhook error"),
  EMAIL_WEBHOOK_DELETING_ENDPOINT_ERROR(40503, HttpStatus.INTERNAL_SERVER_ERROR, "Deleting email feedback webhook error"),
  EMAIL_WEBHOOK_ENABLE_ENDPOINT_ERROR(40504, HttpStatus.INTERNAL_SERVER_ERROR, "Enabling email feedback webhook error"),
  EMAIL_WEBHOOK_DISABLE_ENDPOINT_ERROR(40505, HttpStatus.INTERNAL_SERVER_ERROR, "Disabling email feedback webhook error"),
  EMAIL_WEBHOOK_INVALID_ENDPOINT_ERROR(40506, HttpStatus.BAD_REQUEST, "Failed to send request to the webhook endpoint URL"),
  EMAIL_WEBHOOK_ENDPOINT_MUST_INCLUDE_HTTPS(40507, HttpStatus.BAD_REQUEST, "Webhook endpoint URL must include HTTPS"),


  // SMS
  /*
    template:                 501xx
    record:                   502xx
    send:                     503xx
    settings:                  504xx
    NHN Cloud SMS - common    505xx
    NHN Cloud SMS - channel   506xx
    NHN Cloud SMS - message   507xx
    Attachment:               508xx
    retry:                    509xx
    opt-out                   511xx
  */
  //// Template
  SMS_TEMPLATE_CREATING_ERROR(50100, HttpStatus.INTERNAL_SERVER_ERROR, "Create sms template error"),
  SMS_TEMPLATE_UPDATING_ERROR(50101, HttpStatus.INTERNAL_SERVER_ERROR, "Update sms template error"),
  SMS_TEMPLATE_DISABLING_ERROR(50102, HttpStatus.INTERNAL_SERVER_ERROR, "Delete sms template error"),
  SMS_TEMPLATE_PAYLOAD_LOAD_ERROR(50103, HttpStatus.NOT_FOUND, "Get sms template payload error"),
  SMS_TEMPLATE_PAYLOAD_WITH_ENTRY_LOAD_ERROR(50104, HttpStatus.NOT_FOUND, "Get sms template error"),
  SMS_TEMPLATES_LOAD_ERROR(50105, HttpStatus.INTERNAL_SERVER_ERROR, "Get sms templates error"),
  SMS_TEMPLATE_DEFAULT_PAYLOAD_LOAD_ERROR(50106, HttpStatus.NOT_FOUND, "Get sms default template payload error"),
  SMS_TEMPLATE_ATTACHMENT_READ_ERROR(50107, HttpStatus.INTERNAL_SERVER_ERROR, "Read multipart file bytes error"),
  //// Record
  SMS_RECORD_ENTRY_CREATING_ERROR(50200, HttpStatus.INTERNAL_SERVER_ERROR, "Create sms record entry error"),
  SMS_RECORD_ENTRIES_CREATING_ERROR(50201, HttpStatus.INTERNAL_SERVER_ERROR, "Create sms record entries error"),
  SMS_RECORD_ENTRY_UPDATING_ERROR(50202, HttpStatus.INTERNAL_SERVER_ERROR, "Update sms record entry error"),
  SMS_RECORD_CREATING_ERROR(50203, HttpStatus.INTERNAL_SERVER_ERROR, "Create sms record error"),
  SMS_RECORDS_CREATING_ERROR(50204, HttpStatus.INTERNAL_SERVER_ERROR, "Create sms records error"),
  SMS_RECORD_UPDATING_ERROR(50205, HttpStatus.INTERNAL_SERVER_ERROR, "Update sms record error"),
  SMS_RECORD_ENTRIES_LOAD_ERROR(50206, HttpStatus.NOT_FOUND, "Get sms record entries error"),
  SMS_RECORD_ENTRY_LOAD_ERROR(50207, HttpStatus.NOT_FOUND, "Get sms record entry error"),
  SMS_RECORD_STATUS_UPDATING_ERROR(50208, HttpStatus.INTERNAL_SERVER_ERROR, "Update sms record status error"),
  SMS_RECORD_LOAD_ERROR(50209, HttpStatus.NOT_FOUND, "Get sms record error"),
  SMS_RECORDS_LOAD_ERROR(50210, HttpStatus.NOT_FOUND, "Get sms records error"),
  SMS_RECORDS_SMS_TYPE_PARAMETER_INVALID_ERROR(50211, HttpStatus.BAD_REQUEST, "Sms type supported only SMS, LMS, MMS"),
  SMS_RECORD_ENTRY_SCHEDULES_CREATING_ERROR(50212, HttpStatus.INTERNAL_SERVER_ERROR, "Create sms record schedules error"),
  SMS_RECORD_SEARCH_FIELD_AND_KEYWORD_IS_NOT_EXISTS(50213, HttpStatus.BAD_REQUEST, "Both search keyword and field must be specified together"),
  SMS_RECORD_SEARCH_FIELD_NOT_SUPPORTED_ERROR(50214, HttpStatus.BAD_REQUEST, "Search field is not supported"),
  //// Send
  SMS_INVALID_RECEIVER_NUMBER_FORMAT_ERROR(50300, HttpStatus.BAD_REQUEST, "Invalid receiver number format error: %s"),
  SMS_CONTENT_BYTE_EXCEEDED_ERROR(50301, HttpStatus.BAD_REQUEST, "SMS/LMS/MMS content byte exceeded error"),
  SMS_FEATURE_NOT_SUPPORTED(50302, HttpStatus.BAD_REQUEST, "This SMS feature is not supported"),
  SMS_LIMIT_POLICY_NOT_SUPPORTED_ERROR(50303, HttpStatus.BAD_REQUEST, "This limit type is not supported"),
  SMS_NOT_ENABLED_INTERNATIONAL_SENDING(50304, HttpStatus.BAD_REQUEST, "International sending to this location is not possible"),
  SMS_ADVERTISEMENT_PARAMETER_INVALID_ERROR(50305, HttpStatus.BAD_REQUEST, "Invalid advertisement parameters; please check the following parameters set correctly: @senderName"),
  SMS_ADVERTISEMENT_NOT_ALLOWED_TIME(50306, HttpStatus.BAD_REQUEST, "Advertisement SMS is only allowed to be sent from 8 AM to 9 PM KST"),
  //// Webhook
  SMS_SETTINGS_NHN_FEEDBACK_MARSHAL_ERROR(50400, HttpStatus.BAD_REQUEST, "Marshal nhncloud sms feedback status error"),
  SMS_SETTINGS_WEBHOOK_REQUESTING_ERROR(50401, HttpStatus.INTERNAL_SERVER_ERROR, "Requesting sms feedback webhook error"),
  SMS_SETTINGS_WEBHOOK_REGISTERING_ENDPOINT_ERROR(50402, HttpStatus.INTERNAL_SERVER_ERROR, "Requesting sms feedback webhook error"),
  SMS_SETTINGS_WEBHOOK_DELETING_ENDPOINT_ERROR(50403, HttpStatus.INTERNAL_SERVER_ERROR, "Deleting sms feedback webhook error"),
  SMS_SETTINGS_WEBHOOK_ENABLE_ENDPOINT_ERROR(50404, HttpStatus.INTERNAL_SERVER_ERROR, "Enabling sms feedback webhook error"),
  SMS_SETTINGS_WEBHOOK_DISABLE_ENDPOINT_ERROR(50405, HttpStatus.INTERNAL_SERVER_ERROR, "Disabling sms feedback webhook error"),
  SMS_SETTINGS_WEBHOOK_INVALID_ENDPOINT_ERROR(50406, HttpStatus.BAD_REQUEST, "Failed to send request to the webhook endpoint URL"),
  SMS_SETTINGS_WEBHOOK_ENDPOINT_MUST_INCLUDE_HTTPS(50407, HttpStatus.BAD_REQUEST, "Webhook endpoint URL must include HTTPS"),
  SMS_SETTINGS_AWS_FEEDBACK_MARSHAL_ERROR(50408, HttpStatus.BAD_REQUEST, "Marshal AWS sms feedback status error"),
  SMS_SETTINGS_ADVERTISEMENT_SAVE_ERROR(50409, HttpStatus.INTERNAL_SERVER_ERROR, "Advertisement setting save error"),
  SMS_SETTINGS_ADVERTISEMENT_DELETE_ERROR(50410, HttpStatus.INTERNAL_SERVER_ERROR, "Advertisement setting delete error"),
  SMS_SETTINGS_ADVERTISEMENT_LOAD_ERROR(50411, HttpStatus.INTERNAL_SERVER_ERROR, "Advertisement setting load error"),
  SMS_SETTINGS_ADVERTISEMENT_DELETE_TEMPLATE_EXISTS_ERROR(50412, HttpStatus.CONFLICT, "Advertisement setting delete error; one or more advertisement type template still exist"),
  SMS_SETTINGS_ADVERTISEMENT_DELETE_OPT_OUT_STILL_IN_USE_ERROR(50413, HttpStatus.CONFLICT, "Advertisement setting delete error; one or more advertisement opt out setting still exist"),
  SMS_SETTINGS_ADVERTISEMENT_OPT_OUT_DELETE_ERROR(50414, HttpStatus.INTERNAL_SERVER_ERROR, "Advertisement opt-out setting delete error"),
  SMS_SETTINGS_ADVERTISEMENT_OPT_OUT_SAVE_ERROR(50415, HttpStatus.INTERNAL_SERVER_ERROR, "Advertisement opt-out setting save error"),
  SMS_SETTINGS_ADVERTISEMENT_NOT_FOUND_ERROR(50416, HttpStatus.NOT_FOUND, "Advertisement setting not found"),
  SMS_SETTINGS_ADVERTISEMENT_DUPLICATE_ERROR(50417, HttpStatus.CONFLICT, "Duplicate advertisement setting"),
  SMS_SETTINGS_ADVERTISEMENT_OPT_OUT_DUPLICATE_ERROR(50418, HttpStatus.CONFLICT, "Duplicate advertisement opt-out setting"),
  SMS_SETTINGS_ADVERTISEMENT_OPT_OUT_LOAD_ERROR(50419, HttpStatus.CONFLICT, "Advertisement opt-out setting load error"),
  SMS_SETTINGS_ADVERTISEMENT_OPT_OUT_INVALID_KR_ERROR(50420, HttpStatus.BAD_REQUEST, "Advertisement opt-out number for Korea is invalid; it must be satisfying 080[0-9-]+"),
  SMS_SETTINGS_ADVERTISEMENT_OPT_OUT_NOT_FOUND_ERROR(50421, HttpStatus.NOT_FOUND, "Advertisement setting not found"),
  //// NHN Cloud SMS - common
  SMS_NHN_CLOUD_API_ERROR(50500, HttpStatus.INTERNAL_SERVER_ERROR, "NHN Cloud client error"),
  SMS_COMMON_INVALID_API_REQUEST(50501, HttpStatus.INTERNAL_SERVER_ERROR, "Failed due to invalid request"),
  SMS_COMMON_NON_EXISTENT_API(50502, HttpStatus.NOT_FOUND, "API does not exist"),
  //// NHN Cloud SMS - channel

  //// NHN Cloud SMS - message
  SMS_RECIPIENT_IS_MISSING(50700, HttpStatus.BAD_REQUEST, "Recipient is missing"),
  SMS_ATTACHMENT_NAME_IS_INVALID(50701, HttpStatus.BAD_REQUEST, "Name of attached file is invalid"),
  SMS_ATTACHMENT_EXTENSION_IS_INVALID(50702, HttpStatus.BAD_REQUEST, "Extension of attached file is not jpg or jpeg"),
  SMS_ATTACHMENT_EXTENSION_IS_NOT_EXIST(50703, HttpStatus.BAD_REQUEST, "The attachment has expired or does not exist"),
  SMS_ATTACHMENT_FILE_SIZE_ERROR(50704, HttpStatus.BAD_REQUEST, "Attached file is sized 300KB or more"),
  SMS_MESSAGE_TITLE_OR_BODY_IS_MISSING(50705, HttpStatus.BAD_REQUEST, "Title or body is missing"),
  SMS_MESSAGE_TITLE_OR_BODY_EXCEEDED_MAX_BYTE(50706, HttpStatus.BAD_REQUEST, "Title or body exceed maximum byte"),
  SMS_MESSAGE_RECIPIENT_NUMBER_IS_MISSING(50707, HttpStatus.BAD_REQUEST, "Recipient number is missing"),
  SMS_MESSAGE_RECIPIENT_NUMBER_IS_INVALID(50708, HttpStatus.BAD_REQUEST, "Recipient number is invalid"),
  SMS_MESSAGE_REQUEST_DATE_IS_INVALID(50709, HttpStatus.BAD_REQUEST, "Request date and time is set earlier than the current time"),
  SMS_MESSAGE_NOT_ALLOWED_CHARACTER(50710, HttpStatus.BAD_REQUEST, "Title or body includes characters that are not allowed (e.g. emojis)"),
  SMS_MESSAGE_INVALID_COUNTRY_CODE(50711, HttpStatus.BAD_REQUEST, "Invalid countryCode for sending"),
  SMS_MESSAGE_INTERNATIONAL_MESSAGE_BLOCKED(50712, HttpStatus.BAD_REQUEST, "International sending blocked by service"),
  SMS_MESSAGE_COUNTRY_CODE_BLOCKED(50713, HttpStatus.BAD_REQUEST, "Blocked country by service"),
  SMS_MESSAGE_INDICATOR_BLOCKED(50714, HttpStatus.BAD_REQUEST, "Blocked by total indicator"),
  SMS_INTERNATIONAL_MESSAGE_BODY_EXCEEDED_MAX_LENGTH(50715, HttpStatus.BAD_REQUEST, "International message body exceed maximum length"),
  SMS_MESSAGE_NOT_REGISTERED_SENDNO(50716, HttpStatus.BAD_REQUEST, "Not registered senderNumber"),
  SMS_MESSAGE_AD_GUIDEMENT_IS_MISSING(50717, HttpStatus.BAD_REQUEST, "The body must contain auth guide ment."),
  //// Attachment
  SMS_ATTACHMENT_CREATING_ERROR(50800, HttpStatus.INTERNAL_SERVER_ERROR, "Create sms attachment error"),
  SMS_ATTACHMENTS_NOT_FOUND_ERROR(50801, HttpStatus.NOT_FOUND, "Get sms attachments of given ids not found error"),
  SMS_ATTACHMENTS_INVALID_UPDATING_ERROR(50802, HttpStatus.INTERNAL_SERVER_ERROR, "Updating invalid sms attachments which are already attached in other template"),
  SMS_ATTACHMENTS_INVALID_EXTENSION_ERROR(50803, HttpStatus.FORBIDDEN, "Invalid file format; only allowed for (\"jpeg\", \"jpg\")"),
  SMS_ATTACHMENTS_FILE_NAME_LENGTH_EXCEEDED_ERROR(50804, HttpStatus.BAD_REQUEST, "File name length(45 Bytes) exceeded"),
  SMS_ATTACHMENTS_FILE_SIZE_EXCEEDED_ERROR(50805, HttpStatus.BAD_REQUEST, "File size(300 KB) exceeded"),
  SMS_ATTACHMENTS_FILE_TOTAL_SIZE_EXCEEDED_ERROR(50806, HttpStatus.BAD_REQUEST, "Total file size(800 KB) exceeded"),
  SMS_ATTACHMENTS_FILE_COUNT_EXCEEDED_ERROR(50807, HttpStatus.BAD_REQUEST, "Can't include more than 3 attachments in MMS template"),
  SMS_ATTACHMENT_UPDATING_ERROR(50808, HttpStatus.INTERNAL_SERVER_ERROR, "Update sms attachment error"),
  SMS_ATTACHMENT_DELETING_ERROR(50809, HttpStatus.INTERNAL_SERVER_ERROR, "Delete sms attachment error"),
  SMS_ATTACHMENT_LOAD_ERROR(50810, HttpStatus.NOT_FOUND, "Get sms attachment error"),
  SMS_ATTACHMENT_NOT_FOUND_ERROR(50811, HttpStatus.NOT_FOUND, "Get sms attachment of given id not found error"),
  SMS_ATTACHMENTS_REQUIRE_MMS_TEMPLATE_ERROR(50812, HttpStatus.BAD_REQUEST, "Sending attachments requires the template to be of type MMS"),
  //// Retry
  SMS_PIPELINE_RECORD_RETRY_ERROR(50900, HttpStatus.BAD_REQUEST, "Sms can't retry pipeline record"),
  SMS_RECORD_RETRY_STATUS_ERROR(50901, HttpStatus.BAD_REQUEST, "Sms only can retry delivery failed status"),
  //// Sender Number
  SMS_SENDER_NUMBER_NOT_FOUND_ERROR(51000, HttpStatus.NOT_FOUND, "Get sms sender number not found error"),
  SMS_SENDER_NUMBER_ALREADY_SENT(51001, HttpStatus.BAD_REQUEST, "This number has already been sent a token"),
  SMS_SENDER_NUMBER_TOKEN_EXCEED_SEND_DAILY_MAX_COUNT(51002, HttpStatus.BAD_REQUEST, "You have exceeded the daily limit of 10 attempts"),
  SMS_SENDER_NUMBER_TOKEN_IS_EXPIRED(51003, HttpStatus.BAD_REQUEST, "The token has expired"),
  SMS_SENDER_NUMBER_TOKEN_IS_WRONG(51004, HttpStatus.BAD_REQUEST, "The token does not match the token provided"),
  SMS_SENDER_NUMBER_CREATING_ERROR(51005, HttpStatus.INTERNAL_SERVER_ERROR, "Create sms senderNumber error"),
  SMS_SENDER_NUMBER_ALREADY_REGISTERED(51006, HttpStatus.BAD_REQUEST, "This number already registered"),
  //// Opt-Out
  SMS_OPT_OUTED_NUMBER_ONLY_SUPPORTED_BY_NHN(51100, HttpStatus.BAD_REQUEST, "Sms opt-outed number is only supported by NHN type"),
  SMS_OPT_OUTED_NUMBER_ONLY_SUPPORTED_IN_KOREA(51101, HttpStatus.BAD_REQUEST, "Sms opt-outed number is only supported in KOREA region"),

  //// NHN Cloud SMS - template

  // Kakaotalk
  /*
    template:                 601xx
    record:                   602xx
    send:                     603xx
    webhook:                  604xx
    NHN Cloud KTB - common    605xx
    NHN Cloud KTB - channel   606xx
    NHN Cloud KTB - message   607xx
    NHN Cloud KTB - template  608xx
    retry:                    609xx
  */
  //// Template
  KAKAOTALK_TEMPLATE_CREATING_ERROR(60100, HttpStatus.INTERNAL_SERVER_ERROR, "Create kakaotalk template error"),
  KAKAOTALK_TEMPLATES_LOAD_ERROR(60101, HttpStatus.INTERNAL_SERVER_ERROR, "Get kakaotalk templates error"),
  KAKAOTALK_TEMPLATE_LOAD_ERROR(60102, HttpStatus.INTERNAL_SERVER_ERROR, "Get kakaotalk template error"),
  KAKAOTALK_TEMPLATE_DISABLING_ERROR(60103, HttpStatus.INTERNAL_SERVER_ERROR, "Delete kakaotalk template error"),
  KAKAOTALK_TEMPLATE_ATTACHMENT_READ_ERROR(60104, HttpStatus.INTERNAL_SERVER_ERROR, "Read multipart file bytes error"),
  KAKAOTALK_TEMPLATE_ATTACHMENT_INVALID_EXTENSION_ERROR(60105, HttpStatus.FORBIDDEN, "Invalid file format; only allowed for (\"jpg\", \"png\")"),
  //// Record
  KAKAOTALK_RECORD_ENTRY_CREATING_ERROR(60200, HttpStatus.INTERNAL_SERVER_ERROR, "Create kakaotalk record entry error"),
  KAKAOTALK_RECORD_ENTRIES_CREATING_ERROR(60201, HttpStatus.INTERNAL_SERVER_ERROR, "Create kakaotalk record entries error"),
  KAKAOTALK_RECORD_ENTRY_UPDATING_ERROR(60202, HttpStatus.INTERNAL_SERVER_ERROR, "Update kakaotalk record entry error"),
  KAKAOTALK_RECORD_CREATING_ERROR(60203, HttpStatus.INTERNAL_SERVER_ERROR, "Create kakaotalk record error"),
  KAKAOTALK_RECORDS_CREATING_ERROR(60204, HttpStatus.INTERNAL_SERVER_ERROR, "Create kakaotalk records error"),
  KAKAOTALK_RECORD_STATUS_UPDATING_ERROR(60205, HttpStatus.INTERNAL_SERVER_ERROR, "Update kakaotalk record status error"),
  KAKAOTALK_RECORD_ENTRIES_LOAD_ERROR(60206, HttpStatus.INTERNAL_SERVER_ERROR, "Get kakaotalk record entries error"),
  KAKAOTALK_RECORD_ENTRY_LOAD_ERROR(60207, HttpStatus.INTERNAL_SERVER_ERROR, "Get kakaotalk record entry error"),
  KAKAOTALK_RECORDS_LOAD_ERROR(60208, HttpStatus.INTERNAL_SERVER_ERROR, "Get kakaotalk records error"),
  KAKAOTALK_RECORD_LOAD_ERROR(60209, HttpStatus.INTERNAL_SERVER_ERROR, "Get kakaotalk record error"),
  //// Send
  KAKAOTALK_INVALID_RECEIVER_NUMBER_FORMAT_ERROR(60300, HttpStatus.BAD_REQUEST, "Invalid receiver number format error"),
  /// / Webhook
  KAKAOTALK_NHN_FEEDBACK_MARSHAL_ERROR(60400, HttpStatus.BAD_REQUEST, "Marshal nhncloud kakaotalk feedback status error"),
  KAKAOTALK_WEBHOOK_REQUESTING_ERROR(60401, HttpStatus.INTERNAL_SERVER_ERROR, "Deleting kakaotalk feedback webhook error"),
  KAKAOTALK_WEBHOOK_REGISTERING_ENDPOINT_ERROR(60402, HttpStatus.INTERNAL_SERVER_ERROR, "Requesting kakaotalk feedback webhook error"),
  KAKAOTALK_WEBHOOK_DELETING_ENDPOINT_ERROR(60403, HttpStatus.INTERNAL_SERVER_ERROR, "Deleting kakaotalk feedback webhook error"),
  KAKAOTALK_WEBHOOK_ENABLE_ENDPOINT_ERROR(60404, HttpStatus.INTERNAL_SERVER_ERROR, "Enabling kakaotalk feedback webhook error"),
  KAKAOTALK_WEBHOOK_DISABLE_ENDPOINT_ERROR(60405, HttpStatus.INTERNAL_SERVER_ERROR, "Disabling kakaotalk feedback webhook error"),
  KAKAOTALK_WEBHOOK_INVALID_ENDPOINT_ERROR(60406, HttpStatus.BAD_REQUEST, "Failed to send request to the webhook endpoint URL"),
  KAKAOTALK_WEBHOOK_ENDPOINT_MUST_INCLUDE_HTTPS(60407, HttpStatus.BAD_REQUEST, "Webhook endpoint URL must include HTTPS"),
  //// NHN Cloud KTB - common
  KAKAOTALK_COMMON_VENDOR_API_FAILED(60500, HttpStatus.INTERNAL_SERVER_ERROR, "Vendor request API failed"),
  KAKAOTALK_COMMON_INVALID_API_REQUEST(60501, HttpStatus.INTERNAL_SERVER_ERROR, "Failed due to invalid request"),
  KAKAOTALK_COMMON_NON_EXISTENT_API(60502, HttpStatus.NOT_FOUND, "API does not exist"),
  //// NHN Cloud KTB - channel
  KAKAOTALK_CHANNEL_TOKEN_ERROR(60600, HttpStatus.INTERNAL_SERVER_ERROR, "Registration failed for Plus Friend token"),
  KAKAOTALK_CHANNEL_ALREADY_EXIST(60601, HttpStatus.BAD_REQUEST, "Already registered Kakaotalk channel"),
  KAKAOTALK_CHANNEL_NOT_ACTIVATED(60602, HttpStatus.BAD_REQUEST, "Kakaotalk channel is not activated status"),
  KAKAOTALK_CHANNEL_IS_BLOCKED(60603, HttpStatus.BAD_REQUEST, "Kakaotalk channel is blocked status"),
  //// NHN Cloud KTB - message
  KAKAOTALK_MESSAGE_TEMPLATE_PARAMETER_LENGTH_ERROR(60700, HttpStatus.BAD_REQUEST, "When template variables are substituted, if the difference exceeds 14 characters"),
  KAKAOTALK_MESSAGE_BUTTON_IS_INVALID(60701, HttpStatus.BAD_REQUEST, "Invalid button parameter"),
  KAKAOTALK_MESSAGE_CONTENT_LENGTH_ERROR(60702, HttpStatus.BAD_REQUEST, "Failed due to template body with above 1,000 characters"),
  KAKAOTALK_MESSAGE_IMAGE_IS_MISSING(60703, HttpStatus.BAD_REQUEST, "ImageLink is missing for attached image"),
  KAKAOTALK_MESSAGE_TITLE_IS_INVALID(60704, HttpStatus.BAD_REQUEST, "Invalid template title"),
  KAKAOTALK_MESSAGE_ITEM_PARAMETER_IS_INVALID(60705, HttpStatus.BAD_REQUEST, "Invalid template item parameter"),
  KAKAOTALK_MESSAGE_ITEM_HIGHLIGHT_PARAMETER_IS_INVALID(60706, HttpStatus.BAD_REQUEST, "Invalid template highlight parameter"),
  KAKAOTALK_MESSAGE_HEADER_LENGTH_ERROR(60707, HttpStatus.BAD_REQUEST, "Template header length exceeds 16 characters"),
  KAKAOTALK_MESSAGE_CONTENT_LENGTH_ERROR_WITH_ITEMLIST(60708, HttpStatus.BAD_REQUEST, "Failed due to template body with above 700 characters with item list"),
  KAKAOTALK_MESSAGE_INVALID_QUICK_REPLY(60709, HttpStatus.BAD_REQUEST, "Invalid queickReply"),
  KAKAOTALK_MESSAGE_EXCEEDED_MAX_BUTTONS(60710, HttpStatus.BAD_REQUEST, "When sending with quickReply included, the maximum number of buttons cannot exceed 2"),
  KAKAOTALK_MESSAGE_ALL_RECIPIENTS_FAILED(60711, HttpStatus.BAD_REQUEST, "Request of all recipients requesting delivery failed"),
  //// NHN Cloud KTB - template
  KAKAOTALK_TEMPLATE_BUTTON_NAME_REQUIRED(60800, HttpStatus.BAD_REQUEST, "Button name/mobile link(linkMo) is required for free button-type templates."),
  KAKAOTALK_TEMPLATE_ALREADY_EXIST_NAME_CODE(60801 /*used in front*/, HttpStatus.BAD_REQUEST, "Template code or template name already exists"),
  KAKAOTALK_TEMPLATE_DOES_NOT_EXIST(60802, HttpStatus.BAD_REQUEST, "Template does not exist"),
  KAKAOTALK_TEMPLATE_PARAMETER_ERROR(60803, HttpStatus.BAD_REQUEST, "Error in template parameter to send"),
  KAKAOTALK_TEMPLATE_INVALID_TEMPLATE_STATUS(60804, HttpStatus.BAD_REQUEST, "Error in template status(when requested for delivery before approval)"),
  KAKAOTALK_TEMPLATE_INVALID_BUTTON_URL(60805, HttpStatus.BAD_REQUEST, "Button URL must include http:// or https://."),
  KAKAOTALK_TEMPLATE_INVALID_BUTTON_TYPE_USAGE(60806, HttpStatus.BAD_REQUEST, "If there is an AL(appLink) in the template, at least two of schemeAndroid, schemeIos, LinkMo must be entered."),
  KAKAOTALK_TEMPLATE_QUERY_BUTTON_NO_URL(60807, HttpStatus.BAD_REQUEST, "Query delivery button type does not allow the input of button URL."),
  KAKAOTALK_TEMPLATE_BUTTON_NAME_MISSING(60808, HttpStatus.BAD_REQUEST, "Button name does not exist."),
  KAKAOTALK_TEMPLATE_BODY_MISMATCH(60809, HttpStatus.BAD_REQUEST, "Template body does not match."),
  KAKAOTALK_TEMPLATE_BUTTON_MISMATCH(60810, HttpStatus.BAD_REQUEST, "Template button does not match."),
  KAKAOTALK_TEMPLATE_MODIFICATION_UNAVAILABLE(60811, HttpStatus.BAD_REQUEST, "Unavailable to modify template(either approved or rejected)"),
  KAKAOTALK_TEMPLATE_INVALID_BUTTON_TYPE(60812, HttpStatus.BAD_REQUEST, "Invalid button type"),
  KAKAOTALK_TEMPLATE_EMPHASIZED_TEMPLATE_FIELDS_REQUIRED(60813, HttpStatus.BAD_REQUEST, "Requires templateTitle and templateSubtitle for Emphasized templates"),
  KAKAOTALK_TEMPLATE_SUBTITLE_REPLACEMENT_UNAVAILABLE(60814, HttpStatus.BAD_REQUEST, "Unable to use replacement variable for templateSubtitle"),
  KAKAOTALK_TEMPLATE_EXTRA_INFO_TEMPLATE_REQUIRED(60815, HttpStatus.BAD_REQUEST, "Requires templateExtra for Extra Information-type templates"),
  KAKAOTALK_TEMPLATE_MIXED_PURPOSES_TEMPLATE_REQUIRED(60816, HttpStatus.BAD_REQUEST, "Requires templateExtra and templateAd for Mixed-purposes templates"),
  KAKAOTALK_TEMPLATE_EXTRA_REPLACEMENT_UNAVAILABLE(60817, HttpStatus.BAD_REQUEST, "Unable to use replacement variable for templateExtra"),
  KAKAOTALK_TEMPLATE_INVALID_CA_BUTTON_TYPE(60818, HttpStatus.BAD_REQUEST, "CA-type button can be registration only for Ad-included or Mixed Purposes-type templates"),
  KAKAOTALK_TEMPLATE_INVALID_AC_BUTTON_POSITION(60819, HttpStatus.BAD_REQUEST, "AC-type button must be used alone or positioned at the top"),
  KAKAOTALK_TEMPLATE_INVALID_AC_BUTTON_NAME(60820, HttpStatus.BAD_REQUEST, "AC-type button name can only be \"채널 추가\""),
  KAKAOTALK_TEMPLATE_HIGHLIGHT_NONE_INVALID_FIELDS(60821, HttpStatus.BAD_REQUEST, "When registering template highlight type as NONE, templateTitle and templateSubtitle fields cannot be included"),
  KAKAOTALK_TEMPLATE_MAX_VARIABLES_EXCEEDED(60822, HttpStatus.BAD_REQUEST, "A maximum of 20 template variables can be included"),
  KAKAOTALK_TEMPLATE_INVALID_VARIABLE_FORMAT(60823, HttpStatus.BAD_REQUEST, "Template variables can only contain letters, numbers, special characters ('-', ''), and must be within 20 characters"),
  KAKAOTALK_TEMPLATE_IMAGE_TYPE_INVALID_IMAGE(60824, HttpStatus.BAD_REQUEST, "For emphasize type 'IMAGE', imageUrl and imageName are required"),
  KAKAOTALK_TEMPLATE_INVALID_DELETABLE_STATUS(60825, HttpStatus.BAD_REQUEST, "Only template with REJECTED status can be deleted"),
  /// Retry
  KAKAOTALK_PIPELINE_RECORD_RETRY_ERROR(60900, HttpStatus.BAD_REQUEST, "Kakaotalk can't retry pipeline record"),
  KAKAOTALK_RECORD_RETRY_STATUS_ERROR(60901, HttpStatus.BAD_REQUEST, "Kakaotalk only can retry delivery failed status"),

  // Pipeline
  /*
    specification: 701xx
    send: 702xx
    record: 703xx
   */
  //// Specification
  PIPELINE_SPEC_CREATING_ERROR(70101, HttpStatus.INTERNAL_SERVER_ERROR, "Create pipeline specification error"),
  PIPELINE_SPEC_LOAD_ERROR(70102, HttpStatus.NOT_FOUND, "Pipeline of given pipeline id not found"),
  PIPELINE_SPECS_LOAD_ERROR(70103, HttpStatus.NOT_FOUND, "Pipeline specification not found"),
  PIPELINE_META_LOAD_ERROR(70104, HttpStatus.NOT_FOUND, "Load pipeline meta error"),
  PIPELINE_META_CREATING_ERROR(70105, HttpStatus.INTERNAL_SERVER_ERROR, "Create pipeline meta error"),
  PIPELINE_META_UPDATING_ERROR(70106, HttpStatus.INTERNAL_SERVER_ERROR, "Update pipeline meta error"),
  PIPELINE_META_DELETING_ERROR(70107, HttpStatus.INTERNAL_SERVER_ERROR, "Delete pipeline meta error"),
  PIPELINE_STEPS_CREATING_ERROR(70108, HttpStatus.INTERNAL_SERVER_ERROR, "Create pipeline steps error"),
  PIPELINE_SEND_CONVERT_JSON_ERROR(70201, HttpStatus.INTERNAL_SERVER_ERROR, "Failed to convert Json String"),
  PIPELINE_SEND_FAILED_ERROR(70202, HttpStatus.INTERNAL_SERVER_ERROR, "Failed to send pipeline message"),
  PIPELINE_RECORD_LOAD_ERROR(70301, HttpStatus.NOT_FOUND, "Pipeline record does not exist"),

  // Bulk send
  /*
    send: 801xx
    recipient: 802xx
    aip-gw: 803xx
   */
  //// send
  BULK_SEND_TYPE_ERROR(80101, HttpStatus.BAD_REQUEST, "Request must be set within initial/continuous send"),
  BULK_SEND_RETRY_EXCEEDED_ERROR(80102, HttpStatus.INTERNAL_SERVER_ERROR, "Bulk send retry count exceeded"),
  BULK_SEND_SCHEDULE_TIME_ERROR(80103, HttpStatus.BAD_REQUEST, "Invalid scheduledAt: cannot be in the past"),
  BULK_SEND_REQUEST_CLOSED_AT_ERROR(80104, HttpStatus.BAD_REQUEST, "Invalid requestClosedAt: must be before or equal to submitClosedAt"),
  BULK_SEND_SUBMIT_CLOSED_AT_ERROR(80105, HttpStatus.BAD_REQUEST, "Invalid submitClosedAt: must be after scheduledAt"),
  //// recipient
  BULK_RECIPIENT_EXCEL_READ_ERROR(80201, HttpStatus.BAD_REQUEST, "Read excel file error"),
  BULK_RECIPIENT_GROUP_NOT_FOUND_ERROR(80202, HttpStatus.NOT_FOUND, "Recipient group not found"),
  BULK_RECIPIENT_GROUP_EXPIRED(80203, HttpStatus.BAD_REQUEST, "Recipient group expired"),
  BULK_RECIPIENT_GROUP_ALREADY_LOCKED(80204, HttpStatus.BAD_REQUEST, "Recipient group already used by other request"),
  BULK_RECIPIENT_EXCEL_CREATE_DIRECTORY_ERROR(80205, HttpStatus.INTERNAL_SERVER_ERROR, "Creating directory for excel error"),
  BULK_RECIPIENT_EXCEL_SET_PERMISSION_ERROR(80206, HttpStatus.INTERNAL_SERVER_ERROR, "Setting permission for excel error"),
  BULK_RECIPIENT_EXCEL_NO_RECEIVERS_FOUND(80207, HttpStatus.BAD_REQUEST, "No receivers found in excel"),
  //// aip-gw
  AIP_GATEWAY_IS_LABELED_OR_PROTECTED_ERROR(80301, HttpStatus.INTERNAL_SERVER_ERROR, "AIPGW isLabeledOrProtected API error"),
  AIP_GATEWAY_DECRYPT_FILE_ERROR(80302, HttpStatus.INTERNAL_SERVER_ERROR, "AIPGW DecryptFile API error"),

  // WhatsApp
  /*
    common:                   810xx
    template:                 820xx
    record:                   830xx
    send:                     840xx
  */
  //// Common
  WHATSAPP_COMMON_VENDOR_FAILED(81000, HttpStatus.BAD_REQUEST, "Vendor API is failed. reason: %s"),
  //// Template
  WHATSAPP_TEMPLATE_CREATING_ERROR(82000, HttpStatus.INTERNAL_SERVER_ERROR, "Create WhatsApp template error"),
  WHATSAPP_TEMPLATES_LOAD_ERROR(82001, HttpStatus.INTERNAL_SERVER_ERROR, "Get WhatsApp templates error"),
  WHATSAPP_TEMPLATE_LOAD_ERROR(82002, HttpStatus.INTERNAL_SERVER_ERROR, "Get WhatsApp template error"),
  WHATSAPP_TEMPLATE_ALREADY_REGISTERED(82003, HttpStatus.BAD_REQUEST, "This template (sender, name, language) already registered"),
  //// Record
  WHATSAPP_RECORD_STATUS_UPDATING_ERROR(83000, HttpStatus.INTERNAL_SERVER_ERROR, "Update WhatsApp record status error"),
  WHATSAPP_RECORD_ENTRY_SCHEDULES_CREATING_ERROR(83001, HttpStatus.INTERNAL_SERVER_ERROR, "Create WhatsApp record schedules error"),
  WHATSAPP_RECORD_ENTRY_SCHEDULES_LOAD_ERROR(83002, HttpStatus.INTERNAL_SERVER_ERROR, "Load WhatsApp record schedules error"),
  WHATSAPP_RECORD_ENTRY_LOAD_ERROR(83003, HttpStatus.NOT_FOUND, "Get WhatsApp record entry load error"),
  WHATSAPP_RECORD_CREATING_ERROR(83004, HttpStatus.INTERNAL_SERVER_ERROR, "Create WhatsApp record failed"),
  WHATSAPP_RECORD_ENTRY_CREATING_ERROR(83005, HttpStatus.INTERNAL_SERVER_ERROR, "Create WhatsApp record entry failed"),
  WHATSAPP_RECORD_SLICE_LOAD_ERROR(83006, HttpStatus.NOT_FOUND, "Get WhatsApp record slice load error"),
  WHATSAPP_RECORD_SINGLE_LOAD_ERROR(83007, HttpStatus.NOT_FOUND, "Get WhatsApp record single load error"),
  WHATSAPP_RECORD_COUNT_ERROR(83008, HttpStatus.NOT_FOUND, "Get WhatsApp record count error"),
  //// Send
  WHATSAPP_SEND_TEMPLATE_MESSAGE_VENDOR_FAILED(84001, HttpStatus.INTERNAL_SERVER_ERROR, "Sending template message API is failed (vendor). reason: %s"),
  WHATSAPP_SEND_TEMPLATE_MESSAGE_TICKET_PRODUCE_FAILED(84002, HttpStatus.INTERNAL_SERVER_ERROR, "Sending template message API is failed (event produce). reason: %s"),
  WHATSAPP_SEND_RETRY_EXCEEDED_FAILED(84003, HttpStatus.INTERNAL_SERVER_ERROR, "Sending WhatsApp retry count exceeded. reason: %s"),
  WHATSAPP_SEND_REQUEST_TICKET_ERROR(84004, HttpStatus.INTERNAL_SERVER_ERROR, "Sending WhatsApp ticket not published error: %s"),

  // RCS
  /*
    common:                   910xx
    template:                 920xx
    record:                   930xx
    send:                     940xx
  */
  //// Common
  RCS_COMMON_VENDOR_FAILED(91000, HttpStatus.BAD_REQUEST, "Vendor API is failed. reason: %s"),
  //// Template
  RCS_TEMPLATE_CREATING_ERROR(92000, HttpStatus.INTERNAL_SERVER_ERROR, "Create RCS template error"),
  RCS_TEMPLATES_LOAD_ERROR(92001, HttpStatus.INTERNAL_SERVER_ERROR, "Get RCS templates error"),
  RCS_TEMPLATE_LOAD_ERROR(92002, HttpStatus.INTERNAL_SERVER_ERROR, "Get RCS template error"),
  RCS_TEMPLATE_ALREADY_REGISTERED(92003, HttpStatus.BAD_REQUEST, "This template already registered"),
  RCS_TEMPLATE_UPDATING_ERROR(92004, HttpStatus.INTERNAL_SERVER_ERROR, "Update RCS template error"),
  //// Record
  RCS_RECORD_STATUS_UPDATING_ERROR(93000, HttpStatus.INTERNAL_SERVER_ERROR, "Update RCS record status error"),
  RCS_RECORD_ENTRY_SCHEDULES_CREATING_ERROR(93001, HttpStatus.INTERNAL_SERVER_ERROR, "Create RCS record schedules error"),
  RCS_RECORD_ENTRY_SCHEDULES_LOAD_ERROR(93002, HttpStatus.INTERNAL_SERVER_ERROR, "Load RCS record schedules error"),
  RCS_RECORD_ENTRY_LOAD_ERROR(93003, HttpStatus.NOT_FOUND, "Get RCS record entry load error"),
  RCS_RECORD_CREATING_ERROR(93004, HttpStatus.INTERNAL_SERVER_ERROR, "Create RCS record failed"),
  RCS_RECORD_ENTRY_CREATING_ERROR(93005, HttpStatus.INTERNAL_SERVER_ERROR, "Create RCS record entry failed"),
  RCS_RECORD_SLICE_LOAD_ERROR(93006, HttpStatus.NOT_FOUND, "Get RCS record slice load error"),
  RCS_RECORD_SINGLE_LOAD_ERROR(93007, HttpStatus.NOT_FOUND, "Get RCS record single load error"),
  RCS_RECORD_COUNT_ERROR(93008, HttpStatus.NOT_FOUND, "Get RCS record count error"),
  //// Send
  RCS_SEND_RETRY_EXCEEDED_FAILED(94000, HttpStatus.INTERNAL_SERVER_ERROR, "Sending RCS retry count exceeded. reason: %s"),
  RCS_SEND_REQUEST_TICKET_ERROR(94001, HttpStatus.INTERNAL_SERVER_ERROR, "Sending RCS ticket not published error: %s"),
  RCS_SEND_MESSAGE_VENDOR_FAILED(94002, HttpStatus.INTERNAL_SERVER_ERROR, "Sending message API is failed (vendor). reason: %s");

  private final Integer responseCode;
  private final HttpStatus httpStatus;
  private final String message;

  private static final Map<Integer, ErrorType> ERROR_CODE_MAP;

  ErrorType(final int responseCode, @NonNull final HttpStatus httpStatus, @NonNull final String message) {
    this.responseCode = responseCode;
    this.httpStatus = httpStatus;
    this.message = message;
  }

  static {
    ERROR_CODE_MAP = Arrays.stream(ErrorType.values())
        .collect(Collectors.toUnmodifiableMap(ErrorType::getResponseCode, errorType -> errorType));
  }

  public ErrorType getErrorType(final int responseCode) {
    return ERROR_CODE_MAP.get(responseCode);
  }
}
