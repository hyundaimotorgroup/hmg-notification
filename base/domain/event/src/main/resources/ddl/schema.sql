create table event_subscriptions
(
    id                bigint unsigned auto_increment primary key,
    product_id        binary(16)   not null,
    notification_type varchar(20)  not null,
    event_type        varchar(100) not null,
    group_id          varchar(255) not null,
    enabled           bit          not null,
    created_at        datetime(6)  not null,
    created_by        varchar(255) not null,
    updated_at        datetime(6)  not null,
    updated_by        varchar(255) not null
);