package com.hmg.notification.base.domain.rcs.record;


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
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Builder(access = AccessLevel.PROTECTED)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Entity
@Table(name = "rcs_inbound_messages")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Converts(
    {
        @Convert(converter = EncryptedColumnConverter.class, attributeName = "recipientNumber"),
        @Convert(converter = EncryptedColumnConverter.class, attributeName = "messageJson")
    })
public class RcsInboundMessageEntity {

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

  @Column(name = "traffic_type")
  private String trafficType;

  @CreatedDate
  @Column(name = "created_at")
  private ZonedDateTime createdAt;

  @CreatedBy
  @Column(name = "created_by")
  private String createdBy;

}
