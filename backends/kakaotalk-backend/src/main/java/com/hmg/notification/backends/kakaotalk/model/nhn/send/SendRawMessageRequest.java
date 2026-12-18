package com.hmg.notification.backends.kakaotalk.model.nhn.send;

import com.hmg.notification.base.common.dto.kakaotalk.model.KakaotalkTemplateResult;
import com.hmg.notification.base.common.dto.kakaotalk.model.record.KakaotalkRecordResult;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.CreateKakaotalkRecordDto;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PACKAGE)
public record SendRawMessageRequest(
    String senderKey,
    String templateCode,
    List<SendRawMessageRecipient> recipientList) {

  public static SendRawMessageRequest singleReceiver(
      String senderKey,
      String receiverNumber,
      KakaotalkTemplateResult template) {
    return SendRawMessageRequest.builder()
        .senderKey(senderKey)
        .templateCode(template.templateCode())
        .recipientList(List.of(
            SendRawMessageRecipient.fromRenderedTemplate(receiverNumber, template)))
        .build();
  }

  public static SendRawMessageRequest singleReceiver(CreateKakaotalkRecordDto record) {
    return SendRawMessageRequest.builder()
        .senderKey(record.senderKey())
        .templateCode(record.templateCode())
        .recipientList(List.of(
            SendRawMessageRecipient.fromRecord(record)))
        .build();
  }

  public static SendRawMessageRequest singleReceiver(KakaotalkRecordResult record) {
    return SendRawMessageRequest.builder()
        .senderKey(record.senderKey())
        .templateCode(record.templateCode())
        .recipientList(List.of(
            SendRawMessageRecipient.fromRecord(record)))
        .build();
  }
}
