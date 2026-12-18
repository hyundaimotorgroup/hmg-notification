CREATE TABLE IF NOT EXISTS `products`
(
    `id`          varbinary(64) NOT NULL,
    `phase`       tinyint       NOT NULL,
    `name`        varchar(127)  NOT NULL,
    `description` text DEFAULT NULL,
    `enabled`     bit(1)        NOT NULL,
    `status`      varchar(15)   NOT NULL,
    `corp_no`     VARCHAR(10)   DEFAULT NULL,
    `gmdm_code`   VARCHAR(10)   DEFAULT NULL,
    `created_at`  datetime(6)   NOT NULL,
    `created_by`  varchar(255)  NOT NULL,
    `updated_at`  datetime(6)   NOT NULL,
    `updated_by`  varchar(255)  NOT NULL,
    PRIMARY KEY (`id`)
);

CREATE TABLE IF NOT EXISTS `api_keys`
(
    `id`             binary(16)   NOT NULL,
    `product_id`     binary(16) DEFAULT NULL,
    `application_id` binary(16) DEFAULT NULL,
    `enabled`        bit(1)       NOT NULL,
    `created_at`     datetime(6)  NOT NULL,
    `created_by`     varchar(255) NOT NULL,
    `updated_at`     datetime(6)  NOT NULL,
    `updated_by`     varchar(255) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `IX_api_keys_01` (`product_id`)
);

CREATE TABLE IF NOT EXISTS `push_applications`
(
    `id`                                        varbinary(64) NOT NULL,
    `product_id`                                varbinary(64) NOT NULL,
    `name`                                      varchar(127)  NOT NULL,
    `description`                               text         DEFAULT NULL,
    `region`                                    tinyint       NOT NULL,
    `application_region`                        VARCHAR(7)   DEFAULT NULL,
    `vendor_region`                             VARCHAR(7)   DEFAULT NULL,
    `csp_payer`                                 VARCHAR(255) DEFAULT NULL,
    `payer_id`                                  LONG         DEFAULT NULL,
    `enabled`                                   bit(1)        NOT NULL,
    `apns_aws_platform_application_arn`         varchar(255) DEFAULT NULL,
    `apns_credential`                           varchar(255) DEFAULT NULL,
    `apns_principal`                            varchar(255) DEFAULT NULL,
    `apns_sandbox_aws_platform_application_arn` varchar(255) DEFAULT NULL,
    `apns_sandbox_credential`                   varchar(255) DEFAULT NULL,
    `apns_sandbox_principal`                    varchar(255) DEFAULT NULL,
    `gcm_aws_platform_application_arn`          varchar(255) DEFAULT NULL,
    `gcm_credential`                            varchar(255) DEFAULT NULL,
    `gcm_principal`                             varchar(255) DEFAULT NULL,
    `created_at`                                datetime(6)   NOT NULL,
    `created_by`                                varchar(255)  NOT NULL,
    `updated_at`                                datetime(6)   NOT NULL,
    `updated_by`                                varchar(255)  NOT NULL,
    PRIMARY KEY (`id`),
    KEY `IX_push_applications_01` (`product_id`, `region`)
);

CREATE TABLE IF NOT EXISTS `sms_applications`
(
    `id`                            varbinary(64) NOT NULL,
    `product_id`                    varbinary(64) NOT NULL,
    `name`                          varchar(127)  NOT NULL,
    `description`                   text         DEFAULT NULL,
    `region`                        tinyint       NOT NULL,
    `application_region`            VARCHAR(7)   DEFAULT NULL,
    `vendor_region`                 VARCHAR(7)   DEFAULT NULL,
    `international_sending_enabled` tinyint      DEFAULT '0',
    `sms_target_type`               varchar(10)  DEFAULT 'NHN',
    `sms_target_property_type`      varchar(100) DEFAULT NULL,
    `csp_payer`                     VARCHAR(255) DEFAULT NULL,
    `payer_id`                      LONG         DEFAULT NULL,
    `enabled`                       bit(1)        NOT NULL,
    `sender_number`                 varchar(15)  DEFAULT NULL,
    `created_at`                    datetime(6)   NOT NULL,
    `created_by`                    varchar(255)  NOT NULL,
    `updated_at`                    datetime(6)   NOT NULL,
    `updated_by`                    varchar(255)  NOT NULL,
    PRIMARY KEY (`id`),
    KEY `IX_sms_applications_01` (`product_id`, `region`)
);

