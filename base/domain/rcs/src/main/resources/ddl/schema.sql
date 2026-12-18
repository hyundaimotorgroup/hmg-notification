-- Partition 필요

-- created_at 기준 월 단위 파티션 필요

CREATE TABLE `rcs_record_entries`
(
    `id`                binary(16)   NOT NULL,
    `product_id`        binary(16)   NOT NULL,
    `application_id`    binary(16)   NOT NULL,
    `template_id`       binary(16)   NOT NULL,
    `template_name`     varchar(101) DEFAULT NULL,
    `tracking_key`      varchar(255) DEFAULT NULL,
    `message_mode`      varchar(15)  NOT NULL, # TEMPLATE / FREE_FORM
    `vendor_target`     varchar(15)  NOT NULL, # INFOBIP
    `send_type`         varchar(10)  NOT NULL, # SINGLE / BULK
    `request_closed_at` datetime(6)  DEFAULT NULL,
    `submit_closed_at`  datetime(6)  DEFAULT NULL,
    `scheduled_at`      datetime(6)  DEFAULT NULL,
    `canceled_at`       datetime(6)  DEFAULT NULL,
    `created_at`        datetime(6)  NOT NULL,
    `created_by`        varchar(255) NOT NULL,
    `updated_at`        datetime(6)  NOT NULL,
    `updated_by`        varchar(255) NOT NULL,
    PRIMARY KEY (`id`, `created_at`),
    KEY `IX_rcs_record_entries_01` (`application_id`, `created_at`)
);

-- created_at 기준 월 단위 파티션 필요
CREATE TABLE `rcs_records`
(
    `id`                            bigint       NOT NULL AUTO_INCREMENT,
    `product_id`                    binary(16)   NOT NULL,
    `application_id`                binary(16)   NOT NULL,
    `entry_id`                      binary(16)   NOT NULL,
    `global_unique_id`              bigint         DEFAULT NULL,
    `template_id`                   binary(16)     DEFAULT NULL,
    `template_name`                 varchar(101)   DEFAULT NULL,
    `payload_id`                    bigint         DEFAULT NULL,
    `parameter`                     blob,
    `message_mode`                  varchar(15)  NOT NULL, # TEMPLATE / FREE_FORM
    `sender`                        varchar(15)  NOT NULL,
    `tracking_key`                  varchar(255)   DEFAULT NULL,
    `idempotency_key`               varchar(255)   DEFAULT NULL,
    `send_type`                     varchar(15)  NOT NULL, # SINGLE / BULK
    `recipient_number`              blob         NOT NULL,
    `country_code`                  int            DEFAULT NULL,
    `status`                        varchar(31)  NOT NULL,
    `vendor_target`                 varchar(15)  NOT NULL,
    `vendor_request_id`             varchar(255)   DEFAULT NULL,
    `vendor_message_id`             varchar(255)   DEFAULT NULL,
    `requested_at`                  datetime(6)    DEFAULT NULL,
    `submitted_at`                  datetime(6)    DEFAULT NULL,
    `delivered_at`                  datetime(6)    DEFAULT NULL,
    `failed_at`                     datetime(6)    DEFAULT NULL,
    `seen_at`                       datetime(6)    DEFAULT NULL,
    `vendor_send_result_code`       varchar(15)    DEFAULT NULL,
    `vendor_send_result_status`     varchar(255)   DEFAULT NULL,
    `vendor_delivery_result_code`   varchar(15)    DEFAULT NULL,
    `vendor_delivery_result_status` varchar(255)   DEFAULT NULL,
    `vendor_delivery_error_code`    varchar(15)    DEFAULT NULL,
    `vendor_delivery_error_status`  varchar(255)   DEFAULT NULL,
    `total_message_parts`           bigint         DEFAULT NULL,
    `total_message_price`           decimal(24, 8) DEFAULT NULL,
    `currency`                      varchar(15)    DEFAULT NULL,
    `traffic_type`                  varchar(15)    DEFAULT NULL,
    `failed_reason`                 varchar(255)   DEFAULT NULL,
    `able_to_resend`                bit(1)         DEFAULT NULL,
    `created_at`                    datetime(6)  NOT NULL,
    `created_by`                    varchar(255) NOT NULL,
    `updated_at`                    datetime(6)  NOT NULL,
    `updated_by`                    varchar(255) NOT NULL,
    PRIMARY KEY (`id`, `created_at`),
    KEY `IX_rcs_records_01` (`entry_id`, `global_unique_id`),
    KEY `IX_rcs_records_02` (`application_id`, `entry_id`, `created_at`),
    KEY `IX_rcs_records_03` (`vendor_message_id`, `created_at`)
);

create table rcs_inbound_messages
(
    id                  int unsigned auto_increment,
    product_id          binary(16)     not null,
    application_id      binary(16)     not null,
    record_entry_id     binary(16)     not null,
    record_id           int unsigned   not null,
    vendor_message_id   varchar(255)   not null,
    sender              varchar(15)    not null,
    recipient_number    blob           not null,
    message_json        blob           not null,
    received_at         datetime(6)    not null,
    total_message_price decimal(24, 8) null,
    currency            varchar(15)    null,
    traffic_type        varchar(15)    not null,
    created_by          varchar(255)   not null,
    created_at          datetime(6)    not null,
    PRIMARY KEY (id, created_at)
);