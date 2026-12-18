package com.hmg.notification.base.common.dto.sms.model.sender;

import com.hmg.notification.base.common.support.Creatable;
import com.hmg.notification.base.common.support.Updatable;
import java.time.ZonedDateTime;
import java.util.UUID;

public interface SmsSenderNumberResult extends Creatable, Updatable {

  Integer id();

  UUID productId();

  String senderNumber();

  ZonedDateTime expiredAt();
}