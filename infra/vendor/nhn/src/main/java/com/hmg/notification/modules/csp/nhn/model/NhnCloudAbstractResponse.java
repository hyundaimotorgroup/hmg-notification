package com.hmg.notification.modules.csp.nhn.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.NhnCloudException;
import com.hmg.notification.base.common.error.NhnCloudKakaotalkErrorType;
import com.hmg.notification.base.common.error.NhnCloudSmsErrorType;
import java.util.Optional;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@Slf4j
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public abstract class NhnCloudAbstractResponse<T> {

  private NhnCloudResponseHeader header;

  @JsonIgnore
  protected abstract T getBody();

  /*
    Will be deprecated after adding errorType each message channel. ex) NhnCloudKakaotalkErrorType
    This method will be replaced by below method with ApplicationType method parameter.
   */
  @Deprecated
  public static <R extends NhnCloudAbstractResponse<T>, T> T checkAndReturn(
      @NonNull final ResponseEntity<R> responseEntity) throws NhnCloudException {
    if (responseEntity.getStatusCode() != HttpStatus.OK
        || responseEntity.getBody() == null) {
      throw NhnCloudException.of(
          "Cannot recognize nhn cloud client response entity",
          ErrorType.NHNCLOUD_CLIENT_RESPONSE_FORMAT_ERROR.getMessage(),
          ErrorType.NHNCLOUD_CLIENT_RESPONSE_FORMAT_ERROR);
    }

    var response = responseEntity.getBody();
    if (response == null
        || response.getHeader() == null
        || !response.getHeader().isSuccessful) {
      final String resultMessage = Optional.ofNullable(response)
          .map(NhnCloudAbstractResponse::getHeader)
          .map(NhnCloudResponseHeader::getResultMessage)
          .orElse(null);

      log.warn("NHN Cloud returned error response={}", response);
      throw NhnCloudException.of(
          String.format(
              "NHN Cloud service responds as non successfully finished for given request; %s; Response Header: %s",
              responseEntity,
              resultMessage),
          ErrorType.NHNCLOUD_CLIENT_RESPONSE_FORMAT_ERROR.getMessage(),
          ErrorType.NHNCLOUD_CLIENT_RESPONSE_FORMAT_ERROR,
          null);
    }

    return response.getBody();
  }

  public static <R extends NhnCloudAbstractResponse<T>, T> T checkAndReturn(
      @NonNull final ResponseEntity<R> responseEntity, ApplicationType applicationType)
      throws NhnCloudException {
    check(responseEntity, applicationType);

    return responseEntity.getBody().getBody();
  }

  public static <R extends NhnCloudAbstractResponse<?>> void check(
      @NonNull final ResponseEntity<R> responseEntity,
      final ApplicationType applicationType) throws NhnCloudException {
    if (responseEntity.getStatusCode() != HttpStatus.OK
        || responseEntity.getBody() == null) {
      throw NhnCloudException.of(
          "Cannot recognize nhn cloud client response entity",
          ErrorType.NHNCLOUD_CLIENT_RESPONSE_FORMAT_ERROR.getMessage(),
          ErrorType.NHNCLOUD_CLIENT_RESPONSE_FORMAT_ERROR);
    }

    var response = responseEntity.getBody();
    if (response == null
        || response.getHeader() == null
        || !response.getHeader().isSuccessful) {
      final Integer resultCode = Optional.ofNullable(response)
          .map(NhnCloudAbstractResponse::getHeader)
          .map(NhnCloudResponseHeader::getResultCode)
          .orElse(null);
      final String resultMessage = Optional.ofNullable(response)
          .map(NhnCloudAbstractResponse::getHeader)
          .map(NhnCloudResponseHeader::getResultMessage)
          .orElse(null);

      if (ApplicationType.KAKAOTALK.equals(applicationType)) {
        final NhnCloudKakaotalkErrorType nhnCloudKakaotalkErrorType = NhnCloudKakaotalkErrorType.getErrorType(
            resultCode);
        final ErrorType errorType = nhnCloudKakaotalkErrorType.convertToErrorType();
        final String description = nhnCloudKakaotalkErrorType.isNhnMessageRequired() ?
                                   resultMessage :
                                   errorType.getMessage();

        throw NhnCloudException.of(
            String.format(
                "NHN Cloud service responds as non successfully finished for given request; %s; Response Header: %s",
                responseEntity,
                resultMessage),
            description, errorType, null);
      } else if (ApplicationType.SMS.equals(applicationType)) {
        final NhnCloudSmsErrorType nhnCloudSmsErrorType = NhnCloudSmsErrorType.getErrorType(
            resultCode);
        final ErrorType errorType = nhnCloudSmsErrorType.convertToErrorType();
        final String description = nhnCloudSmsErrorType.isNhnMessageRequired() ?
                                   resultMessage :
                                   errorType.getMessage();

        throw NhnCloudException.of(
            String.format(
                "NHN Cloud service responds as non successfully finished for given request; %s; Response Header: %s",
                responseEntity,
                resultMessage),
            description, errorType, null);
      }

      throw NhnCloudException.of(
          String.format(
              "NHN Cloud service responds as non successfully finished for given request; %s; Response Header: %s",
              responseEntity,
              resultMessage),
          ErrorType.NHNCLOUD_CLIENT_RESPONSE_FORMAT_ERROR.getMessage(),
          ErrorType.NHNCLOUD_CLIENT_RESPONSE_FORMAT_ERROR,
          null);
    }
  }

  public static String convertNhnCloudErrorCode(Integer resultCode) {
    return resultCode.toString() + "N";
  }

  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  public static final class NhnCloudResponseHeader {

    private Boolean isSuccessful;
    private Integer resultCode;
    private String resultMessage;
  }
}
