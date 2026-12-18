CREATE TABLE IF NOT EXISTS `email_records`
(
    `id`              int(11)       NOT NULL AUTO_INCREMENT,
    `product_id`      varbinary(64) DEFAULT NULL,
    `application_id`  varbinary(64) NOT NULL,
    `entry_id`        varbinary(64) NOT NULL,
    `collector_id`    bigint        DEFAULT NULL,
    `record_sequence` bigint        DEFAULT NULL,
    `payload_id`      int           NOT NULL,
    `template_id`     binary(16)    DEFAULT NULL,
    `template_name`   varchar(101)  DEFAULT NULL,
    `sender_email`    varchar(127)  NOT NULL,
    `sender_name`     varchar(127)  NOT NULL,
    `from_email`      varchar(255)  DEFAULT NULL,
    `from_name`       varchar(255)  DEFAULT NULL,
    `recipient_email` blob          NOT NULL,
    `recipient_name`  blob,
    `to_email`        varchar(255)  DEFAULT NULL,
    `to_name`         varchar(255)  DEFAULT NULL,
    `locale`          varchar(15)   DEFAULT NULL,
    `subject`         blob          NOT NULL,
    `text`            longblob,
    `delivery_type`   varchar(31)   DEFAULT NULL,
    `html`            longblob,
    `status`          varchar(31)   DEFAULT NULL,
    `csp_result_code` VARCHAR(45)   DEFAULT NULL,
    `aws_message_id`  varchar(127)  DEFAULT NULL,
    `requested_at`    datetime(6)   DEFAULT NULL,
    `submitted_at`    datetime(6)   DEFAULT NULL,
    `delivered_at`    datetime(6)   DEFAULT NULL,
    `failed_at`       datetime(6)   DEFAULT NULL,
    `opened_at`       datetime(6)   DEFAULT NULL,
    `clicked_at`      datetime(6)   DEFAULT NULL,
    `failed_reason`   text,
    `bounce_type`     varchar(127)  DEFAULT NULL,
    `bounce_sub_type` varchar(127)  DEFAULT NULL,
    `event_type`      varchar(15)   DEFAULT NULL,
    `able_to_resend`  bit(1)        DEFAULT NULL,
    `created_at`      datetime(6)   NOT NULL,
    `created_by`      varchar(255)  NOT NULL,
    `updated_at`      datetime(6)   NOT NULL,
    `updated_by`      varchar(255)  NOT NULL,
    PRIMARY KEY (`id`, `created_at`),
    KEY `UK_email_records_01` (`entry_id`, `collector_id`, `record_sequence`),
    KEY `IX_email_records_01` (`application_id`, `entry_id`, `created_at`),
    KEY `IX_email_records_02` (`product_id`, `created_at`),
    KEY `IX_email_records_03` (`aws_message_id`),
    KEY `IX_email_records_04` (`created_at`, `product_id`)
);

CREATE TABLE IF NOT EXISTS `email_record_entries`
(
    `id`                binary(16)   NOT NULL,
    `product_id`        binary(16)  DEFAULT NULL,
    `application_id`    binary(16)  DEFAULT NULL,
    `send_type`         varchar(10) DEFAULT NULL,
    `sender_email`      varchar(127) DEFAULT NULL,
    `template_id`       binary(16) DEFAULT NULL,
    `template_name`     varchar(101) DEFAULT NULL,
    `published_at`      datetime(6)  NOT NULL,
    `request_closed_at` datetime(6) DEFAULT NULL,
    `submit_closed_at`  datetime(6) DEFAULT NULL,
    `scheduled_at`      datetime(6) DEFAULT NULL,
    `canceled_at`       datetime(6) DEFAULT NULL,
    `resent_by_record_id`       binary(16) DEFAULT NULL,
    `resend_status`     varchar(31) DEFAULT NULL,
    `created_at`        datetime(6)  NOT NULL,
    `created_by`        varchar(255) NOT NULL,
    `updated_at`        datetime(6)  NOT NULL,
    `updated_by`        varchar(255) NOT NULL,
    PRIMARY KEY (`id`, `created_at`),
    KEY `IX_email_record_entries_01` (`application_id`, `created_at`)
    );

