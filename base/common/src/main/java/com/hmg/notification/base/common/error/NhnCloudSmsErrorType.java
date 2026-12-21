package com.hmg.notification.base.common.error;

import java.util.HashMap;
import java.util.Map;
import lombok.Getter;
import lombok.NonNull;

@Getter
public enum NhnCloudSmsErrorType {

  // ── 공통 ──────────────────────────────────────────────────────────────
  SUCCESS(0, "성공"),
  INVALID_PARAM(4, "파라미터 유효성 검증 실패"),
  INVALID_APPKEY(-1000, "유효하지 않은 앱키"),
  APPKEY_NOT_FOUND(-1001, "존재하지 않는 앱키"),
  APPKEY_DISABLED(-1002, "사용 종료된 앱키"),
  NOT_PROJECT_MEMBER(-1003, "프로젝트에 포함되지 않는 멤버"),
  IP_NOT_ALLOWED(-1004, "허용되지 않는 IP"),
  INVALID_MEMBER(-1007, "유효하지 않은 멤버"),
  PROJECT_BLOCKED(-1008, "차단된 프로젝트"),
  API_VERSION_DEPRECATED(-9995, "유효하지 않는 API 버전"),
  INVALID_CONTENT_TYPE(-9996, "유효하지 않는 contentType"),
  INVALID_API_REQUEST(-9997, "유효하지 않는 JSON 형식"),
  NON_EXISTENT_API(-9998, "존재하지 않는 API"),
  UNKNOWN_ERROR(-9999, "시스템 오류"),

  // ── 발송/조회 ──────────────────────────────────────────────────────────
  INVALID_SEARCH_CONDITION(-1005, "유효하지 않는 검색 조건"),
  INVALID_MESSAGE_TYPE(-1006, "유효하지 않는 발송 메시지 유형"),
  INVALID_DATE_FORMAT(-2000, "유효하지 않는 날짜 형식"),
  RECIPIENT_IS_MISSING(-2001, "수신자가 비어 있음"),
  ATTACHMENT_NAME_IS_INVALID(-2002, "첨부 파일 이름이 잘못됨"),
  ATTACHMENT_EXTENSION_IS_INVALID(-2003, "첨부 파일 확장자가 jpg, jpeg가 아님"),
  ATTACHMENT_EXTENSION_IS_NOT_EXIST(-2004, "첨부 파일이 만료되거나 존재하지 않음"),
  ATTACHMENT_FILE_SIZE_ERROR(-2005, "첨부 파일 사이즈가 300KB 초과"),
  INVALID_TEMPLATE_SEND_TYPE(-2006, "템플릿 발송 유형과 요청 발송 유형 불일치"),
  INVALID_REQUEST_ID(-2008, "요청 ID(requestId)가 잘못됨"),
  ATTACHMENT_FILE_UPLOAD_FAILED(-2009, "첨부 파일 업로드 서버 오류"),
  ATTACHMENT_FILE_TYPE_IS_INVALID(-2010, "첨부 파일 업로드 유형이 잘못됨"),
  REQUIRED_SEARCH_PARAM_MISSING(-2011, "필수 조회 파라미터가 비어 있음"),
  INVALID_DETAIL_SEARCH_PARAM(-2012, "상세 조회 파라미터가 잘못됨"),
  MESSAGE_TITLE_OR_BODY_IS_MISSING(-2014, "제목 또는 본문이 비어 있음"),
  MESSAGE_TITLE_OR_BODY_EXCEEDED_MAX_BYTE(-2015, "제목 또는 본문이 최대 바이트 초과"),
  RECIPIENT_COUNT_EXCEEDED(-2016, "수신자가 1,000명 초과"),
  EXCEL_CREATION_FAILED(-2017, "Excel 생성 실패"),
  MESSAGE_RECIPIENT_NUMBER_IS_MISSING(-2018, "수신자 번호가 비어 있음"),
  MESSAGE_RECIPIENT_NUMBER_IS_INVALID(-2019, "수신자 번호가 유효하지 않음"),
  MESSAGE_FAILED_INSERT_QUEUE(-2021, "시스템 오류(큐 저장 실패)"),
  MESSAGE_REQUEST_DATE_IS_INVALID(-2022, "요청 일시가 현재 시간보다 이전"),
  MESSAGE_NOT_ALLOWED_CHARACTER(-2023, "제목 또는 본문에 허용되지 않는 문자 포함"),
  LMS_MMS_INTERNATIONAL_SEND_NOT_ALLOWED(-2024, "LMS/MMS로 국제 발송 불가"),
  MESSAGE_INVALID_COUNTRY_CODE(-2044, "발송 불가능한 국가 코드"),
  MESSAGE_INTERNATIONAL_MESSAGE_BLOCKED(-2045, "국제 발송 차단"),
  MESSAGE_COUNTRY_CODE_BLOCKED(-2046, "차단된 국가에 발송"),
  MESSAGE_INDICATOR_BLOCKED(-2047, "차단 제한 건수 초과"),
  INTERNATIONAL_MESSAGE_BODY_EXCEEDED_MAX_LENGTH(-2048, "국제 발송 본문이 최대 길이 초과"),
  INTERNATIONAL_CONVERSION_FAILED(-2050, "국제 발송 전환 실패"),
  CONVERSION_RATE_BLOCKED(-2051, "전환율 기반 차단으로 발송 실패"),
  ORG_MONTHLY_SEND_LIMIT_EXCEEDED(-2052, "조직 당 월별 발송량 초과"),
  SEARCH_RANGE_EXCEEDED_ONE_MONTH(-4000, "조회 범위가 한달 초과"),
  MESSAGE_AD_GUIDEMENT_IS_MISSING(-8000, "인증 발송에 인증 문구 미포함"),

