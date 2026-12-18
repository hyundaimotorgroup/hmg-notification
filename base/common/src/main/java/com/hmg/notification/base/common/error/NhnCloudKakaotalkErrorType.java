package com.hmg.notification.base.common.error;

import java.util.HashMap;
import java.util.Map;
import lombok.Getter;
import lombok.NonNull;

@Getter
public enum NhnCloudKakaotalkErrorType {

  // ── NHN Cloud API 공통 ────────────────────────────────────────────────
  SUCCESS(0, "성공"),
  INVALID_PARAM(4, "파라미터 유효성 검증 실패"),
  INVALID_APPKEY(-1000, "유효하지 않은 앱키"),
  INVALID_SECRET_KEY(-1001, "유효하지 않은 비밀 키"),
  INVALID_SMS_APPKEY(-1002, "유효하지 않은 SMS 앱키"),
  INVALID_SMS_SENDER_NO(-1003, "유효하지 않은 SMS 발신 번호"),
  DUPLICATE_IDEMPOTENCY_KEY(-1005, "10분간 동일한 X-NC-API-IDEMPOTENCY-KEY 값으로 메시지 발송을 요청한 경우"),
  SENDER_PROFILE_HAS_NO_SENDER_KEY(-1006, "발신 프로필이 발신 키를 가지고 있지 않은 경우"),
  INVALID_UNSUBSCRIBE_NO(-1019, "유효하지 않은 대체 발송 080수신거부 번호"),
  INVALID_UUID(-1020, "유효하지 않은 UUID"),
  FIELD_MAX_LENGTH_EXCEEDED(-2000, "특정 필드값이 최대 길이 초과할 경우"),
  REQUIRED_FIELD_BLANK(-2001, "특정 필드값이 필수 값이 공백인 경우"),
  REQUIRED_FIELD_NULL(-2002, "특정 필드값이 NULL일 경우"),
  FIELD_MIN_LENGTH_ERROR(-2003, "특정 필드값이 최소 길이보다 작을 경우"),
  FIELD_LENGTH_OUT_OF_RANGE(-2004, "특정 필드값이 최대 길이보다 클 경우"),
  FIELD_VALUE_OUT_OF_RANGE(-2005, "특정 필드값이 제한된 범위 내의 값이 아닌 경우"),
  SENDER_PROFILE_NOT_EXIST(-2017, "존재하지 않는 발신 프로필"),
  INVALID_TEMPLATE_REPRESENT_LINK_PARAM(-2036, "TemplateRepresentLink 파라미터가 유효하지 않은 경우"),
  RESEND_SETTING_NOT_CONFIGURED(-2502, "발송 실패 설정이 되어 있지 않고, 대체 발송을 요청했을 경우"),
  REQUEST_BODY_INVALID(-3002, "필요한 요청 본문(request body) 내용을 읽을 수 없을 경우"),
  TEMPLATE_ITEM_SUMMARY_TITLE_REPLACEMENT_UNAVAILABLE(-3038, "templateItem summary의 title은 치환 변수를 가질 수 없음"),
  ITEM_HIGHLIGHT_WITH_THUMBNAIL_LENGTH_EXCEEDED(-3040, "썸네일이 있는 아이템하이라이트의 title은 최대 21글자, description은 최대 13글자"),
  IMAGE_URL_PROTOCOL_REQUIRED(-3041, "imageUrl은 http:// https:// 을 반드시 포함해야 함"),
  INVALID_TN_BUTTON_NAME(-3051, "TN 버튼 이름은 '전화 연결', '고객센터 연결', '상담원 연결' 중 하나여야 합니다."),
  TN_BUTTON_TEL_NUMBER_REQUIRED(-3052, "TN 버튼에는 telNumber 필드가 필수입니다."),
  INVALID_TELEPHONE_NUMBER_FORMAT(-3053, "유효하지 않은 전화번호 형식입니다. 숫자와 하이픈만 사용 가능하며, 최대 14자까지 입력할 수 있습니다."),
  QUICK_REPLY_NAME_NOT_EXIST(-3101, "바로연결명이 존재하지 않는 경우"),
  QUICK_REPLY_NAME_REPLACEMENT_UNAVAILABLE(-3102, "바로연결명은 치환자를 포함할 수 없음"),
  REQUIRED_FIELD_EMPTY(-3303, "필수 입력값이 누락되었습니다."),
  FIELD_VALUE_OUT_OF_VALID_RANGE(-3304, "입력값이 유효한 범위를 벗어났습니다. 지정된 범위 내의 값을 입력해주세요."),
  CHAT_BUBBLE_TYPE_FIELD_NOT_ALLOWED(-3305, "선택한 chatBubbleType에는 특정 필드를 사용할 수 없습니다."),
  COMMERCE_TYPE_BUTTON_REQUIRED(-3306, "커머스 타입 메시지에는 버튼이 반드시 포함되어야 합니다."),
  LINK_TYPE_REQUIRED_FIELD_MISSING(-3307, "linkType의 필수 입력 항목이 누락되었습니다."),
  LINK_TYPE_MULTIPLE_REQUIRED_FIELDS_MISSING(-3308, "linkType의 여러 필수 입력 항목이 누락되었습니다."),
  APP_LINK_REQUIRED_FIELDS_MISSING(-3309, "템플릿에 앱링크(AL) 사용 시, schemeAndroid, schemeIos, linkMo 중 최소 두 가지를 입력해야 합니다."),
  WEB_LINK_PROTOCOL_REQUIRED(-3310, "웹링크 URL(linkMo/linkPc)은 'http://' 또는 'https://'를 포함해야 합니다."),
  AC_BUTTON_MUST_BE_FIRST_FOR_TEXT_IMAGE(-3311, "메시지 타입이 텍스트 또는 이미지인 경우, 채널 추가(AC) 버튼은 첫 번째 버튼이어야 합니다."),
  AC_BUTTON_MUST_BE_LAST_FOR_NON_TEXT_IMAGE(-3312, "메시지 타입이 텍스트 또는 이미지가 아닌 경우, 채널 추가(AC) 버튼은 마지막 버튼이어야 합니다."),
  COUPON_URL_INVALID(-3313, "쿠폰 URL 정보가 잘못되었습니다."),
  COUPON_REQUIRED_FIELD_MISSING(-3314, "쿠폰 정보 입력 시 필수 항목이 누락되었습니다."),
  INVALID_COUPON_TITLE(-3315, "쿠폰 제목이 유효하지 않습니다."),
  COMMERCE_REQUIRED_FIELD_MISSING(-3316, "커머스 정보 입력 시 필수 항목이 누락되었습니다."),
  VIDEO_REQUIRED_FIELD_MISSING(-3317, "비디오 정보 입력 시 필수 항목이 누락되었습니다."),
  VIDEO_URL_INVALID(-3318, "비디오 URL이 유효한 형식이 아닙니다."),
  IMAGE_REQUIRED_FIELD_MISSING(-3319, "이미지 정보 입력 시 필수 항목이 누락되었습니다."),
  CAROUSEL_LIST_SIZE_OUT_OF_RANGE(-3320, "캐러셀 아이템 개수가 허용된 범위(최소/최대값)를 벗어났습니다."),
  CAROUSEL_HEAD_LINK_MO_REQUIRED(-3321, "캐러셀 헤더에 링크 입력 시, linkMo는 필수입니다."),
  CAROUSEL_HEAD_REQUIRED_FIELD_MISSING(-3322, "캐러셀 헤더 정보 입력 시 필수 항목이 누락되었습니다."),
  CAROUSEL_TAIL_REQUIRED_FIELD_MISSING(-3323, "캐러셀 푸터 정보 입력 시 필수 항목이 누락되었습니다."),
  TEMPLATE_VARIABLE_INVALID(-3324, "템플릿 변수값이 잘못되었습니다."),
  ITEM_REQUIRED_FIELD_MISSING(-3325, "아이템(item) 정보 입력 시 필수 항목이 누락되었습니다."),
  CAROUSEL_IMAGE_URL_PROTOCOL_REQUIRED(-3326, "이미지 URL은 'http://' 또는 'https://'를 포함해야 합니다."),
  IMAGE_LINK_PROTOCOL_REQUIRED(-3327, "이미지 링크 URL은 'http://' 또는 'https://'를 포함해야 합니다."),
  BUTTON_TYPE_NOT_ALLOWED(-3328, "허용되지 않는 버튼 타입입니다."),
  BF_BUTTON_MUST_BE_FIRST_WITHOUT_CHANNEL_ADD_VERTICAL(-3330, "채널 추가 버튼이 없는 세로 버튼 배열 시, BF 버튼은 첫 번째여야 합니다."),
  BUTTON_NAME_NOT_ALLOWED(-3331, "허용되지 않는 버튼 이름입니다."),
  CAROUSEL_COMMERCE_ITEM_REQUIRED_FIELD_MISSING(-3332, "캐러셀 커머스 아이템 정보 입력 시 필수 항목이 누락되었습니다."),
  CAROUSEL_COMMERCE_FIELD_NOT_ALLOWED(-3333, "캐러셀 커머스 아이템에 허용되지 않는 정보가 포함되어 있습니다."),
  CAROUSEL_ITEM_REQUIRED_FIELD_MISSING(-3334, "캐러셀 일반 아이템 정보 입력 시 필수 항목이 누락되었습니다."),
  CAROUSEL_ITEM_FIELD_NOT_ALLOWED(-3335, "캐러셀 일반 아이템에 허용되지 않는 정보가 포함되어 있습니다."),
  BF_BUTTON_MUST_BE_SECOND_WITH_CHANNEL_ADD_VERTICAL(-3336, "채널 추가 버튼이 있는 세로 버튼 배열 시, BF 버튼은 두 번째여야 합니다."),
  BF_BUTTON_MUST_BE_SECOND_WITHOUT_CHANNEL_ADD_HORIZONTAL(-3337, "채널 추가 버튼이 없는 가로 버튼 배열 시, BF 버튼은 오른쪽(두 번째)이어야 합니다."),
  BF_BUTTON_MUST_BE_FIRST_WITH_CHANNEL_ADD_HORIZONTAL(-3338, "채널 추가 버튼이 있는 가로 버튼 배열 시, BF 버튼은 왼쪽(첫 번째)이어야 합니다."),
  INVALID_UNSUBSCRIBE_NO_FORMAT(-3340, "잘못된 080 수신거부번호"),
  INVALID_AUTH_NO_FORMAT(-3341, "잘못된 080 인증번호"),
  TEMPLATE_PARAM_KEY_CONTAINS_AT(-3347, "템플릿 파라미터 키에 '@' 문자를 사용할 수 없음"),
  AC_BUTTON_NAME_INVALID(-3348, "AC 타입 버튼 이름은 '채널 추가'여야 함"),
  AC_BUTTON_DUPLICATE_IN_CAROUSEL(-3349, "캐러셀 전체에서 AC 버튼은 1개만 사용 가능"),
  INVALID_PARAMETER(-4000, "유효하지 않은 파라미터"),
  SEARCH_RANGE_EXCEEDS_MONTH(-4003, "조회 범위는 한 달 초과"),
  APPKEY_NOT_EXIST(-4004, "존재하지 않는 앱키"),
  APPKEY_DISABLED(-4005, "사용 종료 상태의 앱키"),
  FILE_SIZE_EXCEEDED(-4007, "파일 사이즈 초과"),
  INVALID_FILE_EXTENSION(-4009, "유효하지 않은 파일 확장자"),
  FILE_NOT_FOUND(-4010, "파일을 찾을 수 없음"),
  RECIPIENT_LIST_NOT_FOUND(-4011, "수신자 목록을 찾을 수 없음"),
  RECIPIENT_NO_HEADER_MISSING(-4014, "파일에 recipient_no 헤더가 없음"),
  DATA_NOT_EXIST(-4016, "데이터가 존재하지 않음"),
  FILE_UPLOAD_ERROR(-4018, "파일 업로드 오류"),
  FILE_READ_FAILED(-4020, "파일 읽기 실패"),
  DISABLE_PRODUCT_DELETE_SENDERS_FIRST(-4023, "상품을 비활성화하려면 모든 발신자를 삭제해야 함"),
  INVALID_STATS_SEARCH_PARAM(-4101, "유효하지 않은 통계 조회 파라미터"),
  INVALID_REQUEST_ID_OR_DATE(-4103, "유효하지 않은 요청Id 또는 요청시작일시/요청종료일시"),
  INVALID_RECIPIENT_NO(-5000, "유효하지 않은 수신 번호"),
  INVALID_IMAGE_FILE(-8001, "이미지 파일이 정상적이지 않은 경우"),
  IMAGE_NOT_FOUND(-8002, "이미지를 찾을 수 없는 경우"),
  STORAGE_CONFIG_EMPTY(-8007, "스토리지 설정이 비어있음"),
  PROJECT_ALREADY_SHARED(-8009, "이미 공유된 프로젝트"),
  IMAGE_UPLOAD_FAILED(-8010, "서버 이슈로 이미지 파일 업로드 실패"),
  API_DEPRECATED(-9992, "fade-out된 친구톡 API를 호출했을 경우"),
  REQUIRED_REQUEST_PART_MISSING(-9993, "필수 요청 부분이 누락됨"),
  METHOD_ARGUMENT_TYPE_MISMATCH(-9994, "메서드 인수의 타입이 예상과 다름"),
  CONTENT_TYPE_NOT_JSON(-9996, "Content-type이 application/json가 아닐 경우"),
  SYSTEM_ERROR(-9999, "시스템 오류"),

