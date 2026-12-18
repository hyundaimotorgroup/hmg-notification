package com.hmg.notification.base.domain.sms.record;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Getter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class SmsRecordStatsEntity {
  
  String status;
  Long count;
}
