CREATE TABLE `pipeline_meta`
(
    `id`          BINARY(16)       NOT NULL,
    `product_id`  BINARY(16),
    `name`        VARCHAR(255)     NOT NULL,
    `description` TEXT   DEFAULT NULL,
    `enabled`     BIT(1) DEFAULT TRUE,
    `size`        INT(11) UNSIGNED NOT NULL,
    `created_by`  VARCHAR(255)     NOT NULL,
    `created_at`  DATETIME(6)      NOT NULL,
    `updated_by`  VARCHAR(255)     NOT NULL,
    `updated_at`  DATETIME(6)      NOT NULL,
    PRIMARY KEY (`id`),
    KEY (`product_id`, `updated_at`)
);

CREATE TABLE `pipeline_steps`
(
    `id`                INT(11) UNSIGNED AUTO_INCREMENT NOT NULL,
    `product_id`        BINARY(16)                      NOT NULL,
    `pipeline_id`       BINARY(16)                      NOT NULL,
    `notification_type` VARCHAR(15)                     NOT NULL,
    `application_id`    BINARY(16)                      NOT NULL,
    `template_entry_id` BINARY(16)                      NOT NULL,
    `order`             INT(11) UNSIGNED                NOT NULL,
    `created_by`        VARCHAR(255)                    NOT NULL,
    `created_at`        DATETIME(6)                     NOT NULL,
    `updated_by`        VARCHAR(255)                    NOT NULL,
    `updated_at`        DATETIME(6)                     NOT NULL,
    PRIMARY KEY (`id`),
    KEY (`product_id`, `pipeline_id`, `order`)
);

INSERT INTO `pipeline_meta`(`id`, `product_id`, `name`, `description`, `enabled`, `size`,
                            `created_at`, `created_by`, `updated_at`, `updated_by`)
VALUES (UUID_TO_BIN('4b77e0e9-fa77-4cc3-b159-65f63fa0cb6f'),
        UUID_TO_BIN('f6b84d88-9dad-4df8-b0c8-55dcf7f713ff'),
        'test-pipeline-1',
        'test-pipeline 1 desc',
        TRUE,
        2,
        NOW(),
        '테스트 유저1',
        NOW(),
        '테스트 유저2'),
    (
        UUID_TO_BIN('aebedb36-3b83-4c97-aa21-4bfc747cc529'),
        UUID_TO_BIN('f6b84d88-9dad-4df8-b0c8-55dcf7f713ff'),
        'test-pipeline-2',
        'test-pipeline 2 desc',
        FALSE,
        2,
        NOW(),
        '테스트 유저1',
        NOW(),
        '테스트 유저2'
    ),
       (
           UUID_TO_BIN('63233c61-d21e-435a-a7ac-1d3acd50fc75'),
           UUID_TO_BIN('f6b84d88-9dad-4df8-b0c8-55dcf7f713ff'),
           'test-pipeline-2',
           'test-pipeline 2 desc',
           TRUE,
           1,
           NOW(),
           '테스트 유저4',
           NOW(),
           '테스트 유저5'
       )
    ;

INSERT INTO `pipeline_steps`(`product_id`, `pipeline_id`, `notification_type`,
                             `application_id`, `template_entry_id`, `order`, `created_at`,
                             `created_by`, `updated_at`, `updated_by`)
VALUES (UUID_TO_BIN('f6b84d88-9dad-4df8-b0c8-55dcf7f713ff'),
        UUID_TO_BIN('4b77e0e9-fa77-4cc3-b159-65f63fa0cb6f'),
        'EMAIL',
        UUID_TO_BIN('35f5bf5b-d050-483c-95fe-4d19af81da55'),
        UUID_TO_BIN('a3104a12-01bc-47bd-a0e6-b92459c05072'),
        1,
        NOW(),
        '테스트 유저 1',
        NOW(),
        '테스트 유저 2'),
       (UUID_TO_BIN('f6b84d88-9dad-4df8-b0c8-55dcf7f713ff'),
        UUID_TO_BIN('4b77e0e9-fa77-4cc3-b159-65f63fa0cb6f'),
        'SMS',
        UUID_TO_BIN('a49c20e9-a4b0-4a0e-aead-3f7661bf2d59'),
        UUID_TO_BIN('b8f2b809-28d0-4b86-b6d5-9e137cce6a11'),
        2,
        NOW(),
        '테스트 유저 2',
        NOW(),
        '테스트 유저 2'),
       (UUID_TO_BIN('f6b84d88-9dad-4df8-b0c8-55dcf7f713ff'),
        UUID_TO_BIN('63233c61-d21e-435a-a7ac-1d3acd50fc75'),
        'SMS',
        UUID_TO_BIN('a49c20e9-a4b0-4a0e-aead-3f7661bf2d59'),
        UUID_TO_BIN('b8f2b809-28d0-4b86-b6d5-9e137cce6a11'),
        2,
        NOW(),
        '테스트 유저 2',
        NOW(),
        '테스트 유저 2')
    ;
SELECT *
FROM `pipeline_steps`;
