package com.hmg.notification.base.common.dto.rcs.model.template;

import com.hmg.notification.base.common.dto.rcs.enumerate.RcsContentType;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent.RcsFile;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent.RcsSuggestion;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class RcsContentTest {

  private static ValidatorFactory factory;
  private static Validator validator;

  @BeforeAll
  static void setUp() {
    factory = Validation.buildDefaultValidatorFactory();
    validator = factory.getValidator();
  }

  @AfterAll
  static void tearDown() {
    factory.close();
  }

  @Test
  void valid_content_passes() {
    var content = RcsContent.builder()
        .type(RcsContentType.TEXT.name())
        .text("안녕하세요")
        .build();

    Assertions.assertTrue(validator.validate(content).isEmpty());
  }

  @Test
  void type_null_fails() {
    var content = RcsContent.builder().type(null).build();

    var violations = validator.validate(content);

    Assertions.assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("type")));
  }

  @Test
  void text_exceeding_max_length_fails() {
    var content = RcsContent.builder()
        .type(RcsContentType.TEXT.name())
        .text("a".repeat(3073))
        .build();

    var violations = validator.validate(content);

    Assertions.assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("text")));
  }

  @Test
  void suggestions_exceeding_max_size_fails() {
    List<RcsSuggestion> suggestions = Collections.nCopies(12,
        new RcsSuggestion(null, "텍스트", null, null, null, null, null, null, null, null, null, null, null, null));

    var content = RcsContent.builder()
        .type(RcsContentType.TEXT.name())
        .suggestions(suggestions)
        .build();

    var violations = validator.validate(content);

    Assertions.assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("suggestions")));
  }

  @Test
  void file_url_exceeding_max_length_fails_via_cascade() {
    var file = new RcsFile("u".repeat(2049));
    var content = RcsContent.builder()
        .type(RcsContentType.FILE.name())
        .file(file)
        .build();

    var violations = validator.validate(content);

    Assertions.assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("file.url")));
  }

}