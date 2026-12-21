package com.hmg.notification.base.common.dto.kakaotalk.template;

import com.hmg.notification.base.common.dto.kakaotalk.enumerate.QuickReplyType;

public record QuickReply(
    Integer ordering, // required
    QuickReplyType type,
    String name,
    String linkMo,
    String linkPc,
    String schemeIos,
    String schemeAndroid,
    Integer bizFormId
) {

}