  // ── NHN Cloud API 카카오톡 채널 ───────────────────────────────────────
  KAKAOTALK_CHANNEL_TOKEN_ERROR(-1008, "플러스친구 토큰 등록 실패"),
  KAKAOTALK_CHANNEL_ALREADY_EXIST(-1013, "이미 존재하는 발신 프로필 그룹"),
  KAKAOTALK_CHANNEL_NOT_ACTIVATED(-1014, "활성화되지 않은 발신 프로필"),
  KAKAOTALK_CHANNEL_IS_BLOCKED(-1027, "발신 프로필이 차단 상태"),
  MESSAGE_TEMPLATE_PARAMETER_LENGTH_ERROR(-1028, "템플릿 변수가 치환될 때 그 차이가 14개 글자를 초과하는 부분이 있는 경우"),

  // ── NHN Cloud API 발신 프로필 그룹 ────────────────────────────────────
  SENDER_PROFILE_GROUP_NOT_EXIST(-1010, "발신 프로필 그룹이 존재하지 않을 경우"),
  SENDER_PROFILE_ALREADY_IN_GROUP(-1018, "발신 프로필이 이미 발신 프로필 그룹에 등록된 경우"),
  SENDER_PROFILE_NOT_IN_GROUP(-1022, "발신 프로필이 발신 프로필 그룹에 등록되지 않은 경우"),
  SENDER_PROFILE_GROUP_MAX_SIZE_EXCEEDED(-1023, "발신 프로필 그룹 내 발신 프로필이 최대 10개가 초과한 경우"),
  SENDER_PROFILE_GROUP_CANNOT_DELETE(-1025, "발신 프로필 그룹 삭제 불가"),
  SENDER_PROFILE_GROUP_MEMBERS_EXCEEDED(-1026, "발신 프로필 그룹의 멤버가 5000개를 초과한 경우"),
  BLACKLIST_CANNOT_JOIN_GROUP(-1029, "발신 프로필이 블랙리스트인 경우 발신 프로필 그룹에 등록 불가"),

