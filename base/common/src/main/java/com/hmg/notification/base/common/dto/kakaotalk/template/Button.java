package com.hmg.notification.base.common.dto.kakaotalk.template;

import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.ButtonType;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record Button(
    Integer ordering,     // required
    @Enum(
        clazz = ButtonType.class,
        message = "[Request Body] {type} must be one of WL, AL, DS, BK, MD, BC, BT, AC, BF, P1, P2, P3  with case insensitive")
    @NotBlank(message = "[Request Body] {type} must be given")
    String type,          // required
    String name,          // required
    String linkMo,        // required only if type is WL
    String linkPc,        // required only if type is WL
    String schemeIos,     // required only if type is AL
    String schemeAndroid, // required only if type is AL
    Integer bizFormId,    // required only if type is BF
    String pluginId
) {

  public static final ButtonType[] values = ButtonType.values();

  public static Button addChanelButton() {
    return Button.builder()
        .ordering(0)
        .type(ButtonType.AC.name())
        .name("채널 추가")
        .build();
  }
}
