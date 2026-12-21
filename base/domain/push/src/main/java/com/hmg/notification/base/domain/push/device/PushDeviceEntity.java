package com.hmg.notification.base.domain.push.device;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Builder(access = AccessLevel.PROTECTED)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Entity
@Table(name = "push_devices")
@EntityListeners(AuditingEntityListener.class)
@Data
class PushDeviceEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "id")
  private UUID deviceId;

  @Column(name = "token", nullable = false, unique = true)
  private String token;

  @Column(name = "application_id", nullable = false)
  private UUID applicationId;

  @Column(name = "aws_endpoint_arn", nullable = false)
  private String awsEndpointArn;

  @Column(name = "platform", nullable = false)
  private String platform;

  @Column(name = "push_credential")
  private String pushCredential;

  @Column(name = "locale", length = 7, nullable = false)
  private String locale;

  @Column(name = "device_uuid")
  private String deviceUuid;

  @Column(name = "model", length = 63)
  private String model;

  @Column(name = "os", length = 15)
  private String os;

  @Column(name = "os_version", length = 127)
  private String osVersion;

  @Column(name = "app_version", length = 127)
  private String appVersion;

  @CreatedDate
  @Column(name = "created_at")
  private ZonedDateTime createdAt;

  @CreatedBy
  @Column(name = "created_by")
  private String createdBy;

  @LastModifiedDate
  @Column(name = "updated_at")
  private ZonedDateTime updatedAt;

  @LastModifiedBy
  @Column(name = "updated_by")
  private String updatedBy;
}
