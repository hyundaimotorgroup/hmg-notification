# hmg-Notification

<p align="left">
  <img src="https://img.shields.io/badge/status-active-brightgreen.svg" alt="active" />
  <img src="https://img.shields.io/badge/version-v1.0.0-green.svg" alt="Version: v1.0.0"/>
  <a href="https://opensource.org/licenses/Apache-2.0">
    <img src="https://img.shields.io/badge/License-Apache%202.0-blue.svg" alt="License: Apache 2.0"/>
  </a>
</p>

## Overview

**hmg-Notification** is an open-source, enterprise-grade multi-channel notification platform for SMS, Email, Push, KakaoTalk, WhatsApp, and RCS.

It is designed to provide a unified, asynchronous notification delivery system for large-scale applications that need to send messages across multiple channels and cloud service providers (CSPs).

## Key Features

- **Multi-channel support**: SMS/LMS/MMS, Email, Push, KakaoTalk, WhatsApp, RCS, and outbound Webhook
- **Async delivery via Apache Kafka**: bulk-send and scheduled messages are processed asynchronously through channel-specific Kafka topics
- **CSP integrations**: AWS SES (Email), AWS SNS (Push), AWS End User Messaging (SMS), NHN Cloud (SMS, KakaoTalk), Infobip (WhatsApp, RCS)
- **Unified send gateway**: `send-collector-standalone` provides a single REST endpoint for bulk-send across all channels
- **Batch jobs**: template cache refresh, scheduled sends, and API key cache management
- **Swagger UI** available for every API standalone module

---

## Components

hmg-Notification is composed of three types of runnable modules:

### API Standalones
REST API servers for each notification channel. Run independently as Spring Boot applications.

| Module | Role | Port | Swagger |
|--------|------|------|---------|
| `admin-standalone` | Sender management | 8080 | `/swagger-admin/index.html` |
| `push-standalone` | Push notification API | 8081 | `/swagger-push/index.html` |
| `email-standalone` | Email send API | 8082 | `/swagger-email/index.html` |
| `sms-standalone` | SMS / LMS / MMS send API | 8083 | `/swagger-sms/index.html` |
| `kakaotalk-standalone` | KakaoTalk message API | 8084 | `/swagger-kakaotalk/index.html` |
| `webhook-standalone` | Outbound webhook delivery | 8085 | `/swagger-webhook/index.html` |
| `send-collector-standalone` | Unified send collection gateway for bulk-send API | 8086 | `/swagger-send/index.html` |
| `pipeline-standalone` | WhatsApp / RCS pipeline API | 8091 | `/swagger-pipeline/index.html` |

