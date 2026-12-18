package com.hmg.notification.backends.kakaotalk.model.nhn.template;

import com.hmg.notification.base.common.dto.kakaotalk.enumerate.EmphasizeType;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.MessageType;
import com.hmg.notification.base.common.dto.kakaotalk.template.Button;
import com.hmg.notification.base.common.dto.kakaotalk.template.QuickReply;
import com.hmg.notification.base.common.dto.kakaotalk.template.TemplateComment;
import com.hmg.notification.base.common.dto.kakaotalk.template.TemplateRepresentLink;
import java.util.List;
import lombok.Builder;

@Builder
public record NhnTemplateDetail(
    String plusFriendId,
    String senderKey,
    String plusFriendType,
    String templateCode,
    String kakaoTemplateCode,
    String templateName,
    String templateContent,
    MessageType templateMessageType,
    EmphasizeType templateEmphasizeType,
    TemplateRepresentLink templateRepresentLink,
    Boolean securityFlag,
    String categoryCode,
    List<Button> buttons,
    List<QuickReply> quickReplies,
    String status,
    List<TemplateComment> comments
) {

}