CREATE TABLE IF NOT EXISTS `email_applications`
(
    `id`                 binary(16)   NOT NULL,
    `product_id`         binary(16)   DEFAULT NULL,
    `name`               varchar(127) NOT NULL,
    `description`        text         DEFAULT NULL,
    `region`             tinyint      NOT NULL,
    `application_region` VARCHAR(7)   DEFAULT NULL,
    `vendor_region`      VARCHAR(7)   DEFAULT NULL,
    `csp_payer`          VARCHAR(255) DEFAULT NULL,
    `payer_id`           LONG         DEFAULT NULL,
    `enabled`            bit(1)       NOT NULL,
    `from_arn`           varchar(255) DEFAULT NULL,
    `from_email`         varchar(127) DEFAULT NULL,
    `from_name`          varchar(127) DEFAULT NULL,
    `is_domain_only`     bit(1)       DEFAULT b'0',
    `created_at`         datetime(6)  NOT NULL,
    `created_by`         varchar(255) NOT NULL,
    `updated_at`         datetime(6)  NOT NULL,
    `updated_by`         varchar(255) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `IX_email_applications_01` (`product_id`, `region`)
);

CREATE TABLE IF NOT EXISTS `kakaotalk_applications`
(
    `id`                         varbinary(64) NOT NULL,
    `product_id`                 varbinary(64)                              DEFAULT NULL,
    `name`                       varchar(127)                               DEFAULT NULL,
    `description`                text                                       DEFAULT NULL,
    `region`                     tinyint                                    DEFAULT NULL,
    `application_region`         VARCHAR(7)                                 DEFAULT NULL,
    `vendor_region`              VARCHAR(7)                                 DEFAULT NULL,
    `enabled`                    bit(1)                                     DEFAULT NULL,
    `channel_id`                 varchar(30)                                DEFAULT NULL,
    `payer_id`                   LONG                                       DEFAULT NULL,
    `channel_admin_phone_number` varchar(15)                                DEFAULT NULL,
    `channel_category_code`      varchar(11)                                DEFAULT NULL,
    `channel_status`             enum ('APPROVED','WAITING_AUTHENTICATION') DEFAULT NULL,
    `channel_sender_key`         varchar(50)                                DEFAULT NULL,
    `created_at`                 datetime(6)                                DEFAULT NULL,
    `created_by`                 varchar(255)                               DEFAULT NULL,
    `updated_at`                 datetime(6)                                DEFAULT NULL,
    `updated_by`                 varchar(255)                               DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `IX_kakaotalk_applications_01` (`product_id`)
);

