CREATE TABLE IF NOT EXISTS `push_devices`
(
    `id`               varbinary(64) NOT NULL,
    `application_id`   varbinary(64) NOT NULL,
    `token`            varchar(255)  NOT NULL,
    `push_credential`  varchar(5)   DEFAULT NULL,
    `locale`           varchar(15)   NOT NULL,
    `aws_endpoint_arn` varchar(255) DEFAULT NULL,
    `device_uuid`      varchar(255) DEFAULT NULL,
    `model`            varchar(63)  DEFAULT NULL,
    `os`               varchar(15)  DEFAULT NULL,
    `os_version`       varchar(127) DEFAULT NULL,
    `platform`         varchar(127)  NOT NULL,
    `app_version`      varchar(127) DEFAULT NULL,
    `created_at`       datetime(6)   NOT NULL,
    `created_by`       varchar(255)  NOT NULL,
    `updated_at`       datetime(6)   NOT NULL,
    `updated_by`       varchar(255)  NOT NULL,
    PRIMARY KEY (`id`),
    KEY `IX_push_devices_01` (`application_id`, `token`)
);

CREATE TABLE IF NOT EXISTS `push_mappings`
(
    `id`             INT(11)      NOT NULL AUTO_INCREMENT,
    `product_id`     BINARY(16)   NOT NULL,
    `application_id` BINARY(16)   NOT NULL,
    `device_id`      BINARY(16)   NOT NULL,
    `alias_id`       INT(11)      NOT NULL,
    `created_at`     DATETIME(6)  NOT NULL,
    `created_by`     VARCHAR(255) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_push_mappings_01` (`application_id`, `alias_id`),
    UNIQUE KEY `uk_push_mappings_02` (`application_id`, `device_id`)
);

CREATE TABLE IF NOT EXISTS `push_aliases`
(
    `id`             INT(11)      NOT NULL AUTO_INCREMENT,
    `product_id`     BINARY(16)   NOT NULL,
    `application_id` BINARY(16)   NOT NULL,
    `name`           VARCHAR(255) NOT NULL,
    `created_at`     DATETIME(6)  NOT NULL,
    `created_by`     VARCHAR(255) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_push_aliases_01` (`application_id`, `name`)
);

CREATE TABLE IF NOT EXISTS `push_record_entries`
(
    `id`                varbinary(64) NOT NULL,
    `product_id`        varbinary(64) DEFAULT NULL,
    `application_id`    varbinary(64) NOT NULL,
    `send_type`         varchar(10)   DEFAULT NULL,
    `template_id`       binary(16)    DEFAULT NULL,
    `template_name`     varchar(101)  DEFAULT NULL,
    `request_closed_at` datetime(6)   DEFAULT NULL,
    `submit_closed_at`  datetime(6)   DEFAULT NULL,
    `scheduled_at`      datetime(6)   DEFAULT NULL,
    `canceled_at`       datetime(6)   DEFAULT NULL,
    `resent_by_record_id`       binary(16)   DEFAULT NULL,
    `resend_status`     varchar(31)   DEFAULT NULL,
    `created_at`        datetime(6)   NOT NULL,
    `created_by`        varchar(255)  NOT NULL,
    PRIMARY KEY (`id`, `created_at`),
    KEY `IX_push_record_entries_01` (`application_id`, `created_at`)
);

