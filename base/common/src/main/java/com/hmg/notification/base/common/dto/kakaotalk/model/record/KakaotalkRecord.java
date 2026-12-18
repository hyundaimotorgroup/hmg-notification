package com.hmg.notification.base.common.dto.kakaotalk.model.record;

import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkRecordStatusType;
import java.util.UUID;

public interface KakaotalkRecord {

  UUID applicationId();

  UUID productId();

  UUID entryId();

  UUID templateId();

  String templateName();

  Integer recordId();

  String senderKey();

  String receiverNumber();

  String billingKey();

  String templateCode();

  String channelId();

  String content();

  String imageUrl();

  String messageType();

  String emphasizeType();

  Boolean securityFlag();

  String categoryCode();

  KakaotalkRecordStatusType status();

  String requestId();

  String cspResultCode();
}
