package com.hmg.notification.integration.api.kakaotalk.model.communication.template;

import com.hmg.notification.backends.kakaotalk.model.nhn.template.RegisterKakaotalkTemplateRequest;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.EmphasizeType;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.MessageType;
import com.hmg.notification.base.common.dto.kakaotalk.template.Button;
import com.hmg.notification.base.common.dto.kakaotalk.template.QuickReply;
import com.hmg.notification.base.common.dto.kakaotalk.template.TemplateRepresentLink;
import com.hmg.notification.integration.api.kakaotalk.model.communication.template.RegisterTemplateRequest;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.RandomStringUtils;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class RegisterTemplateRequestTest {

  @ParameterizedTest
  @MethodSource("registerTemplateRequests")
  void test_toRegisterDto(RegisterTemplateRequest request) {
    RegisterKakaotalkTemplateRequest registerDto = request.toRegisterDto();

    Assertions.assertThat(registerDto)
        .usingRecursiveComparison()
        .ignoringFields("templateMessageType", "templateRepresentLink", "templateName", "templateEmphasizeType", "templateContent", "templateImageUrl", "templateImageName")
        .ignoringFields("buttons")
        .satisfies(r -> {
          RegisterKakaotalkTemplateRequest result = (RegisterKakaotalkTemplateRequest) r;
          Assertions.assertThat(result.templateMessageType().name()).isEqualTo(request.messageType());
          Assertions.assertThat(result.templateRepresentLink()).isEqualTo(TemplateRepresentLink.nullIfEmpty(request.representLink()));
          Assertions.assertThat(result.templateName()).isEqualTo(request.name());
          Assertions.assertThat(result.templateEmphasizeType().name()).isEqualTo(request.emphasizeType());
          Assertions.assertThat(result.templateContent()).isEqualTo(request.content());
          Assertions.assertThat(result.templateImageUrl()).isEqualTo(request.imageUrl());
          Assertions.assertThat(result.templateImageName()).isEqualTo(request.imageName());
          Assertions.assertThat(CollectionUtils.size(result.buttons())).isEqualTo(CollectionUtils.size(request.buttons()));
        })
        .isEqualTo(request);
  }

  private static Stream<RegisterTemplateRequest> registerTemplateRequests() {
    return Stream.of(
        getRegisterTemplateRequest(null, null, null),
        getRegisterTemplateRequest(new TemplateRepresentLink(null, null, null, null), null, null),
        getRegisterTemplateRequest(null, Collections.emptyList(), Collections.emptyList())
    );
  }

  private static RegisterTemplateRequest getRegisterTemplateRequest(TemplateRepresentLink representLink,
      List<Button> buttons,
      List<QuickReply> quickReplies) {
    return new RegisterTemplateRequest(
        RandomStringUtils.secure().nextAlphabetic(5),
        RandomStringUtils.secure().nextAlphabetic(5),
        RandomStringUtils.secure().nextAlphabetic(5),
        RandomStringUtils.secure().nextAlphabetic(5),
        MessageType.BA.name(),
        EmphasizeType.NONE.name(),
        representLink,
        true,
        RandomStringUtils.secure().nextAlphabetic(5),
        buttons,
        quickReplies,
        RandomStringUtils.secure().nextAlphabetic(5),
        RandomStringUtils.secure().nextAlphabetic(5)
    );
  }

}