  // ── 발신 번호 ──────────────────────────────────────────────────────────
  MESSAGE_NOT_REGISTERED_SENDNO(-2312, "발신 번호가 비어 있거나 미등록 상태"),
  SENDNO_BLOCKED(-2313, "차단된 발신 번호"),

  // ── 080 수신거부 ───────────────────────────────────────────────────────
  UNSUBSCRIBE_NOT_JOINED(-6000, "수신 거부 기능을 사용하고 있지 않음"),
  RECIPIENT_UNSUBSCRIBED(-6001, "수신 거부된 번호"),
  UNSUBSCRIBE_GUIDE_MISSING(-6003, "본문에 수신 거부 안내 메시지 없음"),
  UNSUBSCRIBE_NO_EMPTY_OR_NOT_JOINED(-6004, "수신 거부 번호가 비어 있거나 미가입 번호"),

  // ── 수신 결과 코드: 이통사 ────────────────────────────────────────────
  CARRIER_SUCCESS(1000, "성공"),
  CARRIER_SEND_FAILED_WIRELESS(1001, "전송 실패(무선망단)"),
  CARRIER_RECIPIENT_FORMAT_ERROR(1002, "수신 번호 형식 오류"),
  CARRIER_SENDER_FORMAT_ERROR(1003, "발신 번호 형식 오류"),
  CARRIER_TTL_EXCEEDED(1019, "TTL 초과"),
  CARRIER_SEND_TIMEOUT(2000, "전송 시간 초과"),
  CARRIER_SEND_FAILED_WIRELESS_TO_DEVICE(2001, "전송 실패(무선망 > 단말기단)"),
  CARRIER_SEND_FAILED_DEVICE(2002, "전송 실패(무선망 > 단말기단)"),
  CARRIER_DEVICE_POWER_OFF(2003, "단말기 전원 꺼짐"),
  CARRIER_MESSAGE_BUFFER_FULL(2004, "메시지 버퍼 초과로 전달 불가"),
  CARRIER_OUT_OF_COVERAGE(2005, "음영 지역"),
  CARRIER_MESSAGE_DELETED(2006, "메시지 삭제됨"),
  CARRIER_TEMPORARY_DEVICE_ISSUE(2007, "일시적인 단말 문제"),
  CARRIER_CANNOT_SEND(3000, "전송할 수 없음"),
  CARRIER_NO_SUBSCRIBER(3001, "가입자 없음"),
  CARRIER_ADULT_AUTH_FAILED(3002, "성인 인증 실패"),
  CARRIER_RECIPIENT_FORMAT_ERROR_OR_INVALID_NUMBER(3003, "수신 번호 형식 오류 또는 결번"),
  CARRIER_DEVICE_SERVICE_SUSPENDED(3004, "단말기 서비스 일시 정지"),
  CARRIER_DEVICE_CALL_PROCESSING(3005, "단말기 호 처리 상태로 단말 미도달"),
  CARRIER_CALL_REJECTED(3006, "착신 거절"),
  CARRIER_CALLBACK_URL_NOT_SUPPORTED(3007, "콜백 URL을 받을 수 없는 단말기"),
  CARRIER_OTHER_DEVICE_ISSUE(3008, "기타 단말기 문제"),
  CARRIER_MESSAGE_FORMAT_ERROR(3009, "메시지 형식 오류"),
  CARRIER_MMS_NOT_SUPPORTED(3010, "MMS 미지원 단말"),
  CARRIER_SERVER_ERROR(3011, "서버 오류"),
  CARRIER_SPAM(3012, "스팸"),
  CARRIER_SERVICE_REJECTED(3013, "서비스 거부"),
  CARRIER_ETC(3014, "기타"),
  CARRIER_NO_ROUTE(3015, "전송 경로 없음"),
  CARRIER_ATTACH_FILE_SIZE_LIMIT(3016, "첨부 파일 크기 제한 실패"),
  CARRIER_SENDER_NUMBER_FORMAT_ERROR_BY_SPOOFING_PREVENTION(3017, "발신 번호 변작 방지 서비스에 의거한 번호 형식 오류"),
  CARRIER_SENDER_NUMBER_PERSONAL_SUBSCRIBER(3018, "발신 번호 변작 방지 서비스에 가입된 휴대폰 개인 가입자 번호"),
  CARRIER_SENDER_NUMBER_BLOCKED_BY_KISA(3019, "KISA 또는 미래부에서 모든 고객사에 대하여 차단 처리한 발신 번호"),

