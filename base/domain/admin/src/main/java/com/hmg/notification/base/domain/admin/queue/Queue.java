package com.hmg.notification.base.domain.admin.queue;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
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
@Table(name = "quotas")
@EntityListeners(AuditingEntityListener.class)
@Data
public class Queue {

  @Id
  @GeneratedValue
  @Column(name = "id")
  private Integer id;

  @Column(name = "product_id", length = 36)
  private String productId;

  @Column(name = "name", length = 16)
  private String name;

  @Column(name = "description", length = 2048)
  private String description;

  @Column(name = "enabled")
  private Boolean enabled;
}
