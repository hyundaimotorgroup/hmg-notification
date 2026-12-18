# Glossary

Internal terms and concepts used throughout hmg-Notification.

---

## CSP (Cloud Service Provider)

External messaging service providers that handle the actual delivery of notifications.

| CSP                    | Channel | Provider |
|------------------------|---------|----------|
| AWS SES                | Email | Amazon Simple Email Service |
| AWS SNS                | Push | Amazon Simple Notification Service |
| AWS End User Messaging | SMS | Amazon End User Messaging (Pinpoint) |
| NHN Cloud              | SMS · KakaoTalk | NHN Cloud Notification Service |
| Infobip                | WhatsApp · RCS | Infobip Communications Platform |

---

## Record / RecordEntry

| Term | Description |
|------|-------------|
| **RecordEntry** | A single bulk-send request unit. One API call creates one RecordEntry. |
| **Record** | An individual message to a single recipient. One RecordEntry expands into N Records. |

Example: Sending to 1,000 recipients → 1 RecordEntry + 1,000 Records.

## TemplatePayload / TemplateEntry 

| Term                | Description                                                                                                                                                                                                                                                                   |
|---------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **TemplateEntry**   | Metadata container for a template. Holds the name, default locale, description etc. One TemplateEntry has N TemplatePayloads, one per locale. DB table: `{channel}_template_entries`                                                                                          |
| **TemplatePayload** | The actual message content belonging to a TemplateEntry. Contains the locale-specific body (body/text), title, delivery type, and attachments. Version-controlled via the `archived` flag — only `archived=false` records are active. DB table: `{channel}_template_payloads` |

Relationship: 1 TemplateEntry → N TemplatePayloads (one per locale)

Example: A bilingual email template → 1 TemplateEntry + 2 TemplatePayloads (`locale=ko`, `locale=en`)

