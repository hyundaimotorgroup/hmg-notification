package com.hmg.notification.backends.kakaotalk.model.nhn.send;

import com.hmg.notification.base.common.dto.kakaotalk.model.KakaotalkTemplateResult;
import com.hmg.notification.base.common.dto.kakaotalk.model.record.KakaotalkRecordResult;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.CreateKakaotalkRecordDto;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;
import org.apache.commons.lang3.stream.Streams;


@Builder(access = AccessLevel.PACKAGE)
public record SendRawMessageRecipient(String recipientNo,
                                      String content,
                                      SendRepresentLink templateRepresentLink,
                                      List<SendButton> buttons) {

  public static SendRawMessageRecipient fromRenderedTemplate(
      String recipientNo,
      KakaotalkTemplateResult template) {

    return SendRawMessageRecipient.builder()
        .recipientNo(recipientNo)
        .content(template.content())
        .templateRepresentLink(
            template.representLink() == null ?
                null
                : SendRepresentLink.of(
                    template.representLink().linkMo(),
                    template.representLink().linkPc(),
                    template.representLink().schemeIos(),
                    template.representLink().schemeAndroid())
        )
        .buttons(
            Streams.of(template.buttons())
                .map(button -> SendButton.of(
                    button.ordering(),
                    button.type(),
                    button.name(),
                    button.linkMo(),
                    button.linkPc(),
                    button.schemeIos(),
                    button.schemeAndroid(),
                    button.bizFormId(),
                    button.pluginId()
                ))
                .toList()
        )
        .build();
  }

  public static SendRawMessageRecipient fromRecord(CreateKakaotalkRecordDto record) {
    return SendRawMessageRecipient.builder()
        .recipientNo(record.receiverNumber())
        .content(record.content())
        .templateRepresentLink(
            record.representLink() == null ?
                null
                : SendRepresentLink.of(
                    record.representLink().linkMo(),
                    record.representLink().linkPc(),
                    record.representLink().schemeIos(),
                    record.representLink().schemeAndroid())
        )
        .buttons(
            Streams.of(record.buttons())
                .map(button -> SendButton.of(
                    button.ordering(),
                    button.type(),
                    button.name(),
                    button.linkMo(),
                    button.linkPc(),
                    button.schemeIos(),
                    button.schemeAndroid(),
                    button.bizFormId(),
                    button.pluginId()
                ))
                .toList()
        )
        .build();
  }

  public static SendRawMessageRecipient fromRecord(KakaotalkRecordResult record) {
    return SendRawMessageRecipient.builder()
        .recipientNo(record.receiverNumber())
        .content(record.content())
        .templateRepresentLink(
            record.representLink() == null ?
                null
                : SendRepresentLink.of(
                    record.representLink().linkMo(),
                    record.representLink().linkPc(),
                    record.representLink().schemeIos(),
                    record.representLink().schemeAndroid())
        )
        .buttons(
            Streams.of(record.buttons())
                .map(button -> SendButton.of(
                    button.ordering(),
                    button.type(),
                    button.name(),
                    button.linkMo(),
                    button.linkPc(),
                    button.schemeIos(),
                    button.schemeAndroid(),
                    button.bizFormId(),
                    button.pluginId()
                ))
                .toList()
        )
        .build();
  }
}