CREATE TABLE IF NOT EXISTS `resource_sectors`
(
    `id`               BIGINT       NOT NULL AUTO_INCREMENT,
    `product_id`       BINARY(16)   NOT NULL,
    `sector`           VARCHAR(255) NOT NULL,
    `application_type` VARCHAR(15)  NOT NULL, -- EMAIL, SMS, KAKAOTALK, PUSH
    `resource_type`    VARCHAR(15)  NOT NULL, -- APPLICATION, TEMPLATE, HISTORY, API_KEY
    `resource_id`      BINARY(16)   NOT NULL, -- *_applications.id or *_template_entries.id
    `deleted`          BIT(1)       NOT NULL,
    `created_at`       DATETIME(6)  NOT NULL,
    `created_by`       VARCHAR(255) NOT NULL,
    `updated_at`       DATETIME(6)  DEFAULT NULL,
    `updated_by`       VARCHAR(255) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_resource_sectors_01` (`product_id`, `application_type`, `resource_type`,
                                         `resource_id`, `sector`),
    KEY `IX_resource_sectors_02` (`resource_id`, `application_type`, `resource_type`)
);

CREATE TABLE IF NOT EXISTS `billing_keys`
(
    `id`          binary(16)   NOT NULL,
    `product_id`  binary(16)   NOT NULL,
    `billing_key` varchar(100) NOT NULL,
    `description` text,
    `deleted`     bit(1)       NOT NULL DEFAULT b'0',
    `created_at`  DATETIME(6)  NOT NULL,
    `created_by`  VARCHAR(255)          DEFAULT NULL,
    `deleted_at`  DATETIME(6)           DEFAULT NULL,
    `deleted_by`  VARCHAR(255)          DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `UK_billing_key_01` (`product_id`, `billing_key`)
);

CREATE TABLE IF NOT EXISTS `billings`
(
    `id`               bigint PRIMARY KEY AUTO_INCREMENT,
    `product_id`       binary(16),
    `application_id`   binary(16),
    `billing_key`      varchar(255),
    `region`           varchar(31),
    `vendor`           varchar(7),
    `application_type` varchar(15), -- EMAIL, SMS, PUSH, KAKAOTALK
    `billing_type`     varchar(20), -- (SMS, LMS, MMS, 국제 발송, MMS_국제발송, 10DLC), (EMAIL, 첨부 GB)
    `country_code`     varchar(20), -- (SMS 국제발송에 대해서 Carrier fee나 국가에 따른 발송이 다르기 때문에 추가 - 수신국가를 의미함 (발신국가는 application_id에서 확인가능))
    `counter_unit`     varchar(15),
    `counter`          decimal(24, 8),
    `price`            decimal(24, 8),
    `currency`         varchar(7),
    `billing_year`     int,
    `billing_month`    int,
    `created_at`       datetime(6),
    `updated_at`       datetime(6),
    KEY IX_billings_01 (`billing_year`, `billing_month`, `product_id`),
    UNIQUE KEY UK_billings_01 (`product_id`, `application_id`, `billing_key`, `region`, `vendor`,
                               `application_type`, `billing_type`, `country_code`, `counter_unit`,
                               `billing_year`, `billing_month`)
);

CREATE TABLE IF NOT EXISTS `unit_prices`
(
    `id`               BIGINT PRIMARY KEY AUTO_INCREMENT,
    `application_type` VARCHAR(15), -- EMAIL, SMS, PUSH, KAKAOTALK
    `vendor`           VARCHAR(7),  -- NHN, AWS
    `region`           VARCHAR(31),
    `billing_type`     VARCHAR(20),
    `country_code`     VARCHAR(20),
    `price`            DECIMAL(24, 8),
    `currency`         VARCHAR(7),
    `applied_from`     DATETIME(6),
    `created_at`       DATETIME(6),
    `created_by`       VARCHAR(255),
    `updated_at`       DATETIME(6),
    `updated_by`       VARCHAR(255),
    KEY IX_unit_prices_01 (`vendor`, `application_type`, `region`, `billing_type`, `country_code`,
                           `applied_from`)
);

CREATE TABLE IF NOT EXISTS `resource_owners`
(
    `id`                            BIGINT PRIMARY KEY AUTO_INCREMENT,
    `resource`                      VARCHAR(255), -- IMMUTABLE
    `reference_id`                  VARCHAR(255), -- ARN for AWS, etc / IMMUTABLE
    `region`                        VARCHAR(31),
    `vendor`                        VARCHAR(7),
    `payer`                         VARCHAR(31),  -- ICT, HAEMX, MAEB, etc
    `resource_type`                 VARCHAR(31),
    `owner_product_id`              BINARY(16),
    `is_registered_by_notification` BIT(1),
    `registered_at`                 DATETIME(6),
    `created_at`                    DATETIME(6),
    `created_by`                    VARCHAR(255),
    `updated_at`                    DATETIME(6),
    `updated_by`                    VARCHAR(255),
    KEY IX_resource_owners_01 (`resource_type`, `region`, `vendor`)
);

create table email_user_mappings
(
    id             binary(16)   not null
        primary key,
    application_id binary(16)   not null,
    local_part     varchar(255) not null,
    from_name      varchar(255) not null,
    created_at     datetime(6)  not null,
    created_by     varchar(255) not null,
    constraint UK_email_user_mappings_01
        unique (application_id, local_part)
);

CREATE TABLE IF NOT EXISTS `whatsapp_applications`
(
    `id`                  binary(16) NOT NULL,
    `product_id`          binary(16)   DEFAULT NULL,
    `name`                varchar(255) DEFAULT NULL,
    `description`         varchar(255) DEFAULT NULL,
    `enabled`             bit(1)       DEFAULT NULL,
    `business_account_id` BIGINT     NOT NULL,
    `sender`              varchar(255) DEFAULT NULL,
    `credential_key`      varchar(45)  DEFAULT NULL,
    `payer_id`            LONG         DEFAULT NULL,
    `region`              tinyint      DEFAULT NULL,
    `application_region`  VARCHAR(7)   DEFAULT NULL,
    `vendor_region`       VARCHAR(7)   DEFAULT NULL,
    `created_at`          datetime(6)  DEFAULT NULL,
    `created_by`          varchar(255) DEFAULT NULL,
    `updated_at`          datetime(6)  DEFAULT NULL,
    `updated_by`          varchar(255) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `IX_whatsapp_applications_01` (`product_id`, `region`)
);

CREATE TABLE IF NOT EXISTS `whatsapp_template_entries`
(
    `id`                  binary(16)   NOT NULL,
    `product_id`          binary(16)   NOT NULL,
    `application_id`      binary(16)   NOT NULL,
    `sender`              varchar(255) NOT NULL,
    `name`                varchar(512) NOT NULL,
    `category`            varchar(50)  NOT NULL,
    `business_account_id` bigint       NOT NULL,
    `created_at`          datetime(6)  NOT NULL,
    `created_by`          varchar(255) NOT NULL,
    `updated_at`          datetime(6)  NOT NULL,
    `updated_by`          varchar(255) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `UK_whatsapp_template_entry_01` (`product_id`, `application_id`, `name`),
    KEY `IX_whatsapp_template_entry_02` (`product_id`, `application_id`)
);

CREATE TABLE IF NOT EXISTS `whatsapp_template_payloads`
(
    `id`                  binary(16)   NOT NULL,
    `language`            varchar(10)  NOT NULL,
    `product_id`          binary(16)   NOT NULL,
    `application_id`      binary(16)   NOT NULL,
    `sender`              varchar(255) NOT NULL,
    `name`                varchar(512) NOT NULL,
    `category`            varchar(50)  NOT NULL,
    `label`               varchar(255) DEFAULT NULL,
    `description`         varchar(255) DEFAULT NULL,
    `vendor_template_id`  varchar(255) DEFAULT NULL,
    `business_account_id` bigint       NOT NULL,
    `status`              varchar(30)  DEFAULT NULL,
    `status_reason`       varchar(500) DEFAULT NULL,
    `quality`             varchar(30)  DEFAULT NULL,
    `created_at`          datetime(6)  NOT NULL,
    `created_by`          varchar(255) NOT NULL,
    `updated_at`          datetime(6)  NOT NULL,
    `updated_by`          varchar(255) NOT NULL,
    PRIMARY KEY (`id`, `language`),
    UNIQUE KEY `UK_whatsapp_template_payload_01` (`product_id`, `application_id`, `name`, `language`),
    KEY `IX_whatsapp_template_payload_02` (`product_id`, `application_id`, `id`, `language`),
    KEY `IX_whatsapp_template_payload_03` (`vendor_template_id`)
);

CREATE TABLE IF NOT EXISTS `whatsapp_webhook_endpoints`
(
    `id`         int          NOT NULL AUTO_INCREMENT,
    `product_id` binary(16)   DEFAULT NULL,
    `event_type` varchar(255) DEFAULT NULL,
    `url`        varchar(255) DEFAULT NULL,
    `enabled`    bit(1)       NOT NULL,
    `created_at` datetime(6)  NOT NULL,
    `created_by` varchar(255) NOT NULL,
    `updated_at` datetime(6)  NOT NULL,
    `updated_by` varchar(255) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `IX_whatsapp_webhook_endpoints_01` (`product_id`, `event_type`)
);

CREATE TABLE `rcs_template_entries`
(
    `id`             binary(16)   NOT NULL,
    `product_id`     binary(16)   NOT NULL,
    `application_id` binary(16)   NOT NULL,
    `name`           varchar(255) NOT NULL,
    `label`          varchar(255) DEFAULT NULL,
    `description`    varchar(255) DEFAULT NULL,
    `enabled`        bit(1)       NOT NULL,
    `created_at`     datetime(6)  NOT NULL,
    `created_by`     varchar(255) NOT NULL,
    `updated_at`     datetime(6)  NOT NULL,
    `updated_by`     varchar(255) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `IX_rcs_template_entries_01` (`product_id`, `application_id`, `enabled`)
);

CREATE TABLE `rcs_template_payloads`
(
    `id`           bigint       NOT NULL AUTO_INCREMENT,
    `entry_id`     binary(16)   NOT NULL,
    `content_type` varchar(255) NOT NULL,
    `content_json` text         NOT NULL,
    `archived`     bit(1)       NOT NULL,
    `created_at`   datetime(6)  NOT NULL,
    `created_by`   varchar(255) NOT NULL,
    `updated_at`   datetime(6)  NOT NULL,
    `updated_by`   varchar(255) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `IX_rcs_template_payloads_01` (`entry_id`),
    KEY `IX_rcs_template_payloads_02` (`entry_id`, `archived`)
);

create table rcs_applications
(
    id                 binary(16)   not null,
    product_id         binary(16)   not null,
    name               varchar(255) null,
    description        varchar(255) null,
    region             tinyint      not null,
    application_region VARCHAR(7) DEFAULT NULL,
    vendor_region      VARCHAR(7) DEFAULT NULL,
    enabled            bit          not null,
    sender             varchar(50)  null,
    brand              varchar(255) null,
    use_case           varchar(30)  null,
    credential_key     varchar(45)  not null,
    payer_id           LONG       DEFAULT NULL,
    created_at         datetime(6)  null,
    created_by         varchar(255) null,
    updated_at         datetime(6)  null,
    updated_by         varchar(255) null,
    PRIMARY KEY (id),
    KEY `IX_rcs_applications_01` (`product_id`, `region`)
);

create table rcs_webhook_endpoints
(
    id         int auto_increment,
    product_id binary(16)   not null,
    event_type varchar(255) not null,
    url        varchar(255) not null,
    enabled    bit          not null,
    created_at datetime(6)  not null,
    created_by varchar(255) not null,
    updated_at datetime(6)  not null,
    updated_by varchar(255) not null,
    PRIMARY KEY (id)
);

CREATE TABLE `vendor_payers`
(
    `id`                  BIGINT AUTO_INCREMENT NOT NULL COMMENT 'CSP Payer ID',
    `notification_types`  VARCHAR(255)          NOT NULL COMMENT 'Send types; SMS, PUSH, KAKAOTALK, EMAIL, WHATSAPP, RCS; @NotificationType',
    `payer_name`          VARCHAR(255)          NOT NULL COMMENT 'Payer name; ICT Payer, HAEB Payer, EU Payer, etc',
    `vendor_type`         VARCHAR(15)           NOT NULL COMMENT 'CSP type; NHN, AWS, INFOBIP; @VendorType',
    `vendor_id`           VARCHAR(255) DEFAULT '' COMMENT 'CSP account id; AWS account id, Infobip base url prefix; default to empty string if account id not exists',
    `application_regions` VARCHAR(255)          NOT NULL COMMENT 'Application regions; KR, EU, NA; @ApplicationRegion',
    `vendor_regions`      VARCHAR(255)          NOT NULL COMMENT 'CSP vendor regions; KR, DE, US, etc; @VendorRegion',
    PRIMARY KEY (`id`),
    UNIQUE KEY `UK_csp_payers_01` (`vendor_id`)
) COMMENT 'Used for application registration';