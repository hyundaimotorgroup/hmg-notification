# Configuration Guide

All `<secret>` placeholders in `application-krlocal.yaml` must be resolved before startup.
There are two ways to do this:

---

## How secrets are resolved

### Option 1 — AWS Secrets Manager (Recommended)

At startup, `SecretPropertySourceConfigurer` fetches a JSON secret from AWS Secrets Manager and replaces every `<secret>` placeholder with the matching value. The JSON key must match the YAML property path exactly.

**Step 1.** Create a secret in AWS Secrets Manager with a JSON body where each key matches a YAML property path:

```json
{
  "spring.datasource.primary.url": "jdbc:mysql://...",
  "spring.datasource.primary.username": "...",
  "spring.datasource.primary.password": "...",
  "cipher.encryption-key": "...",
  ...
}
```

**Step 2.** Set `aws.config-secret-name` in `application-krlocal.yaml` to the secret name:

```yaml
aws:
  config-secret-name: <secrets-manger-name>
  use-system-default: true   # uses default AWS credential chain (~/.aws/credentials, env vars, instance profile)
```
---

### Option 2 — Direct replacement (Local development only)

Replace `<secret>` values directly in `application-krlocal.yaml`. Simpler for local testing but **do not commit these files with real credentials**.

```yaml
spring:
  datasource:
    primary:
      password: my-local-password   # replace <secret> directly
```

---

Credentials are grouped below by category — **Common** credentials are required for every module, **Channel-specific** ones only apply to the relevant standalone.

---

## Common (all modules)

### MySQL

Three datasource roles are used: `primary` (read-write), `replica` (read-only), and `admin` (shared admin data).

```yaml
spring:
  datasource:
    primary:
      url: jdbc:mysql://localhost:3306/notification
      username: <your-db-user>
      password: <your-db-password>
    replica:
      url: jdbc:mysql://localhost:3306/notification
      username: <your-db-user>
      password: <your-db-password>
    admin:
      url: jdbc:mysql://localhost:3306/notification_admin
      username: <your-db-user>
      password: <your-db-password>
```

### Redis

Configured as a Redis Cluster. For local single-node Redis, use the same address for all nodes.

```yaml
spring:
  data:
    redis:
      cluster:
        nodes: localhost:6379
      username: <your-redis-user>
      password: <your-redis-password>
```

### Cipher

Used for encrypting sensitive fields (e.g. recipient PII) stored in the database. Must be consistent across all modules.

```yaml
cipher:
  algorithm: AES
  mode: CBC
  padding: PKCS5Padding
  encryption-key: <32-byte-hex-key>
  initialization-vector: <16-byte-hex-iv>
```

### hmg-admin Auth

Internal authentication integration. Required for API authorization.

```yaml
hmg-admin:
  auth:
    secret-key: <auth-secret-key>
    decrypt-key: <auth-decrypt-key>
```

---

## Channel-specific

### AWS SES — Email DKIM (email-standalone, admin-standalone, pipeline-standalone)

Required for DKIM signing on outbound emails.

```yaml
aws:
  ses:
    dkim-private-key: <RSA-private-key-pem>
    dkim-public-key: <RSA-public-key-pem>
```
> AWS API credentials are resolved from the default credential chain (`~/.aws/credentials`, environment variables, or EC2 instance profile). No explicit `access-key` / `secret-key` fields in the yaml.

### NHN Cloud

```yaml
nhncloud:
  sms:
    app-key: <nhncloud-sms-app-key>
    secret-key: <nhncloud-sms-secret-key>
  ktb:
    app-key: <nhncloud-ktb-app-key>
    secret-key: <nhncloud-ktb-secret-key>
```

* [NHN cloud](https://console.nhncloud.com/)

### OpenSearch — Push (push-standalone)

Used for push notification log storage and search.

```yaml
spring:
  opensearch:
    domain: <opensearch-endpoint>
    username: <opensearch-user>
    password: <opensearch-password>
```

### Jira — Approval Workflow (sms-standalone, webhook-standalone)

Required for send approval workflows integrated with Jira.

```yaml
jira:
  personal-token: <jira-personal-access-token>
```

### Shared Storage — AIP (send-collector-standalone)

Network share credentials for the AIP file ingestion pipeline.

```yaml
aip:
  shared-storage:
    remote-login-id: <smb-username>
    remote-login-pw: <smb-password>
```