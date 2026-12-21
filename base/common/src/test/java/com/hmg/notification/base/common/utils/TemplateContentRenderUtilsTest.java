package com.hmg.notification.base.common.utils;

import com.hmg.notification.base.common.dto.rcs.enumerate.RcsContentType;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent.RcsCardContent;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent.RcsSuggestion;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class TemplateContentRenderUtilsTest {

  @ParameterizedTest
  @MethodSource("streamTextRenderCases")
  void test_render_text(String template, Map<String, String> parameters, String expected) {
    var content = RcsContent.builder()
        .type(RcsContentType.TEXT.name())
        .text(template)
        .build();

    var result = TemplateContentRenderUtils.render(content, parameters, RcsContent.class);

    Assertions.assertEquals(expected, result.text());
  }

  @ParameterizedTest
  @MethodSource("streamCardContentRenderCases")
  void test_render_cardContent(String titleTemplate, String descTemplate, Map<String, String> parameters,
      String expectedTitle, String expectedDesc) {
    var content = RcsContent.builder()
        .type(RcsContentType.TEXT.name())
        .content(new RcsCardContent(titleTemplate, descTemplate, null, null))
        .build();

    var result = TemplateContentRenderUtils.render(content, parameters, RcsContent.class);

    Assertions.assertEquals(expectedTitle, result.content().title());
    Assertions.assertEquals(expectedDesc, result.content().description());
  }

  @ParameterizedTest
  @MethodSource("streamSuggestionRenderCases")
  void test_render_suggestion(String textTemplate, String urlTemplate, Map<String, String> parameters,
      String expectedText, String expectedUrl) {
    var suggestion = new RcsSuggestion(null, textTemplate, null, urlTemplate,
        null, null, null, null, null, null, null, null, null, null);
    var content = RcsContent.builder()
        .type(RcsContentType.TEXT.name())
        .suggestions(List.of(suggestion))
        .build();

    var result = TemplateContentRenderUtils.render(content, parameters, RcsContent.class);

    var rendered = result.suggestions().get(0);
    Assertions.assertEquals(expectedText, rendered.text());
    Assertions.assertEquals(expectedUrl, rendered.url());
  }

  @Test
  void test_render_returns_same_instance_when_parameters_null() {
    var content = RcsContent.builder().type(RcsContentType.TEXT.name()).text("{{name}}").build();

    Assertions.assertSame(content, TemplateContentRenderUtils.render(content, null, RcsContent.class));
  }

  @Test
  void test_render_returns_same_instance_when_parameters_empty() {
    var content = RcsContent.builder().type(RcsContentType.TEXT.name()).text("{{name}}").build();

    Assertions.assertSame(content, TemplateContentRenderUtils.render(content, Map.of(), RcsContent.class));
  }

  @Test
  void test_render_skips_null_value() {
    Map<String, String> parameters = new HashMap<>();
    parameters.put("name", null);
    parameters.put("amount", "5000");

    var content = RcsContent.builder().type(RcsContentType.TEXT.name()).text("{{name}} {{amount}}원").build();

    var result = TemplateContentRenderUtils.render(content, parameters, RcsContent.class);

    Assertions.assertEquals("{{name}} 5000원", result.text());
  }

  static Stream<Arguments> streamTextRenderCases() {
    return Stream.of(
        Arguments.of("{{name}}", Map.of("name", "홍길동"), "홍길동"),
        Arguments.of("{{name}}님 {{amount}}원", Map.of("name", "홍길동", "amount", "10000"), "홍길동님 10000원"),
        Arguments.of("{{value}}", Map.of("value", "say \"hello\""), "say \"hello\""),
        Arguments.of("{{name}}", Map.of("other", "값"), "{{name}}")
    );
  }

  static Stream<Arguments> streamCardContentRenderCases() {
    return Stream.of(
        Arguments.of("{{title}}", "{{desc}}", Map.of("title", "제목", "desc", "설명"), "제목", "설명"),
        Arguments.of("고정제목", "{{desc}}", Map.of("desc", "내용"), "고정제목", "내용")
    );
  }

  static Stream<Arguments> streamSuggestionRenderCases() {
    return Stream.of(
        Arguments.of("{{action}}", "{{url}}", Map.of("action", "클릭", "url", "https://example.com"), "클릭", "https://example.com"),
        Arguments.of("고정텍스트", "{{url}}", Map.of("url", "https://test.com"), "고정텍스트", "https://test.com")
    );
  }

}