  // ── NHN Cloud API 본인인증 ─────────────────────────────────────────────
  SELF_VERIFICATION_REQUIRED(-1030, "본인 인증을 받지 않은 경우"),

  // ── NHN Cloud API 메시지 발송/조회 ────────────────────────────────────
  MESSAGE_NOT_FOUND_BY_REQUEST_ID(-1016, "requestId 혹은 recipientSeq로 메시지를 찾을 수 없는 경우"),
  SENDER_GROUP_CANNOT_SEND(-1024, "발신 프로필이 그룹으로 메시지를 발송할 경우"),
  ALL_RECIPIENTS_SEND_FAILED(-1031, "발송 요청한 전체 수신자가 발송에 실패했을 경우"),
  MESSAGE_BUTTON_IS_INVALID(-2018, "유효하지 않은 버튼 파라미터"),
  MESSAGE_CONTENT_LENGTH_ERROR(-2019, "템플릿 본문 1,300글자 초과로 실패"),
  MESSAGE_IMAGE_IS_MISSING(-2022, "첨부 이미지의 ImageLink 누락"),
  FRIENDTALK_IMAGE_CONTENT_LENGTH_EXCEEDED(-2023, "메시지 본문이 400글자를 초과할 경우(이미지 첨부)"),
  FRIENDTALK_CONTENT_LENGTH_EXCEEDED(-2024, "메시지 본문이 1,300글자를 초과할 경우"),
  PAST_REQUEST_DATE(-2025, "예약 일시가 과거의 일시일 경우"),
  REQUEST_DATE_AFTER_90_DAYS(-2026, "예약 일시가 90일 이후의 일시일 경우(최대 90일까지 가능)"),
  INVALID_REQUEST_DATE_FORMAT(-2027, "날짜 형식이 달라 파싱 오류 발생"),
  INVALID_REQUEST_ID(-2028, "유효하지 않은 요청 ID"),
  NO_MESSAGES_TO_CANCEL(-2029, "요청한 메시지가 없거나, 취소할 수 있는 메시지가 없는 경우"),
  WIDE_IMAGE_CONTENT_LENGTH_EXCEEDED(-2030, "와이드 이미지 발송 시, 최대 본문 길이인 76자를 초과한 경우"),
  WIDE_IMAGE_BUTTONS_COUNT_EXCEEDED(-2031, "와이드 이미지 발송 시, 최대 버튼 개수 2개를 초과한 경우"),
  MESSAGE_TITLE_IS_INVALID(-2032, "템플릿 제목이 50자를 초과한 경우"),
  MESSAGE_ITEM_PARAMETER_IS_INVALID(-2033, "템플릿 아이템 파라미터가 유효하지 않은 경우"),
  MESSAGE_ITEM_HIGHLIGHT_PARAMETER_IS_INVALID(-2034, "템플릿 아이템 하이라이트 파라미터가 유효하지 않은 경우"),
  MESSAGE_HEADER_LENGTH_ERROR(-2035, "템플릿 헤더가 16자를 초과한 경우"),
  MESSAGE_CONTENT_LENGTH_ERROR_WITH_ITEMLIST(-2037, "아이템 리스트 포함 템플릿 등록 시 메시지 본문 글자 수가 700자를 초과한 경우"),
  MASS_MESSAGE_REQUEST_NOT_FOUND(-2500, "대량 발송 요청을 찾을 수 없는 경우"),
  SEND_DEADLINE_EXPIRED(-2501, "요청한 메시지가 없거나, 취소할 수 있는 메시지가 없는 경우(마감 기한 만료)"),
  MESSAGE_INVALID_QUICK_REPLY(-2504, "유효하지 않은 바로연결"),
  MESSAGE_EXCEEDED_MAX_BUTTONS(-2505, "바로연결 포함 발송 시, 최대 버튼 개수 2개를 초과한 경우"),
  ALL_RECIPIENTS_FAILED(-2999, "모든 수신자 발송 요청 실패"),
  BUTTON_OR_QUICK_REPLY_NOT_IN_TEMPLATE(-3033, "버튼 또는 바로연결이 템플릿에 등록되지 않았을 경우"),
  TEMPLATE_RECENTLY_SENT_CANNOT_DELETE(-3034, "삭제할 템플릿이 3일 이내 발송 이력이 있을 경우"),
  ITEM_LIST_TEMPLATE_REQUIRED_FIELDS(-3035, "템플릿 강조 타입을 아이템리스트형(ITEM_LIST)으로 등록 시, 필수 필드 중 최소 하나를 포함해야 함"),
  ITEM_LIST_TEMPLATE_CANNOT_BE_SECURITY(-3036, "템플릿 강조 타입을 아이템리스트형(ITEM_LIST)으로 등록 시, 보안 템플릿으로 등록할 수 없음"),
  ITEM_SUMMARY_WITHOUT_ITEM_LIST(-3039, "templateItem summary은 templateItem list 없이 존재할 수 없음"),
  TEMPLATE_HEADER_MISMATCH(-3042, "templateHeader가 템플릿과 일치하지 않는 경우"),
  TEMPLATE_ITEM_OR_HIGHLIGHT_MISMATCH(-3043, "templateItem 또는 templateItemHighlight이 템플릿과 일치하지 않는 경우"),
  BF_BUTTON_MUST_BE_ON_TOP(-3044, "비즈니스폼(BF) 타입 버튼은 단독 사용 또는 가장 상단 배치해야 하며, 해당 제약에 어긋난 경우"),
  BF_BUTTON_INVALID_NAME_OR_KEY(-3045, "비즈니스폼(BF) 타입의 name이 올바르지 않거나 등록되지 않은 bizFormKey일 경우"),
  TEMPLATE_REPRESENT_LINK_MISMATCH(-3046, "templateRepresentLink이 템플릿과 일치하지 않는 경우"),
  TEMPLATE_PARAM_LENGTH_EXCEEDED(-3048, "템플릿 파라미터는 1300자를 넘을 수 없음"),
  TEMPLATE_PARAM_NOT_MATCHED(-3049, "템플릿 파라미터가 템플릿과 일치하지 않음"),
  TARGETING_NOT_SET(-3298, "타겟팅 정보가 설정되지 않음"),
  COMMERCE_VARIABLE_INVALID_COMBINATION(-3299, "커머스 변수는 지정된 조합으로만 사용해야 함"),
  UNSUBSCRIBE_NUMBER_NOT_FOUND(-3300, "수신거부 처리된 번호를 찾을 수 없음"),
  UNSUBSCRIBED_RECIPIENT_FOUND(-3301, "수신거부한 사용자가 포함되어 있음"),
  IMAGE_PARAMETER_COUNT_MISMATCH(-3344, "이미지 변경 파라미터 개수가 템플릿 이미지 개수와 일치하지 않음"),
  MESSAGES_BEFORE_90_DAYS_NOT_SEARCHABLE(-4017, "90일 이전 메시지는 조회할 수 없음"),
  INVALID_RECIPIENT_NUMBER(-4019, "유효하지 않은 수신자 번호"),
  DATA_EXPORT_FAILED(-4022, "데이터 내보내기 실패"),
  SENDER_MARKETING_CONSENT_NOT_ACTIVE(-4029, "발신 프로필 마케팅 수신 동의가 활성화되지 않은 경우"),
  REQUEST_ID_EMPTY(-4104, "RequestId가 비어있음"),
  INVALID_RESEND_MESSAGE(-4200, "유효하지 않은 대체 발송 메시지"),
  AUTH_GUIDEMENT_MISSING(-8006, "인증 메시지 발송 시, 템플릿 내용에 인증 문구가 없는 경우"),
  CONTENT_HAS_BANNED_WORD(-8008, "메시지 내용에 금칙어가 포함된 경우"),

