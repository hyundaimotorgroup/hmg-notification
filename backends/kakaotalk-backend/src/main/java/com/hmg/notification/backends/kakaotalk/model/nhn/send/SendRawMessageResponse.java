package com.hmg.notification.backends.kakaotalk.model.nhn.send;

import static com.hmg.notification.modules.csp.nhn.model.NhnCloudAbstractResponse.convertNhnCloudErrorCode;

import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.NhnCloudException;
import com.hmg.notification.base.common.error.NhnCloudKakaotalkErrorType;
import java.util.List;


public record SendRawMessageResponse(
    String requestId,
    String senderGroupingKey,
    List<SendResult> sendResults
) {

  public record SendResult(
      Long recipientSeq,
      String recipientNo,
      Integer resultCode,
      String resultMessage,
      String recipientGroupingKey
  ) {

  }

  public void verifySingleSendResult() {
    final int SUCCESS_CODE = 0;

    if (sendResults == null) {
      throw NhnCloudException.of(
          "response data is null",
          ErrorType.NHNCLOUD_CLIENT_RESPONSE_FORMAT_ERROR.getMessage(),
          ErrorType.NHNCLOUD_CLIENT_RESPONSE_FORMAT_ERROR, null);
    }

    if (sendResults.size() != 1) {
      throw NhnCloudException.of(
          "invalid sendResults size=" + sendResults.size(),
          ErrorType.NHNCLOUD_CLIENT_RESPONSE_FORMAT_ERROR.getMessage(),
          ErrorType.NHNCLOUD_CLIENT_RESPONSE_FORMAT_ERROR, null);
    }

    if (sendResults.get(0).resultCode != SUCCESS_CODE) {
      final NhnCloudKakaotalkErrorType nhnCloudKakaotalkErrorType = NhnCloudKakaotalkErrorType.getErrorType(sendResults.get(0).resultCode());
      final ErrorType errorType = nhnCloudKakaotalkErrorType.convertToErrorType();
      final String description = nhnCloudKakaotalkErrorType.isNhnMessageRequired() ? sendResults.get(0).resultMessage() : errorType.getMessage();

      throw NhnCloudException.of(
          String.format("resultCode=%s, resultMessage=%s", convertNhnCloudErrorCode(sendResults.get(0).resultCode), sendResults.get(0).resultMessage),
          description, errorType, null);
    }
  }
}
