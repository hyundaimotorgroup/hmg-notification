package com.hmg.notification.base.common.utils;

import com.hmg.notification.base.common.error.CommonNotificationException;
import com.hmg.notification.base.common.error.ErrorType;
import java.util.stream.Stream;
import org.apache.commons.lang3.tuple.Pair;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class PhoneUtilsTest {

  @ParameterizedTest
  @MethodSource("streamInternationalPhoneNumbers")
  void test_convertInternationalPhoneNumber(String phoneNumber, Integer countryCode, String e164PhoneNumber) {
    Pair<Integer, String> result = PhoneUtils.formatToE164(phoneNumber);

    Assertions.assertEquals(countryCode, result.getLeft());
    Assertions.assertEquals(e164PhoneNumber, result.getRight());
  }

  @ParameterizedTest
  @MethodSource("streamWrongPhoneNumbers")
  void test_convertInternationalPhoneNumber_wrong(String phoneNumber) {
    CommonNotificationException exception = Assertions.assertThrows(CommonNotificationException.class, () -> PhoneUtils.formatToE164(phoneNumber));

    Assertions.assertEquals(ErrorType.INVALID_RECEIVER_NUMBER_FORMAT_ERROR, exception.getErrorType());
  }

  @ParameterizedTest
  @MethodSource("streamKoreanPhoneNumbers")
  void test_isKoreanNumber(Boolean isKorean, String phoneNumber) {
    Assertions.assertEquals(isKorean, PhoneUtils.isKoreanNumber(phoneNumber));
  }

  static Stream<Arguments> streamInternationalPhoneNumbers() {
    return Stream.of(
        Arguments.of("01012345678", 82, "+821012345678"),     // KOREA
        Arguments.of("010-1234-5678", 82, "+821012345678"),
        Arguments.of("8201012345678", 82, "+821012345678"),
        Arguments.of("+821012345678", 82, "+821012345678"),
        Arguments.of("14155552671", 1, "+14155552671"),       // USA
        Arguments.of("+14155552671", 1, "+14155552671"),      // USA
        Arguments.of("4915510989964", 49, "+4915510989964"),  // Germany
        Arguments.of("33752731534", 33, "+33752731534")       // France
    );
  }

  static Stream<Arguments> streamWrongPhoneNumbers() {
    return Stream.of(
        Arguments.of("01012345678abc"),   // with alphabet
        Arguments.of("010123456786"),     // invalid length
        Arguments.of("999099634116")      // invalid countryCode
    );
  }

  static Stream<Arguments> streamKoreanPhoneNumbers() {
    return Stream.of(
        Arguments.of(true, "01012345678"),
        Arguments.of(true, "821012345678"),
        Arguments.of(true, "+821012345678"),
        Arguments.of(false, "14155552671"),
        Arguments.of(false, "+14155552671")
    );
  }
}