  // ── NHN Cloud API 템플릿 ──────────────────────────────────────────────
  BUTTON_NAME_REQUIRED(-3000, "웹 링크(WL) 버튼 타입의 템플릿일 경우, linkMo 필수 필드"),
  TEMPLATE_ALREADY_EXIST_NAME_CODE(-3001, "이미 존재하는 템플릿 코드 또는 템플릿명"),
  TEMPLATE_DOES_NOT_EXIST(-3003, "존재하지 않는 템플릿"),
  TEMPLATE_PARAMETER_ERROR(-3004, "템플릿 파라미터 오류"),
  INVALID_TEMPLATE_STATUS(-3005, "템플릿 상태 오류(승인 전 발송 요청 시)"),
  INVALID_BUTTON_URL(-3006, "linkMo/linkPC 는 반드시 http:// 또는 https://를 포함해야 합니다."),
  INVALID_BUTTON_TYPE_USAGE(-3007, "앱링크(AL)는 schemeAndroid, schemeIos, linkMo 중 최소 2개 이상을 입력해야 합니다."),
  QUERY_BUTTON_NO_URL(-3008, "버튼 명에는 치환자 입력이 불가능합니다."),
  BUTTON_NAME_MISSING(-3009, "버튼명이 존재하지 않습니다."),
  TEMPLATE_BODY_MISMATCH(-3010, "등록한 템플릿 본문과 일치하지 않는 경우"),
  TEMPLATE_BUTTON_MISMATCH(-3011, "등록한 템플릿 버튼과 일치하지 않는 경우"),
  TEMPLATE_MODIFICATION_UNAVAILABLE(-3012, "수정할 수 없는 템플릿 상태(승인/반려 상태만 가능)"),
  TEMPLATE_ALREADY_BEING_MODIFIED(-3013, "이미 수정 중인 템플릿이 존재"),
  INVALID_BUTTON_TYPE(-3014, "유효하지 않은 버튼 유형"),
  EMPHASIZED_TEMPLATE_FIELDS_REQUIRED(-3016, "강조 표기형 템플릿은 templateTitle, templateSubtitle 필수 필드"),
  TEMPLATE_SUBTITLE_REPLACEMENT_UNAVAILABLE(-3017, "templateSubtitle 은 치환 변수 사용 불가"),
  EXTRA_INFO_TEMPLATE_REQUIRED(-3018, "부가 정보형 템플릿은 templateExtra 필수 필드"),
  MIXED_PURPOSES_TEMPLATE_REQUIRED(-3020, "복합형 템플릿은 templateExtra 필수 필드"),
  TEMPLATE_EXTRA_REPLACEMENT_UNAVAILABLE(-3021, "templateExtra은 치환 변수 사용 불가"),
  INVALID_CA_BUTTON_TYPE(-3024, "AC 타입 버튼은 채널 추가형 복합형 템플릿만 등록 가능"),
  INVALID_AC_BUTTON_POSITION(-3025, "AC 타입 버튼은 단독 사용 또는 가장 상단 배치해야 하며, 해당 제약에 어긋난 경우"),
  INVALID_AC_BUTTON_NAME(-3026, "AC 타입 버튼의 이름은 \"채널 추가\" 만 등록 가능"),
  TEMPLATE_HIGHLIGHT_NONE_INVALID_FIELDS(-3027, "템플릿 강조 타입 선택 안 함(NONE)으로 등록 시, templateTitle, templateSubtitle 필드를 등록할 수 없음"),
  TEMPLATE_MESSAGE_TYPE_BA_CANNOT_HAVE_EXTRA(-3028, "템플릿 메시지 타입이 기본형(BA)일 경우, templateExtra 필드를 등록할 수 없음"),
  TEMPLATE_MESSAGE_TYPE_AD_CANNOT_HAVE_EXTRA(-3030, "템플릿 메시지 타입이 채널 추가형(AD)일 경우, templateExtra 필드를 등록할 수 없음"),
  TEMPLATE_IMAGE_TYPE_INVALID_IMAGE(-3032, "템플릿 강조 타입이 이미지형(IMAGE)일 경우, templateImageName, templateImageUrl 필드가 필수 값임"),
  TEMPLATE_ITEM_LIST_TITLE_REPLACEMENT_UNAVAILABLE(-3037, "templateItem list의 title은 치환 변수를 가질 수 없음"),
  TEMPLATE_FONT_STYLE_ON_REGISTRATION_ERROR(-3047, "템플릿 등록 시 서체 스타일을 적용하려고 한 경우 (서체 스타일은 발송 시점에 적용 가능합니다.)"),
  AD_MI_TEMPLATE_MUST_HAVE_AC_BUTTON(-3050, "템플릿 메시지 타입(AD/MI)은 AC 타입의 버튼을 가져야 함"),
  TEMPLATE_COMMENT_STATUS_INVALID(-3100, "템플릿 요청/승인 상태의 경우 comment를 추가할 수 없음"),
  BUTTON_OR_QUICK_REPLY_INVALID_FORMAT(-3103, "button 또는 바로연결의 형식이 올바르지 않은 경우(json 형식이 아니거나, escape 처리되지 않은 문자가 포함됨)"),
  MARKETING_AGREEMENT_FILE_UPLOAD_FAILED(-3342, "마케팅 수신동의 증적자료 업로드 실패"),
  MN_TYPE_APPLICATION_FAILED(-3343, "M/N 타입 사용 신청 실패"),
  UNSUBSCRIBE_CONTENT_UPDATE_FAILED(-3345, "080 수신거부정보가 유효하지 않음"),
  TEMPLATE_FILE_SIZE_EXCEEDED_10MB(-4021, "파일 사이즈 초과(10MB)"),
  DORMANT_TEMPLATE_RELEASE_FAILED(-4024, "휴면 템플릿 해제 실패"),
  TEMPLATE_UPLOAD_COUNT_EXCEEDED(-4025, "템플릿 업로드 시, 한번에 업로드 가능한 최대 개수인 20개를 초과한 경우"),
  TEMPLATE_UPLOAD_HEADER_INVALID(-4026, "템플릿 업로드 파일의 헤더가 유효하지 않은 경우"),
  AD_MI_CONVERSION_FAILED_BUTTONS_LENGTH(-4027, "채널 추가형 전환 실패. button 길이 초과"),
  AD_MI_CONVERSION_FAILED_UNAPPROVED_TEMPLATE(-4028, "채널 추가형 전환 실패. 승인되지 않은 템플릿 사용"),
  MAX_VARIABLES_EXCEEDED(-6002, "템플릿 변수 최대 20개 초과"),
  INVALID_VARIABLE_FORMAT(-6003, "템플릿 변수 형식 오류(영문/숫자/특수문자(-,''), 20자 이내)"),

