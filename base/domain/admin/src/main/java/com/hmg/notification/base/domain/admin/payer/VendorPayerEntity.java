package com.hmg.notification.base.domain.admin.payer;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.infra.datasource.rdbms.converter.ApplicationRegionListConverter;
import com.hmg.notification.infra.datasource.rdbms.converter.NotificationListConverter;
import com.hmg.notification.infra.datasource.rdbms.converter.VendorRegionListConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Builder(access = AccessLevel.PROTECTED)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Entity
@Table(name = "vendor_payers")
@EntityListeners(AuditingEntityListener.class)
@Data
public class VendorPayerEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Long id;

  @Column(name = "payer_name")
  private String payerName;

  @Column(name = "vendor_id")
  private String vendorId;

  @Column(name = "vendor_type")
  @Enumerated(EnumType.STRING)
  private VendorType vendorType;

  @Column(name = "notification_types")
  @Convert(converter = NotificationListConverter.class)
  private List<NotificationType> notificationTypes;

  @Column(name = "application_regions")
  @Convert(converter = ApplicationRegionListConverter.class)
  private List<ApplicationRegion> applicationRegions;

  @Column(name = "vendor_regions")
  @Convert(converter = VendorRegionListConverter.class)
  private List<VendorRegion> vendorRegions;
}
