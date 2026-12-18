CREATE TABLE IF NOT EXISTS `kakaotalk_record_entries`
(
    `id`                varbinary(64) NOT NULL,
    `product_id`        varbinary(64) DEFAULT NULL,
    `application_id`    varbinary(64) NOT NULL,
    `send_type`         varchar(10)   NOT NULL,
    `published_at`      datetime(6)   NOT NULL,
    `published_by`      varchar(255)  DEFAULT NULL,
    `request_closed_at` datetime(6)   DEFAULT NULL,
    `submit_closed_at`  datetime(6)   DEFAULT NULL,
    `created_at`        datetime(6)   NOT NULL,
    `created_by`        varchar(255)  NOT NULL,
    `updated_at`        datetime(6)   NOT NULL,
    `updated_by`        varchar(255)  NOT NULL,
    PRIMARY KEY (`id`, `created_at`),
    KEY `IX_kakaotalk_record_entries_01` (`application_id`, `created_at`)
);

CREATE TABLE IF NOT EXISTS `kakaotalk_record_represent_links`
(
    `id`             varbinary(64) NOT NULL,
    `link_mo`        varchar(500) DEFAULT NULL,
    `link_pc`        varchar(500) DEFAULT NULL,
    `scheme_android` varchar(500) DEFAULT NULL,
    `scheme_ios`     varchar(500) DEFAULT NULL,
    `created_at`     datetime(6)   NOT NULL,
    `created_by`     varchar(255)  NOT NULL,
    `updated_at`     datetime(6)   NOT NULL,
    `updated_by`     varchar(255)  NOT NULL,
    PRIMARY KEY (`id`)
);

CREATE TABLE IF NOT EXISTS `kakaotalk_record_buttons`
(
    `id`             varbinary(64) NOT NULL,
    `record_id`      int           NOT NULL,
    `ordering`       int           NOT NULL,
    `type`           char(2)       NOT NULL,
    `name`           varchar(50)   NOT NULL,
    `link_mo`        blob         DEFAULT NULL,
    `link_pc`        blob         DEFAULT NULL,
    `scheme_android` blob         DEFAULT NULL,
    `scheme_ios`     blob         DEFAULT NULL,
    `chat_extra`     varchar(255) DEFAULT NULL,
    `chat_event`     varchar(255) DEFAULT NULL,
    `biz_form_id`    int          DEFAULT NULL,
    `plugin_id`      varchar(24)  DEFAULT NULL,
    `relay_id`       varchar(255) DEFAULT NULL,
    `one_click_id`   varchar(255) DEFAULT NULL,
    `product_id`     varchar(255) DEFAULT NULL,
    `target`         varchar(5)   DEFAULT NULL,
    `created_at`     datetime(6)   NOT NULL,
    `created_by`     varchar(255)  NOT NULL,
    `updated_at`     datetime(6)   NOT NULL,
    `updated_by`     varchar(255)  NOT NULL,
    PRIMARY KEY (`id`),
    KEY `IX_kakaotalk_record_buttons_record_id_01` (`record_id`)
);

CREATE TABLE IF NOT EXISTS `kakaotalk_records`
(
    `id`                int           NOT NULL AUTO_INCREMENT,
    `product_id`        varbinary(64) DEFAULT NULL,
    `application_id`    varbinary(64) NOT NULL,
    `entry_id`          varbinary(64) NOT NULL,
    `collector_id`      bigint        DEFAULT NULL,
    `record_sequence`   bigint        DEFAULT NULL,
    `billing_key`       VARCHAR(100)  DEFAULT NULL,
    `template_id`       binary(16)    NOT NULL,
    `template_name`     varchar(101)  NOT NULL,
    `represent_link_id` varbinary(64) DEFAULT NULL,
    `channel_id`        varchar(30)   NOT NULL,
    `sender_key`        varchar(255)  NOT NULL,
    `receiver_number`   blob          NOT NULL,
    `template_code`     varchar(255)  NOT NULL,
    `category_code`     char(6)       NOT NULL,
    `content`           blob          NOT NULL,
    `image_url`         VARCHAR(255)  DEFAULT NULL,
    `message_type`      char(2)       NOT NULL,
    `emphasize_type`    varchar(10)   NOT NULL,
    `security_flag`     bit(1)        NOT NULL,
    `status`            varchar(31)   DEFAULT NULL,
    `csp_result_code`   varchar(10)   DEFAULT NULL,
    `requested_at`      datetime(6)   DEFAULT NULL,
    `submitted_at`      datetime(6)   DEFAULT NULL,
    `delivered_at`      datetime(6)   DEFAULT NULL,
    `failed_at`         datetime(6)   DEFAULT NULL,
    `failed_reason`     text          DEFAULT NULL,
    `nhn_request_id`    varchar(255)  DEFAULT NULL,
    `nhn_recipient_seq` bigint        DEFAULT NULL,
    `created_at`        datetime(6)   NOT NULL,
    `created_by`        varchar(255)  NOT NULL,
    `updated_at`        datetime(6)   NOT NULL,
    `updated_by`        varchar(255)  NOT NULL,
    PRIMARY KEY (`id`, `created_at`),
    KEY `IX_kakaotalk_records_01` (`application_id`, `entry_id`, `created_at`),
    KEY `IX_kakaotalk_records_02` (`product_id`, `created_at`),
    KEY `IX_kakaotalk_records_03` (`created_at`, `product_id`),
    KEY `IX_kakaotalk_records_04` (`nhn_request_id`, `nhn_recipient_seq`)
);