  // ── NHN Cloud API 이미지/금지어 ───────────────────────────────────────
  IMAGE_SEQ_EMPTY(-8000, "이미지 시퀀스(imageSeq)가 없는 경우"),
  IMAGE_DELETE_FAILED(-8003, "이미지 삭제에 실패하는 경우"),
  CREATE_USER_LENGTH_EXCEEDED(-8004, "createUser 필드 최대 글자인 100자를 초과한 경우"),
  PROJECT_NO_PLUS_FRIENDS(-8005, "이미지 업로드 시 프로젝트에 등록된 플러스 친구가 없는 경우"),
  INVALID_IMAGE_TYPE(-8011, "존재하지 않는 이미지 유형"),
  BANNED_WORD_NOT_EXIST(-8012, "금칙어가 존재하지 않음"),
  BANNED_WORD_ALREADY_EXIST(-8013, "금칙어가 이미 존재함"),

  // ── NHN Cloud API 공통 기타 ───────────────────────────────────────────
  VENDOR_API_FAILED(-7000, "벤더 요청 API 실패"),
  API_VERSION_DEPRECATED(-9995, "유효하지 않는 API 버전"),
  INVALID_API_REQUEST(-9997, "적절하지 않은 요청으로 인한 실패"),
  NON_EXISTENT_API(-9998, "존재하지 않는 API"),

  // ── NHN Cloud API 친구톡 호환 발송 ────────────────────────────────────
  FRIENDTALK_WIDE_ITEM_NO_TITLE(-3200, "와이드 아이템 리스트에 이름이 없음"),
  FRIENDTALK_WIDE_ITEM_NO_IMAGE(-3201, "와이드 아이템 리스트에 이미지가 없음"),
  FRIENDTALK_WIDE_ITEM_NO_LINK_MO(-3202, "와이드 아이템 리스트에 linkMo가 없음"),
  FRIENDTALK_WIDE_ITEM_COUNT_INVALID(-3203, "와이드 아이템 리스트는 3~4개의 리스트와 헤더가 필요함"),
  FRIENDTALK_CAROUSEL_NO_HEADER(-3204, "캐러셀에 헤더가 없음"),
  FRIENDTALK_CAROUSEL_NO_MESSAGE(-3205, "캐러셀에 메시지가 없음"),
  FRIENDTALK_CAROUSEL_NO_ATTACHMENT(-3206, "캐러셀에 첨부파일이 없음"),
  FRIENDTALK_CAROUSEL_NO_IMAGE(-3207, "캐러셀에 이미지가 없음"),
  FRIENDTALK_CAROUSEL_LIST_COUNT_INVALID(-3208, "캐러셀은 2~10개 리스트 필요"),
  FRIENDTALK_CAROUSEL_TAIL_NO_LINK_MO(-3209, "캐러셀 꼬리에 linkMo가 없음"),
  FRIENDTALK_COUPON_NO_TITLE_OR_DESCRIPTION(-3210, "쿠폰은 제목과 설명이 필요함"),
  FRIENDTALK_COUPON_DESCRIPTION_LENGTH_EXCEEDED(-3211, "친구톡 텍스트/이미지 타입 메시지의 쿠폰 설명은 12자 초과 불가, FW/FL 타입은 18자 초과 불가"),
  FRIENDTALK_COUPON_TITLE_INVALID(-3212, "쿠폰 제목 내용이 유효하지 않음"),
  FRIENDTALK_COUPON_NO_MOBILE_LINK(-3213, "쿠폰은 모바일 링크 또는 채널 타입 ios/android 링크가 필요함"),
  FRIENDTALK_WIDE_ITEM_CAROUSEL_AD_TYPE_ONLY(-3215, "와이드 아이템 리스트와 캐러셀은 광고 타입에만 사용 가능"),
  FRIENDTALK_WIDE_ITEM_TITLE_LENGTH_EXCEEDED(-3216, "와이드 아이템 리스트의 첫 번째 아이템 제목은 25자 초과 불가, 2~4번째 아이템 제목은 30자 초과 불가"),
  FRIENDTALK_BUTTON_SIZE_INVALID(-3217, "친구톡 텍스트/이미지 타입은 버튼 5개 초과 불가, 쿠폰 포함 시 4개까지 가능, 와이드 이미지/와이드 아이템 리스트는 2개 초과 불가, 프리미엄 비디오 타입은 1개 초과 불가, 커머스 타입은 1~2개 버튼까지 가능"),
  FRIENDTALK_VIDEO_URL_INVALID(-3218, "친구톡 videoUrl이 유효하지 않음"),
  FRIENDTALK_VIDEO_CONTENT_LENGTH_EXCEEDED(-3219, "친구톡 내용이 최대 길이를 초과함. 프리미엄 비디오 타입 내용의 최대 길이는 76자임"),
  FRIENDTALK_VIDEO_HEADER_LENGTH_EXCEEDED(-3220, "친구톡 헤더가 최대 길이를 초과함. 프리미엄 비디오 타입 헤더의 최대 길이는 20자임"),
  FRIENDTALK_CAROUSEL_FEED_CANNOT_HAVE_HEAD(-3221, "캐러셀 피드 타입은 캐러셀 인트로 사용 불가"),
  FRIENDTALK_CAROUSEL_FEED_CANNOT_HAVE_ADDITIONAL_CONTENT(-3222, "캐러셀 피드 타입은 부가 정보 필드 사용 불가"),
  FRIENDTALK_CAROUSEL_FEED_CANNOT_HAVE_COMMERCE(-3223, "캐러셀 피드 타입은 커머스 사용 불가"),
  FRIENDTALK_CAROUSEL_COMMERCE_CANNOT_HAVE_HEADER_MESSAGE(-3224, "캐러셀 커머스 타입은 헤더와 메시지 필드 사용 불가"),
  FRIENDTALK_CAROUSEL_BUTTON_SIZE_INVALID(-3225, "캐러셀 버튼이 유효하지 않음. 캐러셀 피드 타입은 2개 버튼 초과 불가, 캐러셀 커머스 타입은 1~2개 버튼 필요"),
  FRIENDTALK_COMMERCE_DISCOUNT_PRICE_REQUIRES_RATE_OR_FIXED(-3226, "커머스에 discountPrice 필드가 있으면 discountRate 또는 discountFixed 필드 필요"),