CREATE TABLE IF NOT EXISTS `push_records`
(
    `id`                    int(11)       NOT NULL AUTO_INCREMENT,
    `product_id`            varbinary(64) DEFAULT NULL,
    `application_id`        varbinary(64) NOT NULL,
    `entry_id`              varbinary(64) NOT NULL,
    `collector_id`          bigint        DEFAULT NULL,
    `record_sequence`       binary        DEFAULT NULL,
    `device_id`             binary(16)    NOT NULL,
    `method_key`            varchar(31)   NOT NULL,
    `payload_id`            int(11)       DEFAULT NULL,
    `template_id`           binary(16)    DEFAULT NULL,
    `template_name`         varchar(101)  NOT NULL,
    `token`                 varchar(255)  NOT NULL,
    `alias`                 varchar(255)  DEFAULT NULL,
    `locale`                varchar(15)   NOT NULL,
    `device_uuid`           varchar(255)  DEFAULT NULL,
    `model`                 varchar(63)   DEFAULT NULL,
    `os`                    varchar(15)   DEFAULT NULL,
    `os_version`            varchar(127)  DEFAULT NULL,
    `platform`              varchar(127)  DEFAULT NULL,
    `app_version`           varchar(127)  DEFAULT NULL,
    `status`                varchar(31)   DEFAULT NULL,
    `aws_message_id`        varchar(127)  DEFAULT NULL,
    `aws_payload_encrypted` blob          DEFAULT NULL,
    `aws_payload`           text          DEFAULT NULL,
    `requested_at`          datetime(6)   DEFAULT NULL,
    `submitted_at`          datetime(6)   DEFAULT NULL,
    `delivered_at`          datetime(6)   DEFAULT NULL,
    `read_at`               datetime(6)   DEFAULT NULL,
    `clicked_at`            datetime(6)   DEFAULT NULL,
    `failed_at`             datetime(6)   DEFAULT NULL,
    `failed_reason`         text          DEFAULT NULL,
    `able_to_resend`        bit(1)        DEFAULT NULL,
    `created_at`            datetime(6)   NOT NULL,
    `created_by`            varchar(255)  NOT NULL,
    `updated_at`            datetime(6)   NOT NULL,
    `updated_by`            varchar(255)  NOT NULL,
    PRIMARY KEY (`id`, `created_at`),
    KEY `IX_push_records_01` (`application_id`, `entry_id`, `created_at`),
    KEY `IX_push_records_02` (`application_id`, `device_id`, `status`),
    KEY `IX_push_records_03` (`application_id`, `device_id`, `created_at`),
    KEY `IX_push_records_04` (`created_at`, `product_id`),
    KEY `IX_push_records_05` (`application_id`, `alias`, `status`),
    KEY `IX_push_records_06` (`application_id`, `template_name`, `status`),
    KEY `IX_push_records_07` (`application_id`, `template_id`, `status`)
);

CREATE TABLE IF NOT EXISTS `push_record_tags`
(
    `application_id` binary(16)   NOT NULL,
    `record_id`      int(11)      NOT NULL,
    `name`           varchar(15)  NOT NULL,
    `created_at`     datetime(6)  NOT NULL,
    `created_by`     varchar(255) NOT NULL,
    PRIMARY KEY (`application_id`, `record_id`, `name`),
    KEY `IX_push_record_tags_01` (`record_id`)
);

CREATE TABLE IF NOT EXISTS `push_template_entries`
(
    `id`             varbinary(64) NOT NULL,
    `product_id`     varbinary(64) DEFAULT NULL,
    `application_id` varbinary(64) NOT NULL,
    `name`           varchar(101)  NOT NULL,
    `description`    varchar(1001) DEFAULT NULL,
    `is_basic_mode`  bit           DEFAULT b'0',
    `default_locale` varchar(7)    NOT NULL,
    `enabled`        bit(1)        NOT NULL,
    `created_at`     datetime(6)   NOT NULL,
    `created_by`     varchar(255)  NOT NULL,
    `updated_at`     datetime(6)   NOT NULL,
    `updated_by`     varchar(255)  NOT NULL,
    PRIMARY KEY (`id`),
    KEY `IX_push_template_entries_01` (`updated_at`),
    KEY `IX_push_template_entries_02` (`product_id`)
);

CREATE TABLE IF NOT EXISTS `push_template_tags`
(
    `application_id` binary(16)   NOT NULL,
    `entry_id`       binary(16)   NOT NULL,
    `name`           varchar(15)  NOT NULL,
    `created_at`     datetime(6)  NOT NULL,
    `created_by`     varchar(255) NOT NULL,
    PRIMARY KEY (`application_id`, `entry_id`, `name`)
);

CREATE TABLE IF NOT EXISTS `push_template_payloads`
(
    `id`              int(11)       NOT NULL AUTO_INCREMENT,
    `product_id`      varbinary(64) DEFAULT NULL,
    `application_id`  varbinary(64) NOT NULL,
    `entry_id`        varbinary(64) NOT NULL,
    `apns_payload`    text          DEFAULT NULL,
    `gcm_payload`     text          DEFAULT NULL,
    `locale`          varchar(7)    NOT NULL,
    `default_payload` text          DEFAULT NULL,
    `archived`        bit(1)        NOT NULL,
    `created_at`      datetime(6)   NOT NULL,
    `created_by`      varchar(255)  NOT NULL,
    PRIMARY KEY (`id`)
);

CREATE TABLE IF NOT EXISTS `push_message_schedules`
(

    record_entry_id   binary(16)   not null,
    product_id        binary(16)   not null,
    application_id    binary(16)   not null,
    template_entry_id binary(16)   null,
    status            varchar(30)  not null,
    scheduled_at      datetime(6)  not null,
    created_at        datetime(6)  not null,
    created_by        varchar(255) null,
    updated_at        datetime(6)  null,
    updated_by        varchar(255) null,
    PRIMARY KEY (record_entry_id),
    KEY `IX_push_message_schedules_01` (`status`, `scheduled_at`)
);