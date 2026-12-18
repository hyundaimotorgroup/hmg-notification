CREATE TABLE IF NOT EXISTS `sms_record_entries`
(
    `id`                  varbinary(64) NOT NULL,
    `product_id`          varbinary(64) NOT NULL,
    `application_id`      varbinary(64) NOT NULL,
    `send_type`           varchar(10)  DEFAULT NULL,
    `template_id`         binary(16)   DEFAULT NULL,
    `template_name`       varchar(101) DEFAULT NULL,
    `type`                varchar(15)  DEFAULT NULL,
    `delivery_type`       varchar(255) DEFAULT NULL,
    `sender_number`       varchar(15)  DEFAULT NULL,
    `opt_out_number`      varchar(255) DEFAULT NULL,
    `opt_out_type`        varchar(31)  DEFAULT NULL,
    `limit_policy`        varchar(15)  DEFAULT NULL,
    `published_at`        datetime(6)   NOT NULL,
    `request_closed_at`   datetime(6)  DEFAULT NULL,
    `submit_closed_at`    datetime(6)  DEFAULT NULL,
    `scheduled_at`        datetime(6)  DEFAULT NULL,
    `canceled_at`         datetime(6)  DEFAULT NULL,
    `created_at`          datetime(6)   NOT NULL,
    `created_by`          varchar(255)  NOT NULL,
    `updated_at`          datetime(6)   NOT NULL,
    `updated_by`          varchar(255)  NOT NULL,
    `resend_status`       varchar(31)  DEFAULT NULL,
    `resent_by_record_id` binary(16)   DEFAULT NULL,
    PRIMARY KEY (`id`, `created_at`),
    KEY `IX_sms_record_entries_01` (`application_id`, `created_at`)
);

CREATE TABLE IF NOT EXISTS `sms_records`
(
    `id`                  int(11)       NOT NULL AUTO_INCREMENT,
    `product_id`          varbinary(64) NOT NULL,
    `application_id`      varbinary(64) NOT NULL,
    `entry_id`            varbinary(64) NOT NULL,
    `collector_id`        bigint                 DEFAULT NULL,
    `record_sequence`     bigint                 DEFAULT NULL,
    `billing_key`         VARCHAR(31)            DEFAULT NULL,
    `payload_id`          int                    DEFAULT NULL,
    `template_id`         binary(16)             DEFAULT NULL,
    `template_name`       varchar(101)  NOT NULL,
    `type`                varchar(15)   NOT NULL,
    `delivery_type`       VARCHAR(255)  NOT NULL DEFAULT 'GENERAL',
    `sender_number`       varchar(15)   NOT NULL,
    `recipient_number`    blob          NOT NULL,
    `opt_out_number`      VARCHAR(255)           DEFAULT NULL,
    `opt_out_type`        VARCHAR(31)            DEFAULT NULL,
    `country_code`        INT,
    `status`              varchar(31)            DEFAULT NULL,
    `title`               blob                   DEFAULT NULL,
    `body`                blob          NOT NULL,
    `request_target`      varchar(15)            DEFAULT NULL,
    `nhn_request_id`      varchar(255)           DEFAULT NULL,
    `nhn_recipient_seq`   bigint                 DEFAULT NULL,
    `csp_message_id`      varchar(255)           DEFAULT NULL,
    `csp_recipient_seq`   bigint                 DEFAULT NULL,
    `requested_at`        datetime(6)            DEFAULT NULL,
    `submitted_at`        datetime(6)            DEFAULT NULL,
    `delivered_at`        datetime(6)            DEFAULT NULL,
    `failed_at`           datetime(6)            DEFAULT NULL,
    `failed_reason`       text                   DEFAULT NULL,
    `nhn_result_code`     varchar(127)           DEFAULT NULL,
    `nhn_message_status`  varchar(127)           DEFAULT NULL,
    `csp_result_code`     varchar(127)           DEFAULT NULL,
    `csp_message_status`  varchar(255)           DEFAULT NULL,
    `total_message_parts` bigint                 DEFAULT '1',
    `total_message_price` double                 DEFAULT '0',
    `total_carrier_fee`   double                 DEFAULT '0',
    `created_at`          datetime(6)   NOT NULL,
    `created_by`          varchar(255)  NOT NULL,
    `updated_at`          datetime(6)   NOT NULL,
    `updated_by`          varchar(255)  NOT NULL,
    `able_to_resend`      BIT(1)                 DEFAULT NULL,
    PRIMARY KEY (`id`, `created_at`),
    KEY `UK_sms_records_01` (`entry_id`, `collector_id`, `record_sequence`),
    KEY `IX_sms_records_01` (`application_id`, `entry_id`, `created_at`),
    KEY `IX_sms_records_02` (`product_id`, `created_at`),
    KEY `IX_sms_records_03` (`nhn_request_id`, `nhn_recipient_seq`),
    KEY `IX_sms_records_04` (`created_at`, `product_id`),
    KEY `IX_sms_records_05` (`csp_message_id`, `csp_recipient_seq`),
    KEY `IX_sms_records_06` (`product_id`, `entry_id`, `created_at` DESC, `type`),
    KEY `IX_sms_records_07` (`product_id`, `template_name`, `created_at` DESC, `type`),
    KEY `IX_sms_records_08` (`product_id`, `sender_number`, `created_at` DESC, `type`),
    KEY `IX_sms_records_00` (`product_id`, `recipient_number`, `created_at` DESC, `type`),
    KEY `IX_sms_records_10` (`product_id`, `opt_out_number`, `created_at` DESC, `type`),
    KEY `IX_sms_records_11` (`product_id`, `billing_key`, `created_at` DESC, `type`)
);