  // ── Kakao API 결과 코드: 인증/프로필/채널 ────────────────────────────
  KAKAO_SUCCESS(1000, "성공"),
  KAKAO_REQUEST_BODY_NOT_JSON(1001, "Request Body가 JSON 형식이 아님"),
  KAKAO_HUB_PARTNER_KEY_INVALID(1002, "허브 파트너 키가 유효하지 않음"),
  KAKAO_SENDER_PROFILE_KEY_INVALID(1003, "발신 프로필 키가 유효하지 않음"),
  KAKAO_REQUEST_BODY_NAME_NOT_FOUND(1004, "Request Body(JSON)에서 name을 찾을 수 없음"),
  KAKAO_SENDER_PROFILE_DELETED(1006, "삭제된 발신 프로필"),
  KAKAO_SENDER_PROFILE_BLOCKED(1007, "차단 상태의 발신 프로필"),
  KAKAO_CONTRACT_INFO_NOT_FOUND(1011, "계약 정보를 찾을 수 없음"),
  KAKAO_INVALID_USER_KEY_FORMAT(1012, "잘못된 형식의 사용자키 요청"),
  KAKAO_INVALID_APP_CONNECTION(1013, "유효하지 않은 앱 연결"),
  KAKAO_INVALID_BUSINESS_REGISTRATION_NUMBER(1014, "유효하지 않은 사업자등록번호"),
  KAKAO_INVALID_APP_USER_ID(1015, "유효하지 않은 app user id 요청"),
  KAKAO_BUSINESS_REGISTRATION_NUMBER_MISMATCH(1016, "사업자등록번호 불일치"),
  KAKAO_PHONE_OR_APP_USER_ID_INVALID(1020, "전화번호 또는 app user id가 유효하지 않거나 미입력"),
  KAKAO_CHANNEL_BLOCKED(1021, "차단 상태의 카카오톡 채널"),
  KAKAO_CHANNEL_CLOSED(1022, "닫힘 상태의 카카오톡 채널"),
  KAKAO_CHANNEL_DELETED(1023, "삭제된 카카오톡 채널"),
  KAKAO_CHANNEL_PENDING_DELETION(1024, "삭제 대기 상태의 카카오톡 채널"),
  KAKAO_CHANNEL_SANCTIONED_OPTION_UNAVAILABLE(1025, "채널 제재 상태로 인해 옵션을 사용할 수 없음"),
  KAKAO_CHANNEL_MESSAGE_SANCTIONED(1027, "채널 메시지 제재 상태로 인한 메시지 전송 실패"),
  KAKAO_TARGETING_UNAVAILABLE(1028, "해당 타겟팅 옵션 미지원"),
  KAKAO_INVALID_PARAMETER(1030, "잘못된 파라미터 요청"),
  KAKAO_MESSAGE_TYPE_CHAT_BUBBLE_TYPE_MISMATCH(1033, "템플릿 메시지 타입과 chat_bubble_type 파라미터 불일치"),

  // ── Kakao API 결과 코드: 메시지 전송 ─────────────────────────────────
  KAKAO_MESSAGE_SEND_FAILED_UNEXPECTED(2001, "메시지 전송 불가(예기치 않은 오류 발생)"),
  KAKAO_MESSAGE_SEND_FAILED_TEST_SERVER(2003, "메시지 전송 실패(테스트 서버에서 카카오톡 채널 미추가)"),
  KAKAO_IMAGE_INFO_READ_FAILED(2005, "카카오 내부 시스템 오류로 이미지 정보 읽기 실패"),
  KAKAO_UNEXPECTED_ERROR(3000, "예기치 않은 오류 발생"),
  KAKAO_MESSAGE_SENT_BUT_UNCONFIRMED(3005, "메시지 발송 후 수신 확인 불가(성공 불확실)"),
  KAKAO_MESSAGE_SEND_FAILED_INTERNAL(3006, "내부 시스템 오류로 메시지 전송 실패"),
  KAKAO_PHONE_NUMBER_ERROR(3008, "전화번호 오류"),
  KAKAO_UNEXPECTED_ERROR_3010(3010, "예기치 않은 오류 발생"),
  KAKAO_MESSAGE_NOT_EXIST(3011, "메시지가 존재하지 않음"),
  KAKAO_COMMUNICATION_FAILED(3012, "카카오 통신 실패"),
  KAKAO_MESSAGE_EMPTY(3013, "메시지가 비어 있음"),
  KAKAO_MESSAGE_LENGTH_LIMIT_ERROR(3014, "메시지 길이 제한 오류"),
  KAKAO_TEMPLATE_NOT_FOUND(3015, "템플릿을 찾을 수 없음"),
  KAKAO_MESSAGE_CONTENT_TEMPLATE_MISMATCH(3016, "메시지 내용이 템플릿과 일치하지 않음"),
  KAKAO_MESSAGE_CANNOT_SEND(3018, "메시지를 전송할 수 없음"),
  KAKAO_MESSAGE_CANNOT_SEND_NOT_KAKAO_USER(3019, "메시지를 발송할 수 없음 - 카카오톡 유저가 아님"),
  KAKAO_MESSAGE_CANNOT_SEND_NOTIFICATION_BLOCKED(3020, "메시지를 발송할 수 없음 - 알림톡 수신 차단"),
  KAKAO_MESSAGE_CANNOT_SEND_VERSION_NOT_SUPPORTED(3021, "메시지를 발송할 수 없음 - 카카오톡 최소 버전 미지원"),
  KAKAO_MESSAGE_SEND_TIME_NOT_ALLOWED(3022, "발송 가능한 시간이 아님(친구톡: 08시~20시 50분)"),
  KAKAO_MESSAGE_SYNTAX_ERROR(3023, "메시지 문법 오류(JSON 형식 오류)"),
  KAKAO_MESSAGE_IMAGE_CANNOT_SEND(3024, "메시지에 포함된 이미지를 전송할 수 없음"),
  KAKAO_VARIABLE_LENGTH_EXCEEDED(3025, "변수 글자 수 제한 초과"),
  KAKAO_CONSULTATION_BOT_BUTTON_LENGTH_EXCEEDED(3026, "상담/봇 전환 버튼 extra, event 글자수 제한 초과"),
  KAKAO_MESSAGE_BUTTON_TEMPLATE_MISMATCH(3027, "메시지 버튼/바로연결이 템플릿과 일치하지 않음"),
  KAKAO_MESSAGE_EMPHASIS_TITLE_LENGTH_EXCEEDED(3029, "메시지 강조 표기 타이틀 길이 제한 초과(50자)"),
  KAKAO_MESSAGE_TYPE_TEMPLATE_EMPHASIS_TYPE_MISMATCH(3030, "메시지 타입과 템플릿 강조 타입이 일치하지 않음"),
  KAKAO_HEADER_TEMPLATE_MISMATCH(3031, "헤더가 템플릿과 일치하지 않음"),
  KAKAO_HEADER_LENGTH_EXCEEDED(3032, "헤더 길이 제한 초과(16자)"),
  KAKAO_ITEM_HIGHLIGHT_TEMPLATE_MISMATCH(3033, "아이템 하이라이트가 템플릿과 일치하지 않음"),
  KAKAO_ITEM_HIGHLIGHT_TITLE_LENGTH_EXCEEDED(3034, "아이템 하이라이트 타이틀 길이 제한 초과"),
  KAKAO_ITEM_HIGHLIGHT_DESCRIPTION_LENGTH_EXCEEDED(3035, "아이템 하이라이트 디스크립션 길이 제한 초과"),
  KAKAO_ITEM_LIST_TEMPLATE_MISMATCH(3036, "아이템 리스트가 템플릿과 일치하지 않음"),
  KAKAO_ITEM_DESCRIPTION_LENGTH_EXCEEDED(3037, "아이템 리스트 디스크립션 길이 제한 초과(23자)"),
  KAKAO_ITEM_SUMMARY_TEMPLATE_MISMATCH(3038, "아이템 요약정보가 템플릿과 일치하지 않음"),
  KAKAO_ITEM_SUMMARY_DESCRIPTION_LENGTH_EXCEEDED(3039, "아이템 요약정보 디스크립션 길이 제한 초과(14자)"),
  KAKAO_ITEM_SUMMARY_DESCRIPTION_INVALID_CHAR(3040, "아이템 요약정보 디스크립션에 허용되지 않은 문자 포함"),
  KAKAO_WIDE_ITEM_LIST_COUNT_MISMATCH(3041, "와이드 아이템 리스트 갯수 최소/최대 불일치"),
  KAKAO_REPRESENTATIVE_LINK_TEMPLATE_MISMATCH(3042, "대표링크가 템플릿과 일치하지 않음"),
  KAKAO_IMAGE_VARIABLE_COUNT_MISMATCH(3043, "이미지 변수 개수 템플릿 불일치"),
  KAKAO_COUPON_VARIABLE_TEMPLATE_MISMATCH(3044, "쿠폰 변수 템플릿 불일치"),
  KAKAO_COMMERCE_INFO_VARIABLE_TEMPLATE_MISMATCH(3045, "커머스 정보 변수 템플릿 불일치"),
  KAKAO_EXTRA_INFO_MAX_LENGTH_ERROR(3046, "부가 정보 최대 길이 제한 오류"),
  KAKAO_COMMERCE_PRODUCT_NAME_MAX_LENGTH_ERROR(3047, "커머스 정보 상품명 최대 길이 제한 오류"),
  KAKAO_INVALID_GROUP_TAG_KEY(3048, "유효하지 않은 그룹 태그 키 입력"),
  KAKAO_UNSUBSCRIBE_N_TYPE_NOT_SUPPORTED(3050, "수신동의거부 스펙(N타입) 미지원"),
  KAKAO_CAROUSEL_ITEM_COUNT_MISMATCH(3051, "캐러셀 아이템 리스트 갯수 최소/최대 불일치"),
  KAKAO_CAROUSEL_ITEM_MESSAGE_LENGTH_EXCEEDED(3052, "캐러셀 아이템 메시지 길이 초과"),
  KAKAO_CAROUSEL_TEMPLATE_MISMATCH(3053, "캐러셀 템플릿 불일치"),
  KAKAO_CAROUSEL_BUTTON_TEMPLATE_MISMATCH(3054, "캐러셀 버튼 템플릿 불일치"),
  KAKAO_CAROUSEL_COUPON_TEMPLATE_MISMATCH(3055, "캐러셀 쿠폰 템플릿 불일치"),
  KAKAO_WIDE_ITEM_LIST_TITLE_LENGTH_ERROR(3056, "와이드 아이템 리스트 타이틀 길이 제한 오류"),
  KAKAO_CAROUSEL_COMMERCE_TEMPLATE_MISMATCH(3057, "캐러셀 커머스 템플릿 불일치"),
  KAKAO_CAROUSEL_HEADER_LENGTH_ERROR(3058, "캐러셀 헤더 길이 제한 오류"),