  // ── 수신 결과 코드: 국제발송 ──────────────────────────────────────────
  INTL_SIGNATURE_FORMAT_ERROR(4001, "시그니처 형식 오류"),
  INTL_SENDER_NUMBER_ERROR(4002, "발신번호 오류"),
  INTL_RECIPIENT_NUMBER_ERROR(4003, "수신번호 오류"),
  INTL_TEMPORARY_DEVICE_ISSUE(4004, "일시적인 단말 문제"),
  INTL_NO_SUBSCRIBER(4005, "가입자 없음"),
  INTL_RECIPIENT_ERROR(4006, "수신자 오류로 인한 발송 오류"),
  INTL_CARRIER_ERROR_OR_BLOCKED(4007, "통신사 오류 혹은 차단"),
  INTL_SPAM(4008, "스팸"),
  INTL_TEMPORARY_NETWORK_ERROR(4009, "일시적 네트워크 오류"),
  INTL_ABNORMAL_SEND_PATTERN(4010, "비정상적인 전송 패턴으로 인한 실패");


  private final Integer resultCode;
  private final String resultMessage;
  private static final Map<Integer, NhnCloudSmsErrorType> ERROR_CODE_MAP = new HashMap<>();

  static {
    for (NhnCloudSmsErrorType errorType : NhnCloudSmsErrorType.values()) {
      ERROR_CODE_MAP.put(errorType.getResultCode(), errorType);
    }
  }

  NhnCloudSmsErrorType(final int resultCode, @NonNull final String resultMessage) {
    this.resultCode = resultCode;
    this.resultMessage = resultMessage;
  }