CREATE TABLE IF NOT EXISTS `sms_template_entries`
(
    `id`             varbinary(64) NOT NULL,
    `product_id`     varbinary(64) NOT NULL,
    `application_id` varbinary(64) DEFAULT NULL,
    `name`           varchar(101)  NOT NULL,
    `description`    varchar(1001) DEFAULT NULL,
    `enabled`        bit(1)        NOT NULL,
    `created_at`     datetime(6)   NOT NULL,
    `created_by`     varchar(255)  NOT NULL,
    `updated_at`     datetime(6)   NOT NULL,
    `updated_by`     varchar(255)  NOT NULL,
    PRIMARY KEY (`id`),
    KEY `IX_sms_template_entries_02` (`product_id`)
);

CREATE TABLE IF NOT EXISTS `sms_template_payloads`
(
    `id`                               int(11)       NOT NULL AUTO_INCREMENT,
    `product_id`                       varbinary(64) NOT NULL,
    `application_id`                   varbinary(64)          DEFAULT NULL,
    `entry_id`                         varbinary(64) NOT NULL,
    `type`                             varchar(15)   NOT NULL,
    `delivery_type`                    VARCHAR(31)   NOT NULL DEFAULT 'GENERAL',
    `advertisement_opt_out_setting_id` INT(32)                DEFAULT NULL,
    `title`                            varchar(200)           DEFAULT NULL,
    `body`                             varchar(4000) NOT NULL,
    `archived`                         bit(1)        NOT NULL,
    `created_at`                       datetime(6)   NOT NULL,
    `created_by`                       varchar(255)  NOT NULL,
    `updated_at`                       datetime(6)   NOT NULL,
    `updated_by`                       varchar(255)  NOT NULL,
    PRIMARY KEY (`id`)
);

CREATE TABLE IF NOT EXISTS `sms_webhook_endpoints`
(
    `id`         int(11)       NOT NULL AUTO_INCREMENT,
    `product_id` varbinary(64) NOT NULL,
    `event_type` varchar(100)  NOT NULL,
    `url`        varchar(255)  NOT NULL,
    `enabled`    bit(1) DEFAULT NULL,
    `created_at` datetime(6)   NOT NULL,
    `created_by` varchar(255)  NOT NULL,
    `updated_at` datetime(6)   NOT NULL,
    `updated_by` varchar(255)  NOT NULL,
    PRIMARY KEY (`id`),
    KEY `IX_sms_webhook_endpoints_01` (`product_id`, `event_type`)
);

CREATE TABLE IF NOT EXISTS `sms_template_attachments`
(
    `id`                int(11)    NOT NULL AUTO_INCREMENT,
    `product_id`        binary(16) NOT NULL,
    `entry_id`          binary(16)   DEFAULT NULL,
    `payload_id`        int(11)      DEFAULT NULL,
    `content`           bit(1)       DEFAULT 0,
    `filename`          varchar(255) DEFAULT NULL,
    `location`          varchar(255) DEFAULT NULL,
    `size`              bigint(20)   DEFAULT NULL,
    `deleted`           bit(1)       DEFAULT NULL,
    `csp_attachment_id` int(11)      DEFAULT NULL,
    `csp_attached_at`   varchar(255) DEFAULT NULL,
    `created_at`        datetime(6)  DEFAULT NULL,
    `created_by`        varchar(255) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `IX_sms_template_attachments_01` (`entry_id`, `deleted`),
    KEY `IX_sms_template_attachments_02` (`payload_id`, `deleted`)

);

CREATE TABLE IF NOT EXISTS `sms_sender_numbers`
(
    `id`            int(11)      NOT NULL AUTO_INCREMENT,
    `product_id`    binary(16)   NOT NULL,
    `sender_number` varchar(255) NOT NULL,
    `created_at`    datetime(6)  NOT NULL,
    `created_by`    varchar(255) DEFAULT NULL,
    `updated_at`    datetime(6)  DEFAULT NULL,
    `updated_by`    varchar(255) DEFAULT NULL,
    `expired_at`    datetime(6)  DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `IX_sms_sender_numbers_01` (`product_id`, `sender_number`),
    KEY `IX_sms_sender_numbers_02` (`expired_at`)
);

CREATE TABLE IF NOT EXISTS `sms_advertisement_settings`
(
    `id`                 INT(32)      NOT NULL AUTO_INCREMENT,
    `product_id`         BINARY(16)   NOT NULL,
    `country_code`       VARCHAR(4)   NOT NULL,
    `send_advertisement` BIT(1)       NOT NULL,
    `send_after_night`   BIT(1)       NOT NULL,
    `created_at`         DATETIME(6)  NOT NULL,
    `created_by`         VARCHAR(255) NOT NULL,
    `updated_at`         DATETIME(6)  NOT NULL,
    `updated_by`         VARCHAR(255) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `UK_sms_advertisement_settings_01` (`product_id`, `country_code`)
);

CREATE TABLE IF NOT EXISTS `sms_advertisement_opt_out_settings`
(
    `id`                       INT(32)      NOT NULL AUTO_INCREMENT,
    `product_id`               BINARY(16)   NOT NULL,
    `advertisement_setting_id` INT(32)      NOT NULL,
    `number`                   VARCHAR(15)  NOT NULL,
    `type`                     VARCHAR(15) DEFAULT 'EXTERNAL',
    `created_at`               DATETIME(6)  NOT NULL,
    `created_by`               VARCHAR(255) NOT NULL,
    `updated_at`               DATETIME(6)  NOT NULL,
    `updated_by`               VARCHAR(255) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `UK_sms_advertisement_opt_out_settings_01` (`product_id`, `number`),
    KEY `IX_sms_advertisement_opt_out_settings_01` (`product_id`, `advertisement_setting_id`)
);
