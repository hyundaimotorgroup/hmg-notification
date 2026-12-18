# DROP TABLE IF EXISTS `pipeline_meta`;
# DROP TABLE IF EXISTS `pipeline_steps`;

CREATE TABLE IF NOT EXISTS `pipeline_meta`
(
    `id`          BINARY(16)   NOT NULL,
    `product_id`  BINARY(16),
    `name`        VARCHAR(255) NOT NULL,
    `description` TEXT   DEFAULT NULL,
    `enabled`     BIT(1) DEFAULT b'1',
    `size`        INT UNSIGNED NOT NULL,
    `created_by`  VARCHAR(255) NOT NULL,
    `created_at`  DATETIME(6)  NOT NULL,
    `updated_by`  VARCHAR(255) NOT NULL,
    `updated_at`  DATETIME(6)  NOT NULL,
    PRIMARY KEY (`id`),
    KEY `product_id` (`product_id`, `updated_at`)
);

CREATE TABLE IF NOT EXISTS `pipeline_steps`
(
    `id`                INT UNSIGNED AUTO_INCREMENT NOT NULL,
    `product_id`        BINARY(16)                  NOT NULL,
    `pipeline_id`       BINARY(16)                  NOT NULL,
    `notification_type` VARCHAR(15)                 NOT NULL,
    `application_id`    BINARY(16)                  NOT NULL,
    `template_entry_id` BINARY(16)                  NOT NULL,
    `order`             INT(11) UNSIGNED            NOT NULL,
    `created_by`        VARCHAR(255)                NOT NULL,
    `created_at`        DATETIME(6)                 NOT NULL,
    `updated_by`        VARCHAR(255)                NOT NULL,
    `updated_at`        DATETIME(6)                 NOT NULL,
    PRIMARY KEY (`id`),
    KEY `IX_pipeline_steps_01` (`product_id`, `pipeline_id`, `order`)
);

# pipeline 발송 이력
CREATE TABLE IF NOT EXISTS `pipeline_record_entries`
(
    `id`              binary(16)                              NOT NULL,
    `product_id`      binary(16)                              NOT NULL,
    `api_key_id`      binary(16)                              NOT NULL,
    `pipeline_id`     binary(16)                              NOT NULL,
    `pipeline_name`   VARCHAR(255)                            NOT NULL,
    `billing_key`     varchar(100) DEFAULT NULL,
    `receiver_number` BLOB                                    NOT NULL,
    `parameters`      BLOB                                    NOT NULL,
    `pipeline_status` varchar(30)                             NOT NULL,
    `created_by`      varchar(255) COLLATE utf8mb4_general_ci NOT NULL,
    `created_at`      datetime(6)                             NOT NULL,
    `updated_by`      varchar(255) COLLATE utf8mb4_general_ci NOT NULL,
    `updated_at`      datetime(6)                             NOT NULL,
    PRIMARY KEY (`id`),
    KEY `pipeline_record_entries_idx1` (`product_id`, `created_at`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci;


# pipeline 발송 이력 step 정보 (
CREATE TABLE IF NOT EXISTS `pipeline_record_steps`
(
    `id`                     int unsigned                            NOT NULL AUTO_INCREMENT,
    `pipeline_record_id`     binary(16)                              NOT NULL,
    `product_id`             binary(16)                              NOT NULL,
    `pipeline_id`            binary(16)                              NOT NULL,
    `pipeline_step_id`       int unsigned                            NOT NULL,
    `notification_record_id` binary(16) DEFAULT NULL, # 메시지 채널로 보낸 recordId
    `notification_type`      varchar(15) COLLATE utf8mb4_general_ci  NOT NULL,
    `application_id`         binary(16)                              NOT NULL,
    `template_entry_id`      binary(16)                              NOT NULL,
    `order`                  int unsigned                            NOT NULL,
    `step_status`            varchar(30)                             NOT NULL,
    `created_by`             varchar(255) COLLATE utf8mb4_general_ci NOT NULL,
    `created_at`             datetime(6)                             NOT NULL,
    `updated_by`             varchar(255) COLLATE utf8mb4_general_ci NOT NULL,
    `updated_at`             datetime(6)                             NOT NULL,
    PRIMARY KEY (`id`),
    KEY `pipeline_record_steps_idx1` (`pipeline_record_id`),
    KEY `pipeline_record_steps_idx2` (`product_id`, `created_at`),
    KEY `pipeline_record_steps_idx3` (`notification_record_id`, `notification_type`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci;