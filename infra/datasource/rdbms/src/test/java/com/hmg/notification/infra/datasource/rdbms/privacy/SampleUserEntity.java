package com.hmg.notification.infra.datasource.rdbms.privacy;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Entity
@Table(name = "sample_user")
@NoArgsConstructor
@AllArgsConstructor
@Data
public class SampleUserEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Long id;

  @Convert(converter = EncryptedColumnConverter.class)
  @Column(name = "phone_number", columnDefinition = "BLOB")
  private String phoneNumber;

  @Column(name = "description")
  private String description;
}
