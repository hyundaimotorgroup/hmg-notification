package com.hmg.notification.base.common.dto.admin.enumerate;

import java.util.Collection;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum ComponentType {
  ADMIN(List.of(ApplicationType.values())),
  EMAIL(List.of(ApplicationType.EMAIL)),
  SMS(List.of(ApplicationType.SMS)),
  PUSH(List.of(ApplicationType.PUSH)),
  KAKAOTALK(List.of(ApplicationType.values())), //TODO : Temporarily allowing API-KEY authentication for all types in order to provide the management API to KakaoTalk
                                                // This code needs to be modified later so that only KakaoTalk can be authenticated.
  PIPELINE(List.of(ApplicationType.SMS, ApplicationType.KAKAOTALK, ApplicationType.WHATSAPP, ApplicationType.RCS)),
  SEND(List.of(ApplicationType.values())),
  WEBHOOK(List.of(ApplicationType.values())),
  CONSUMER(List.of(ApplicationType.values())),
  ;

  private final Collection<ApplicationType> allowedApplicationTypes;
}
