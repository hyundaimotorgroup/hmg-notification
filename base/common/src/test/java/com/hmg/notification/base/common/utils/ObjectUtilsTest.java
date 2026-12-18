package com.hmg.notification.base.common.utils;

import com.hmg.notification.base.common.dto.kakaotalk.template.TemplateRepresentLink;
import java.util.stream.Stream;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class ObjectUtilsTest {

  @ParameterizedTest
  @MethodSource("templateRepresentLinks")
  void isNullOrEmpty(boolean result, TemplateRepresentLink templateRepresentLink) {
    Assertions.assertEquals(result, ObjectUtils.isAllFieldsNull(templateRepresentLink));
  }

  private static Stream<Arguments> templateRepresentLinks() {
    return Stream.of(
        Arguments.of(true, null),
        Arguments.of(true, new TemplateRepresentLink(null, null, null, null)),
        Arguments.of(false, new TemplateRepresentLink("https://www.naver.com", null, null, null))
    );
  }
}