  // ── Kakao API 결과 코드: 메시지 조회/요청 ────────────────────────────
  KAKAO_MESSAGE_RESULT_NOT_FOUND(4000, "메시지 전송 결과를 찾을 수 없음"),
  KAKAO_UNKNOWN_MESSAGE_STATUS(4001, "알 수 없는 메시지 상태"),
  KAKAO_REQUEST_ID_ERROR(4100, "requestId 오류"),
  KAKAO_REQUEST_DATE_ERROR(4101, "요청 날짜 오류"),
  KAKAO_TEMPLATE_REQUEST_ERROR(4102, "Template 요청 오류"),
  KAKAO_HUB_PARTNER_NOT_FOUND(4103, "유효한 허브파트너를 찾을 수 없음"),
  KAKAO_SENDER_PROFILE_NOT_FOUND(4104, "유효한 발신 프로필을 찾을 수 없음"),
  KAKAO_INVALID_CHAT_BUBBLE_OR_MESSAGE_TYPE(4110, "유효하지 않은 챗버블 타입 또는 메시지 타입 요청"),
  KAKAO_MESSAGE_REQUEST_PAYLOAD_ERROR(4120, "메시지 요청 페이로드 생성 오류"),
  KAKAO_MESSAGE_SEND_TARGET_ERROR(4121, "메시지 발송 대상 오류"),
  KAKAO_MESSAGE_RESULT_QUERY_ERROR(4122, "메시지 결과 조회 오류"),
  KAKAO_REQUEST_ID_PATTERN_ERROR(4130, "requestId 패턴 오류"),
  KAKAO_DUPLICATE_REQUEST_ID(4131, "중복 requestId"),
  KAKAO_TEMPLATE_VARIABLE_MISMATCH(4132, "템플릿 변수 불일치"),
  KAKAO_TEMPLATE_STOPPED(4133, "중단된 템플릿"),
  KAKAO_TEMPLATE_CHANGED(4134, "변경된 템플릿"),
  KAKAO_MESSAGE_REQUEST_FAILED_4137(4137, "메시지 요청 실패"),
  KAKAO_BRAND_MESSAGE_COUNT_LIMIT(4138, "브랜드 메시지 개수 제한"),
  KAKAO_MESSAGE_REQUEST_FAILED_4139(4139, "메시지 요청 실패"),
  KAKAO_MESSAGE_REQUEST_FAILED_4140(4140, "메시지 요청 실패"),
  KAKAO_MESSAGE_REQUEST_FAILED_4141(4141, "메시지 요청 실패"),
  KAKAO_MESSAGE_REQUEST_FAILED_4142(4142, "메시지 요청 실패"),
  KAKAO_REQUEST_EXPIRED(4143, "만료된 요청"),
  KAKAO_BODY_LENGTH_EXCEEDED(4144, "본문 길이 제한(30KB) 초과"),
  KAKAO_MAX_SEND_COUNT_EXCEEDED(4156, "최대 발송수 초과"),
  KAKAO_MESSAGE_PROCESSING(4161, "처리중인 메시지"),

  // ── Kakao API 결과 코드: 시스템 오류 ─────────────────────────────────
  KAKAO_SYSTEM_ERROR_SERVICE_NOT_AVAILABLE(9998, "시스템 오류로 담당자 확인 중(현재 서비스 제공 중이 아님)"),
  UNKNOWN_ERROR(9999, "시스템 오류로 담당자 확인 중(알 수 없는 오류 발생)");


  private final Integer resultCode;
  private final String resultMessage;
  private static final Map<Integer, NhnCloudKakaotalkErrorType> ERROR_CODE_MAP = new HashMap<>();

  static {
    for (NhnCloudKakaotalkErrorType errorType : NhnCloudKakaotalkErrorType.values()) {
      ERROR_CODE_MAP.put(errorType.getResultCode(), errorType);
    }
  }

  NhnCloudKakaotalkErrorType(final int resultCode, @NonNull final String resultMessage) {
    this.resultCode = resultCode;
    this.resultMessage = resultMessage;
  }

