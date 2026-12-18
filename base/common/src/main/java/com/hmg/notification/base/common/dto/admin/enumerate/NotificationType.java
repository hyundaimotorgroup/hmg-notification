package com.hmg.notification.base.common.dto.admin.enumerate;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

@Getter
public enum NotificationType {
  PUSH(1, "push"), // 1 << 0
  SMS(2, "sms"), // 1 << 1
  EMAIL(4, "email"), // 1 << 2
  KAKAOTALK(8, "kakaotalk"),
  WHATSAPP(16, "whatsapp"), // 1 << 3
  RCS(32, "rcs"); // 1 << 5

  int flag;
  String name;

  NotificationType(int flag, String name) {
    this.flag = flag;
    this.name = name;
  }

  public static Set<NotificationType> specifyFlags(int number) {
    var set = new HashSet<NotificationType>();

    if ((number & PUSH.flag) != 0) {
      set.add(PUSH);
    }
    if ((number & SMS.flag) != 0) {
      set.add(SMS);
    }
    if ((number & EMAIL.flag) != 0) {
      set.add(EMAIL);
    }
    if ((number & KAKAOTALK.flag) != 0) {
      set.add(KAKAOTALK);
    }
    if ((number & WHATSAPP.flag) != 0) {
      set.add(WHATSAPP);
    }
    if ((number & RCS.flag) != 0) {
      set.add(RCS);
    }

    return CollectionUtils.isEmpty(set) ? null : set;
  }

  public static int toBitwiseFlag(Collection<NotificationType> notificationTypes) {
    return notificationTypes.stream().map(NotificationType::getFlag).reduce(Integer::sum).orElse(0);
  }

  public static NotificationType of(String notificationType) {
    for (var value : NotificationType.values()) {
      if (StringUtils.equalsIgnoreCase(notificationType, value.name())) {
        return value;
      }
    }
    throw new IllegalArgumentException("No such notification type; " + notificationType);
  }
}
