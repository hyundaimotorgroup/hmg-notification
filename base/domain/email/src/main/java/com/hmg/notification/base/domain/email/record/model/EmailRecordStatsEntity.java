package com.hmg.notification.base.domain.email.record.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Getter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class EmailRecordStatsEntity {

  String status;
  Long count;
}