  public ErrorType convertToErrorType() {
    return switch (this) {
      case RECIPIENT_IS_MISSING -> ErrorType.SMS_RECIPIENT_IS_MISSING;
      case ATTACHMENT_NAME_IS_INVALID -> ErrorType.SMS_ATTACHMENT_NAME_IS_INVALID;
      case ATTACHMENT_EXTENSION_IS_INVALID -> ErrorType.SMS_ATTACHMENT_EXTENSION_IS_INVALID;
      case ATTACHMENT_EXTENSION_IS_NOT_EXIST -> ErrorType.SMS_ATTACHMENT_EXTENSION_IS_NOT_EXIST;
      case ATTACHMENT_FILE_SIZE_ERROR -> ErrorType.SMS_ATTACHMENT_FILE_SIZE_ERROR;
      case ATTACHMENT_FILE_UPLOAD_FAILED -> ErrorType.SMS_NHN_CLOUD_API_ERROR;
      case ATTACHMENT_FILE_TYPE_IS_INVALID -> ErrorType.SMS_NHN_CLOUD_API_ERROR;
      case MESSAGE_TITLE_OR_BODY_IS_MISSING -> ErrorType.SMS_MESSAGE_TITLE_OR_BODY_IS_MISSING;
      case MESSAGE_TITLE_OR_BODY_EXCEEDED_MAX_BYTE -> ErrorType.SMS_MESSAGE_TITLE_OR_BODY_EXCEEDED_MAX_BYTE;
      case MESSAGE_RECIPIENT_NUMBER_IS_MISSING -> ErrorType.SMS_MESSAGE_RECIPIENT_NUMBER_IS_MISSING;
      case MESSAGE_RECIPIENT_NUMBER_IS_INVALID -> ErrorType.SMS_MESSAGE_RECIPIENT_NUMBER_IS_INVALID;
      case MESSAGE_FAILED_INSERT_QUEUE -> ErrorType.SMS_NHN_CLOUD_API_ERROR;
      case MESSAGE_REQUEST_DATE_IS_INVALID -> ErrorType.SMS_MESSAGE_REQUEST_DATE_IS_INVALID;
      case MESSAGE_NOT_ALLOWED_CHARACTER -> ErrorType.SMS_MESSAGE_NOT_ALLOWED_CHARACTER;
      case MESSAGE_INVALID_COUNTRY_CODE -> ErrorType.SMS_MESSAGE_INVALID_COUNTRY_CODE;
      case MESSAGE_INTERNATIONAL_MESSAGE_BLOCKED -> ErrorType.SMS_MESSAGE_INTERNATIONAL_MESSAGE_BLOCKED;
      case MESSAGE_COUNTRY_CODE_BLOCKED -> ErrorType.SMS_MESSAGE_COUNTRY_CODE_BLOCKED;
      case MESSAGE_INDICATOR_BLOCKED -> ErrorType.SMS_MESSAGE_INDICATOR_BLOCKED;
      case INTERNATIONAL_MESSAGE_BODY_EXCEEDED_MAX_LENGTH -> ErrorType.SMS_INTERNATIONAL_MESSAGE_BODY_EXCEEDED_MAX_LENGTH;
      case MESSAGE_NOT_REGISTERED_SENDNO -> ErrorType.SMS_MESSAGE_NOT_REGISTERED_SENDNO;
      case MESSAGE_AD_GUIDEMENT_IS_MISSING -> ErrorType.SMS_MESSAGE_AD_GUIDEMENT_IS_MISSING;
      case INVALID_API_REQUEST -> ErrorType.SMS_COMMON_INVALID_API_REQUEST;
      case NON_EXISTENT_API -> ErrorType.SMS_COMMON_NON_EXISTENT_API;
      default -> ErrorType.NHNCLOUD_CLIENT_RESPONSE_FORMAT_ERROR;
    };
  }

  public static NhnCloudSmsErrorType getErrorType(Integer resultCode) {
    NhnCloudSmsErrorType nhnCloudSmsErrorType = ERROR_CODE_MAP.get(resultCode);

    return nhnCloudSmsErrorType != null ? nhnCloudSmsErrorType : UNKNOWN_ERROR;
  }

  public boolean isNhnMessageRequired() {
    return this == UNKNOWN_ERROR;
  }

}