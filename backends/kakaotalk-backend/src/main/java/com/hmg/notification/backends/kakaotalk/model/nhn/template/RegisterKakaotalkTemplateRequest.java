package com.hmg.notification.backends.kakaotalk.model.nhn.template;

import com.hmg.notification.base.common.dto.kakaotalk.enumerate.EmphasizeType;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.MessageType;
import com.hmg.notification.base.common.dto.kakaotalk.template.Button;
import com.hmg.notification.base.common.dto.kakaotalk.template.QuickReply;
import com.hmg.notification.base.common.dto.kakaotalk.template.TemplateRepresentLink;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PACKAGE)
public record RegisterKakaotalkTemplateRequest(
    String templateCode,
    String templateName,
    String templateContent,
    MessageType templateMessageType, // optional, BA(default), EX, AD, MI
    EmphasizeType templateEmphasizeType, // optional, NONE(default), TEXT, IMAGE, ITEM_LIST
    TemplateRepresentLink templateRepresentLink, // optional
    Boolean securityFlag, // optional, false(default)
    String categoryCode, // optional, 999999(default)
    List<Button> buttons,  // max length 5
    List<QuickReply> quickReplies,  // max length 5
    String templateImageUrl,
    String templateImageName
) {

  public static RegisterKakaotalkTemplateRequest of(
      String templateCode,
      String templateName,
      String templateContent,
      MessageType templateMessageType,
      EmphasizeType templateEmphasizeType,
      TemplateRepresentLink templateRepresentLink,
      Boolean securityFlag,
      String categoryCode,
      List<Button> buttons,
      List<QuickReply> quickReplies,
      String imageUrl,
      String imageName) {
    return RegisterKakaotalkTemplateRequest.builder()
        .templateCode(templateCode)
        .templateName(templateName)
        .templateContent(templateContent)
        .templateMessageType(templateMessageType)
        .templateEmphasizeType(templateEmphasizeType)
        .templateRepresentLink(templateRepresentLink)
        .securityFlag(securityFlag)
        .categoryCode(categoryCode)
        .buttons(buttons)
        .quickReplies(quickReplies)
        .templateImageUrl(imageUrl)
        .templateImageName(imageName)
        .build();
  }
}