  public ErrorType convertToErrorType() {
    return switch (this) {
      case KAKAOTALK_CHANNEL_TOKEN_ERROR -> ErrorType.KAKAOTALK_CHANNEL_TOKEN_ERROR;
      case KAKAOTALK_CHANNEL_ALREADY_EXIST -> ErrorType.KAKAOTALK_CHANNEL_ALREADY_EXIST;
      case KAKAOTALK_CHANNEL_NOT_ACTIVATED -> ErrorType.KAKAOTALK_CHANNEL_NOT_ACTIVATED;
      case KAKAOTALK_CHANNEL_IS_BLOCKED -> ErrorType.KAKAOTALK_CHANNEL_IS_BLOCKED;
      case MESSAGE_TEMPLATE_PARAMETER_LENGTH_ERROR -> ErrorType.KAKAOTALK_MESSAGE_TEMPLATE_PARAMETER_LENGTH_ERROR;
      case MESSAGE_BUTTON_IS_INVALID -> ErrorType.KAKAOTALK_MESSAGE_BUTTON_IS_INVALID;
      case MESSAGE_CONTENT_LENGTH_ERROR -> ErrorType.KAKAOTALK_MESSAGE_CONTENT_LENGTH_ERROR;
      case MESSAGE_IMAGE_IS_MISSING -> ErrorType.KAKAOTALK_MESSAGE_IMAGE_IS_MISSING;
      case MESSAGE_TITLE_IS_INVALID -> ErrorType.KAKAOTALK_MESSAGE_TITLE_IS_INVALID;
      case MESSAGE_ITEM_PARAMETER_IS_INVALID -> ErrorType.KAKAOTALK_MESSAGE_ITEM_PARAMETER_IS_INVALID;
      case MESSAGE_ITEM_HIGHLIGHT_PARAMETER_IS_INVALID -> ErrorType.KAKAOTALK_MESSAGE_ITEM_HIGHLIGHT_PARAMETER_IS_INVALID;
      case MESSAGE_HEADER_LENGTH_ERROR -> ErrorType.KAKAOTALK_MESSAGE_HEADER_LENGTH_ERROR;
      case MESSAGE_CONTENT_LENGTH_ERROR_WITH_ITEMLIST -> ErrorType.KAKAOTALK_MESSAGE_CONTENT_LENGTH_ERROR_WITH_ITEMLIST;
      case MESSAGE_INVALID_QUICK_REPLY -> ErrorType.KAKAOTALK_MESSAGE_INVALID_QUICK_REPLY;
      case MESSAGE_EXCEEDED_MAX_BUTTONS -> ErrorType.KAKAOTALK_MESSAGE_EXCEEDED_MAX_BUTTONS;
      case ALL_RECIPIENTS_FAILED -> ErrorType.KAKAOTALK_MESSAGE_ALL_RECIPIENTS_FAILED;
      case BUTTON_NAME_REQUIRED -> ErrorType.KAKAOTALK_TEMPLATE_BUTTON_NAME_REQUIRED;
      case TEMPLATE_ALREADY_EXIST_NAME_CODE -> ErrorType.KAKAOTALK_TEMPLATE_ALREADY_EXIST_NAME_CODE;
      case TEMPLATE_DOES_NOT_EXIST -> ErrorType.KAKAOTALK_TEMPLATE_DOES_NOT_EXIST;
      case TEMPLATE_PARAMETER_ERROR -> ErrorType.KAKAOTALK_TEMPLATE_PARAMETER_ERROR;
      case INVALID_TEMPLATE_STATUS -> ErrorType.KAKAOTALK_TEMPLATE_INVALID_TEMPLATE_STATUS;
      case INVALID_BUTTON_URL -> ErrorType.KAKAOTALK_TEMPLATE_INVALID_BUTTON_URL;
      case INVALID_BUTTON_TYPE_USAGE -> ErrorType.KAKAOTALK_TEMPLATE_INVALID_BUTTON_TYPE_USAGE;
      case QUERY_BUTTON_NO_URL -> ErrorType.KAKAOTALK_TEMPLATE_QUERY_BUTTON_NO_URL;
      case BUTTON_NAME_MISSING -> ErrorType.KAKAOTALK_TEMPLATE_BUTTON_NAME_MISSING;
      case TEMPLATE_BODY_MISMATCH -> ErrorType.KAKAOTALK_TEMPLATE_BODY_MISMATCH;
      case TEMPLATE_BUTTON_MISMATCH -> ErrorType.KAKAOTALK_TEMPLATE_BUTTON_MISMATCH;
      case TEMPLATE_MODIFICATION_UNAVAILABLE -> ErrorType.KAKAOTALK_TEMPLATE_MODIFICATION_UNAVAILABLE;
      case INVALID_BUTTON_TYPE -> ErrorType.KAKAOTALK_TEMPLATE_INVALID_BUTTON_TYPE;
      case EMPHASIZED_TEMPLATE_FIELDS_REQUIRED -> ErrorType.KAKAOTALK_TEMPLATE_EMPHASIZED_TEMPLATE_FIELDS_REQUIRED;
      case TEMPLATE_SUBTITLE_REPLACEMENT_UNAVAILABLE -> ErrorType.KAKAOTALK_TEMPLATE_SUBTITLE_REPLACEMENT_UNAVAILABLE;
      case EXTRA_INFO_TEMPLATE_REQUIRED -> ErrorType.KAKAOTALK_TEMPLATE_EXTRA_INFO_TEMPLATE_REQUIRED;
      case MIXED_PURPOSES_TEMPLATE_REQUIRED -> ErrorType.KAKAOTALK_TEMPLATE_MIXED_PURPOSES_TEMPLATE_REQUIRED;
      case TEMPLATE_EXTRA_REPLACEMENT_UNAVAILABLE -> ErrorType.KAKAOTALK_TEMPLATE_EXTRA_REPLACEMENT_UNAVAILABLE;
      case INVALID_CA_BUTTON_TYPE -> ErrorType.KAKAOTALK_TEMPLATE_INVALID_CA_BUTTON_TYPE;
      case INVALID_AC_BUTTON_POSITION -> ErrorType.KAKAOTALK_TEMPLATE_INVALID_AC_BUTTON_POSITION;
      case INVALID_AC_BUTTON_NAME -> ErrorType.KAKAOTALK_TEMPLATE_INVALID_AC_BUTTON_NAME;
      case TEMPLATE_HIGHLIGHT_NONE_INVALID_FIELDS -> ErrorType.KAKAOTALK_TEMPLATE_HIGHLIGHT_NONE_INVALID_FIELDS;
      case MAX_VARIABLES_EXCEEDED -> ErrorType.KAKAOTALK_TEMPLATE_MAX_VARIABLES_EXCEEDED;
      case INVALID_VARIABLE_FORMAT -> ErrorType.KAKAOTALK_TEMPLATE_INVALID_VARIABLE_FORMAT;
      case VENDOR_API_FAILED -> ErrorType.KAKAOTALK_COMMON_VENDOR_API_FAILED;
      case INVALID_API_REQUEST -> ErrorType.KAKAOTALK_COMMON_INVALID_API_REQUEST;
      case NON_EXISTENT_API -> ErrorType.KAKAOTALK_COMMON_NON_EXISTENT_API;
      case TEMPLATE_IMAGE_TYPE_INVALID_IMAGE -> ErrorType.KAKAOTALK_TEMPLATE_IMAGE_TYPE_INVALID_IMAGE;
      default -> ErrorType.NHNCLOUD_CLIENT_RESPONSE_FORMAT_ERROR;
    };
  }

  public static NhnCloudKakaotalkErrorType getErrorType(Integer resultCode) {
    NhnCloudKakaotalkErrorType nhnCloudKakaotalkErrorType = ERROR_CODE_MAP.get(resultCode);

    return nhnCloudKakaotalkErrorType != null ? nhnCloudKakaotalkErrorType : UNKNOWN_ERROR;
  }

  public boolean isNhnMessageRequired() {
    return this == UNKNOWN_ERROR || this == VENDOR_API_FAILED || this == INVALID_PARAM;
  }

}