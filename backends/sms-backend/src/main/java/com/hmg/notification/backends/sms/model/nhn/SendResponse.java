package com.hmg.notification.backends.sms.model.nhn;

import static com.hmg.notification.modules.csp.nhn.model.NhnCloudAbstractResponse.convertNhnCloudErrorCode;

import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.NhnCloudException;
import com.hmg.notification.base.common.error.NhnCloudSmsErrorType;
import java.util.List;

public record SendResponse(SendData data) {

  public record SendData(
      String requestId,
      String statusCode,
      String senderGroupingKey,
      List<SendResult> sendResultList) {

    public record SendResult(
        String recipientNo,
        Integer resultCode,
        String resultMessage,
        Long recipientSeq,
        String recipientGroupingKey) {

    }
  }

  public void verifySingleSendResult() {
    if (data == null) {
      throw NhnCloudException.of(
          "response data is null",
          ErrorType.NHNCLOUD_CLIENT_RESPONSE_FORMAT_ERROR, null);
    }
    if (data.sendResultList.size() != 1) {
      throw NhnCloudException.of(
          String.format("requestId=%s, invalid sendResults size=%s", data.requestId(), data.sendResultList.size()),
          ErrorType.NHNCLOUD_CLIENT_RESPONSE_FORMAT_ERROR, null);
    }
    if (data.sendResultList.get(0).resultCode != 0) {
      final NhnCloudSmsErrorType nhnCloudSmsErrorType = NhnCloudSmsErrorType.getErrorType(data.sendResultList.get(0).resultCode());
      final ErrorType errorType = nhnCloudSmsErrorType.convertToErrorType();
      final String description = nhnCloudSmsErrorType.isNhnMessageRequired() ? data.sendResultList.get(0).resultMessage() : errorType.getMessage();

      throw NhnCloudException.of(
          String.format("requestId=%s, resultCode=%s, resultMessage=%s", data.requestId(), convertNhnCloudErrorCode(data.sendResultList.get(0).resultCode), data.sendResultList.get(0).resultMessage),
          description, errorType, null);
    }
  }
}