CREATE TABLE IF NOT EXISTS `kakaotalk_template_represent_links`
(
    `id`             varbinary(64) NOT NULL,

    `link_mo`        varchar(500) DEFAULT NULL,
    `link_pc`        varchar(500) DEFAULT NULL,
    `scheme_android` varchar(500) DEFAULT NULL,
    `scheme_ios`     varchar(500) DEFAULT NULL,

    `created_at`     datetime(6)   NOT NULL,
    `created_by`     varchar(255)  NOT NULL,
    `updated_at`     datetime(6)   NOT NULL,
    `updated_by`     varchar(255)  NOT NULL,
    PRIMARY KEY (`id`)
);

CREATE TABLE IF NOT EXISTS `kakaotalk_template_buttons`
(
    `id`             varbinary(64) NOT NULL,
    `template_id`    varbinary(64) NOT NULL,

    `ordering`       int           NOT NULL,
    `type`           char(2)       NOT NULL,
    `name`           varchar(50)   NOT NULL,
    `link_mo`        varchar(500) DEFAULT NULL,
    `link_pc`        varchar(500) DEFAULT NULL,
    `scheme_android` varchar(500) DEFAULT NULL,
    `scheme_ios`     varchar(500) DEFAULT NULL,
    `biz_form_id`    int          DEFAULT NULL,
    `plugin_id`      varchar(24)  DEFAULT NULL,

    `created_at`     datetime(6)   NOT NULL,
    `created_by`     varchar(255)  NOT NULL,
    `updated_at`     datetime(6)   NOT NULL,
    `updated_by`     varchar(255)  NOT NULL,
    PRIMARY KEY (`id`)
);

CREATE TABLE IF NOT EXISTS `kakaotalk_templates`
(
    `id`                  varbinary(64)                                               NOT NULL,
    `product_id`          varbinary(64) DEFAULT NULL,
    `application_id`      varbinary(64)                                               NOT NULL,
    `represent_link_id`   varbinary(64) DEFAULT NULL,

    `channel_id`          varchar(30)                                                 NOT NULL,
    `name`                varchar(101)                                                NOT NULL,
    `template_code`       varchar(255)                                                NOT NULL,
    `category_code`       char(6)                                                     NOT NULL,
    `content`             text                                                        NOT NULL,
    `image_url`           VARCHAR(255)  DEFAULT NULL,
    `description`         varchar(1001) DEFAULT NULL,
    `message_type`        char(2)                                                     NOT NULL,
    `emphasize_type`      varchar(10)                                                 NOT NULL,
    `security_flag`       bit(1)                                                      NOT NULL,
    `registration_status` enum ('APPROVED','REJECTED','REQUESTED','UNDER_INSPECTION') NOT NULL,
    `enabled`             bit(1)                                                      NOT NULL,

    `created_at`          datetime(6)                                                 NOT NULL,
    `created_by`          varchar(255)                                                NOT NULL,
    `updated_at`          datetime(6)                                                 NOT NULL,
    `updated_by`          varchar(255)                                                NOT NULL,
    PRIMARY KEY (`id`),
    KEY `IX_kakaotalk_templates_01` (`updated_at`),
    KEY `IX_kakaotalk_templates_02` (`product_id`, `application_id`)

);
