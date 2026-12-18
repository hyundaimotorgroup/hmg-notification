package com.hmg.notification.base.domain.whatsapp.record;

import com.hmg.notification.base.common.dto.whatsapp.model.record.crud.CreateWhatsAppInboundMessage;
import com.hmg.notification.base.domain.whatsapp.record.model.dto.WhatsAppInboundMessageDetailDto;
import com.hmg.notification.infra.datasource.rdbms.privacy.EncryptedColumnConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Converts;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Builder(access = AccessLevel.PROTECTED)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Entity
@Table(name = "whatsapp_inbound_messages")
@EntityListeners(AuditingEntityListener.class)
@Data
@Converts(
    {
        @Convert(converter = EncryptedColumnConverter.class, attributeName = "recipientNumber"),
    })
public class WhatsAppInboundMessageEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Long id;

  @Column(name = "product_id")
  private UUID productId;

  @Column(name = "application_id")
  private UUID applicationId;

  @Column(name = "record_entry_id")
  private UUID recordEntryId;

  @Column(name = "record_id")
  private Long recordId;

  @Column(name = "vendor_message_id")
  private String vendorMessageId;

  @Column(name = "sender")
  private String sender;

  @Column(name = "recipient_number")
  private String recipientNumber;

  @Column(name = "message_json")
  private String messageJson;

  @Column(name = "received_at")
  private ZonedDateTime receivedAt;

  @Column(name = "total_message_price")
  private BigDecimal totalMessagePrice;

  @Column(name = "currency")
  private String currency;

  @CreatedDate
  @Column(name = "created_at")
  private ZonedDateTime createdAt;

  @CreatedBy
  @Column(name = "created_by")
  private String createdBy;

  WhatsAppInboundMessageDetailDto toDetailDto() {
    return WhatsAppInboundMessageDetailDto.builder()
        .id(id)
        .productId(productId)
        .applicationId(applicationId)
        .recordEntryId(recordEntryId)
        .recordId(recordId)
        .sender(sender)
        .recipientNumber(recipientNumber)
        .vendorMessageId(vendorMessageId)
        .messageJson(messageJson)
        .receivedAt(receivedAt)
        .totalMessagePrice(totalMessagePrice)
        .currency(currency)
        .createdAt(createdAt)
        .createdBy(createdBy)
        .build();
  }

  static WhatsAppInboundMessageEntity of(final CreateWhatsAppInboundMessage record) {
    return WhatsAppInboundMessageEntity.builder()
        .productId(record.productId())
        .applicationId(record.applicationId())
        .recordEntryId(record.recordEntryId())
        .recordId(record.recordId())
        .sender(record.sender())
        .recipientNumber(record.recipientNumber())
        .vendorMessageId(record.vendorMessageId())
        .messageJson(record.messageJson())
        .receivedAt(record.receivedAt())
        .totalMessagePrice(record.totalMessagePrice())
        .currency(record.currency())
        .build();
  }
}