### Notifiers (Kafka Consumers)
Consume Kafka topics and deliver messages to [CSPs](docs/glossary.md#csp-cloud-service-provider) asynchronously.

| Module | Channel | CSP |
|--------|---------|-----|
| `sms-notifier` | SMS / LMS / MMS | NHN Cloud, AWS End User Messaging |
| `email-notifier` | Email | AWS SES |
| `push-notifier` | Push | AWS SNS |
| `kakaotalk-notifier` | KakaoTalk | NHN Cloud |

> **Note**: `pipeline-standalone` (WhatsApp / RCS) has a built-in Kafka listener and does not have a separate notifier module. CSP: Infobip.

### Batch Jobs
Handle scheduled sends and cache management.

| Module | Role |
|--------|------|
| `notification-batch` | Template cache refresh, API key cache refresh, scheduled sends |

---

## Architecture

### Module Layers

```
┌─────────────────────────────────────────────────────────────────────┐
│                          integration/                               │
│   api/*-standalone  │  consumer/*-notifier  │  batch/*-batch        │
└───────────────────────────────┬─────────────────────────────────────┘
                                │
┌───────────────────────────────▼─────────────────────────────────────┐
│                           backends/                                 │
│            email · sms · push · kakaotalk · admin · ...             │
└───────────────────────────────┬─────────────────────────────────────┘
                                │
┌───────────────────────────────▼─────────────────────────────────────┐
│                             base/                                   │
│          common (DTOs, enums)  │  domain (JPA entities & repos)     │
└───────────────────────────────┬─────────────────────────────────────┘
                                │
┌───────────────────────────────▼─────────────────────────────────────┐
│                             infra/                                  │
│   datasource: MySQL · Kafka · Redis   │   vendor: AWS · NHN Cloud   │
└─────────────────────────────────────────────────────────────────────┘
```

### Async Request Flow (For bulk-send, pipeline ...)

Single-send requests are processed synchronously. Bulk-send and scheduled requests go through Kafka for async processing.

```
 Client
   │
   ▼
 API Standalone
   │
   │ publish ticket
   ▼
 Apache Kafka
 (channel-specific topics)
   │
   │ consume
   ▼
 Notifier (Kafka Consumer)
   │
   ├── Step 1: CSP API call ──────────► AWS SES / NHN Cloud / AWS SNS
   │               │ fail
   │               └──► Step1 DLQ ──► retry (up to 4x because of rate limit)
   │
   └── Step 2: DB persist ────────────► MySQL
                   │ fail
                   └──► Step2 DLQ ──► retry
```

> For details on CSP, DLQ, Record/RecordEntry, Ticket, and other internal concepts, see [Glossary](docs/glossary.md).

---

## Getting Started

### Prerequisites

- JDK 21 (Amazon Corretto recommended)
- Docker & Docker Compose

### 1. Clone the repository

```bash
git clone https://github.com/hyundaimotorgroup/hmg-notification.git
cd hmg-notification
```

### 2. Start infrastructure (MySQL · Redis · Kafka · OpenSearch)

No `docker-compose.yml` is included — spin up the required services manually or use the example below:

```yaml
# docker-compose.yaml (example)
services:
  mysql:
    image: mysql:8.0.40
    environment:
      MYSQL_ROOT_PASSWORD: rootpwd
      MYSQL_DATABASE: notification
    ports:
      - "3306:3306"

  redis:
    image: redis:7
    ports:
      - "6379:6379"

  kafka:
    image: apache/kafka:latest
    environment:
      KAFKA_NODE_ID: 0
      KAFKA_PROCESS_ROLES: controller,broker
      KAFKA_LISTENERS: PLAINTEXT://:9092,CONTROLLER://:9093
      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://localhost:9092
      KAFKA_CONTROLLER_LISTENER_NAMES: CONTROLLER
      KAFKA_LISTENER_SECURITY_PROTOCOL_MAP: CONTROLLER:PLAINTEXT,PLAINTEXT:PLAINTEXT
      KAFKA_CONTROLLER_QUORUM_VOTERS: 0@localhost:9093
      KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR: 1
    ports:
      - "9092:9092"

  opensearch:
    image: opensearchproject/opensearch:latest
    environment:
      - discovery.type=single-node
      - OPENSEARCH_INITIAL_ADMIN_PASSWORD=<your-password>
    ports:
      - "9200:9200"
```

```bash
docker compose up -d
```

> **Note**: OpenSearch is only required for `push-standalone`. Skip it if you are not running the Push channel.

### 3. Configure credentials

Edit `application-krlocal.yaml` for the module you want to run and fill in the `<secret>` placeholders.

Minimum required for local development:

```yaml
spring:
  datasource:
    primary:
      url: jdbc:mysql://localhost:3306/notification
      username: root
      password: rootpwd
  data:
    redis:
      cluster:
        nodes: localhost:6379
```

For the full list of credentials (AWS, NHN Cloud, Cipher, etc.), see [Configuration Guide](docs/configuration.md).

### 4. Initialize the database schema

Each channel has its own `schema.sql` under the corresponding domain module. Run the SQL files against your MySQL instance before starting any standalone:

| Channel | Schema file |
|---------|-------------|
| Email | `base/domain/email/src/main/resources/schema.sql` |
| SMS | `base/domain/sms/src/main/resources/schema.sql` |
| Push | `base/domain/push/src/main/resources/schema.sql` |
| KakaoTalk | `base/domain/kakaotalk/src/main/resources/schema.sql` |
| Admin | `base/domain/admin/src/main/resources/schema.sql` |
| Pipeline | `base/domain/pipeline/src/main/resources/schema.sql` |
| WhatsApp | `base/domain/whatsapp/src/main/resources/ddl/schema.sql` |
| RCS | `base/domain/rcs/src/main/resources/ddl/schema.sql` |
| Event | `base/domain/event/src/main/resources/ddl/schema.sql` |

### 5. Build

```bash
# Build all modules
./gradlew clean build -x test

# Build a specific module
./gradlew :integration:api:email-standalone:bootJar
```

> Skip `-x test` to run tests during the build.

### 6. Test

```bash
./gradlew test
```

### 7. Run

All components share the same run pattern:

```bash
# API Standalone
./gradlew :integration:api:{module}:bootRun \
  --args='--spring.profiles.active=krlocal'

# Notifier (Kafka consumer)
./gradlew :integration:consumer:{module}:bootRun \
  --args='--spring.profiles.active=krlocal'

# Batch job
./gradlew :integration:batch:{module}:bootRun \
  --args='--spring.profiles.active=krlocal'
```

For example, to start the Email channel end-to-end:

```bash
# 1. API server
./gradlew :integration:api:email-standalone:bootRun \
  --args='--spring.profiles.active=krlocal'

# 2. Kafka consumer (in a separate terminal)
./gradlew :integration:consumer:email-notifier:bootRun \
  --args='--spring.profiles.active=krlocal'
```

### 8. Explore the API

Open Swagger UI in your browser:

| Service | Port | URL |
|---------|------|-----|
| Admin | 8080 | http://localhost:8080/swagger-admin/index.html |
| Push | 8081 | http://localhost:8081/swagger-push/index.html |
| Email | 8082 | http://localhost:8082/swagger-email/index.html |
| SMS | 8083 | http://localhost:8083/swagger-sms/index.html |
| KakaoTalk | 8084 | http://localhost:8084/swagger-kakaotalk/index.html |
| Webhook | 8085 | http://localhost:8085/swagger-webhook/index.html |
| Send Collector | 8086 | http://localhost:8086/swagger-send/index.html |
| Pipeline | 8091 | http://localhost:8091/swagger-pipeline/index.html |

---

## Appendix

### A. Kafka Topic Creation

All Kafka topics must be created before starting any Notifier.

```bash
kafka-topics.sh --bootstrap-server localhost:9092 \
  --create --if-not-exists \
  --partitions 3 --replication-factor 1 \
  --topic <topic-name>
```

For the full list of required topic names, refer to the enum definitions in the source:

| File | Topics |
|------|--------|
| [`RecordEntryTicketTopic.java`](base/common/src/main/java/com/hmg/notification/base/common/ticket/topic/RecordEntryTicketTopic.java) | `*-record-entry`, `*-record-entry-schedule`, DLQs |
| [`RecordTicketTopic.java`](base/common/src/main/java/com/hmg/notification/base/common/ticket/topic/RecordTicketTopic.java) | `*-record`, `*-record-schedule`, DLQs |
| [`ManagementTicketTopic.java`](base/common/src/main/java/com/hmg/notification/base/common/ticket/topic/ManagementTicketTopic.java) | `*-management` |
| [`RecipientGroupSendTicketTopic.java`](base/common/src/main/java/com/hmg/notification/base/common/ticket/topic/RecipientGroupSendTicketTopic.java) | `sms-recipient-group-send` |

> Adjust `--partitions` and `--replication-factor` to match your environment.

---

## Contributing

Contributions are welcome.

Before contributing, please review:

- [Contributing Guide](.github/CONTRIBUTING.md)
- [Contributor License Agreement (Korean)](https://github.com/hyundaimotorgroup/.github/blob/main/legal/CLA-KOR.md)
- [Contributor License Agreement (English)](https://github.com/hyundaimotorgroup/.github/blob/main/legal/CLA-ENG.md)

If CLA verification is enabled, contributors may be required to complete the Contributor License Agreement (CLA) process before a pull request can be merged.

## Project Policies

- [Code of Conduct](.github/CODE_OF_CONDUCT.md)
- [Security Policy](.github/SECURITY.md)

## Support

Before creating a new issue, please search existing issues to avoid duplicates.

For bug reports and feature requests:
- [GitHub Issues](https://github.com/hyundaimotorgroup/hmg-notification/issues)
- [Issue Templates](.github/ISSUE_TEMPLATE/)

For security concerns:
- Follow the instructions in [Security Policy](.github/SECURITY.md).

## Releases

Release notes and version history are available in the following locations:
- [Changelog](./CHANGELOG.md)
- [Release Notes](https://github.com/hyundaimotorgroup/hmg-notification/releases)

This project follows [Semantic Versioning](https://semver.org/).

## License

This project is licensed under the <a href="https://www.apache.org/licenses/LICENSE-2.0">Apache License 2.0</a>.
See the [LICENSE](./LICENSE) file for details.

Third-party license information is in [THIRD_PARTY_NOTICES](THIRD_PARTY_NOTICES).

Copyright (c) 2026 Hyundai Motor Group.