CREATE TABLE IF NOT EXISTS `email_template_entries`
(
    `id`             varbinary(64) NOT NULL,
    `product_id`     varbinary(64) DEFAULT NULL,
    `application_id` varbinary(64) DEFAULT NULL,
    `name`           varchar(101)  NOT NULL,
    `description`    varchar(1001) DEFAULT NULL,
    `default_locale` varchar(15)   NOT NULL,
    `enabled`        bit(1)        NOT NULL,
    `created_at`     datetime(6)   NOT NULL,
    `created_by`     varchar(255)  NOT NULL,
    `updated_at`     datetime(6)   NOT NULL,
    `updated_by`     varchar(255)  NOT NULL,
    PRIMARY KEY (`id`),
    KEY `IX_email_template_entries_01` (`product_id`)
);

CREATE TABLE IF NOT EXISTS `email_template_payloads`
(
    `id`             int           NOT NULL AUTO_INCREMENT,
    `product_id`     varbinary(64) DEFAULT NULL,
    `application_id` varbinary(64) DEFAULT NULL,
    `entry_id`       varbinary(64) NOT NULL,
    `locale`         varchar(15)   DEFAULT NULL,
    `subject`        text          NOT NULL,
    `text`           longtext,
    `delivery_type`  varchar(31)   DEFAULT NULL,
    `html`           longtext,
    `archived`       bit(1)        NOT NULL,
    `created_at`     datetime(6)   NOT NULL,
    `created_by`     varchar(255)  NOT NULL,
    PRIMARY KEY (`id`),
    KEY `IX_email_template_payloads_01` (`product_id`, `entry_id`, `archived`),
    KEY `IX_email_template_payloads_02` (`entry_id`)
);

CREATE TABLE IF NOT EXISTS `email_template_attachments`
(
    `id`             int           NOT NULL AUTO_INCREMENT,
    `product_id`     varbinary(64) NOT NULL,
    `application_id` varbinary(64) DEFAULT NULL,
    `entry_id`       varbinary(64) DEFAULT NULL,
    `payload_id`     int           DEFAULT NULL,
    `content`        bit(1)        DEFAULT b'0',
    `filename`       varchar(255)  DEFAULT NULL,
    `location`       varchar(255)  DEFAULT NULL,
    `size`           bigint        DEFAULT NULL,
    `deleted`        bit(1)        DEFAULT NULL,
    `created_at`     datetime(6)   DEFAULT NULL,
    `created_by`     varchar(255)  DEFAULT NULL,
    PRIMARY KEY (`id`)
);

CREATE TABLE IF NOT EXISTS `email_record_attachments`
(
    `id`              int        NOT NULL AUTO_INCREMENT,
    `product_id`      binary(16) NOT NULL,
    `application_id`  binary(16)   DEFAULT NULL,
    `record_entry_id` binary(16)   DEFAULT NULL,
    `record_id`       int          DEFAULT NULL,
    `template_id`     binary(16) NOT NULL,
    `payload_id`      int        NOT NULL,
    `filename`        varchar(255) DEFAULT NULL,
    `location`        varchar(255) DEFAULT NULL,
    `size`            bigint       DEFAULT NULL,
    `content`         bit(1)       DEFAULT b'0',
    `created_at`      datetime(6)  DEFAULT NULL,
    `created_by`      varchar(255) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `IX_email_record_attachments_01` (`record_id`)
);

CREATE TABLE IF NOT EXISTS `email_webhook_endpoints`
(
    `id`         int           NOT NULL AUTO_INCREMENT,
    `product_id` varbinary(64) NOT NULL,
    `event_type` varchar(100)  NOT NULL,
    `url`        varchar(255)  NOT NULL,
    `enabled`    bit(1) DEFAULT 1,
    `created_at` datetime(6)   NOT NULL,
    `created_by` varchar(255)  NOT NULL,
    `updated_at` datetime(6)   NOT NULL,
    `updated_by` varchar(255)  NOT NULL,
    PRIMARY KEY (`id`),
    KEY `IX_email_webhook_endpoints_01` (`product_id`, `event_type`)
);

