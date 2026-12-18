package com.hmg.notification.integration.api.kakaotalk.model.communication.template;

import com.hmg.notification.backends.kakaotalk.model.nhn.template.RegisterKakaotalkTemplateRequest;
import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.KakaotalkException;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.EmphasizeType;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.MessageType;
import com.hmg.notification.base.common.dto.kakaotalk.template.Button;
import com.hmg.notification.base.common.dto.kakaotalk.template.QuickReply;
import com.hmg.notification.base.common.dto.kakaotalk.template.TemplateRepresentLink;
import com.hmg.notification.base.common.utils.ObjectUtils;
import com.hmg.notification.base.domain.kakaotalk.template.model.dto.CreateKakaotalkTemplateButtonDto;
import com.hmg.notification.base.domain.kakaotalk.template.model.dto.CreateKakaotalkTemplateDto;
import com.hmg.notification.base.domain.kakaotalk.template.model.dto.CreateKakaotalkTemplateRepresentLinkDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.validation.annotation.Validated;
import org.yaml.snakeyaml.util.EnumUtils;

@Validated
public record RegisterTemplateRequest(
    @NotBlank(message = "[Request Body] {subject} must be given") String name,
    String description,
    @NotBlank(message = "[Request Body] {templateCode} must be given") String templateCode,
    @NotBlank(message = "[Request Body] {content} must be given") String content,
    @Enum(
        clazz = MessageType.class,
        message = "[Request Body] {messageType} must be one of BA, EX, AD, MI with case insensitive")
    @NotBlank(message = "[Request Body] {messageType} must be given")
    String messageType,
    @Enum(
        clazz = EmphasizeType.class,
        message = "[Request Body] {emphasizeType} must be one of NONE, TEXT, IMAGE, ITEM_LIST with case insensitive")
    @NotBlank(message = "[Request Body] {emphasizeType} must be given")
    String emphasizeType,
    TemplateRepresentLink representLink,

    @NotNull(message = "[Request Body] {securityFlag} must be given")
    Boolean securityFlag,

    @NotNull(message = "[Request Body] {categoryCode} must be given")
    String categoryCode,
    List<Button> buttons,
    List<QuickReply> quickReplies,
    String imageUrl,
    String imageName
) {

  public RegisterKakaotalkTemplateRequest toRegisterDto() {
    return RegisterKakaotalkTemplateRequest.of(
        templateCode,
        name,
        content,
        EnumUtils.findEnumInsensitiveCase(MessageType.class, messageType),
        EnumUtils.findEnumInsensitiveCase(EmphasizeType.class, emphasizeType),
        TemplateRepresentLink.nullIfEmpty(representLink),
        securityFlag,
        categoryCode,
        Stream.ofNullable(buttons)
            .flatMap(Collection::stream)
            .sorted(Comparator.comparing(Button::ordering)) // ascending order
            .toList(),
        quickReplies,
        imageUrl,
        imageName);
  }

  public CreateKakaotalkTemplateDto toCreateTemplateDto(UUID productId, UUID applicationId,
      String channelId) {
    return CreateKakaotalkTemplateDto.of(
        applicationId,
        productId,
        name,
        description,
        templateCode,
        channelId,
        content,
        imageUrl,
        messageType,
        emphasizeType,
        securityFlag,
        categoryCode
    );
  }

  public List<CreateKakaotalkTemplateButtonDto> toCreateButtonDtos() {
    return Streams.of(buttons)
        .map(button -> CreateKakaotalkTemplateButtonDto.of(
            button.ordering(),
            button.type(),
            button.name(),
            button.linkMo(),
            button.linkPc(),
            button.schemeIos(),
            button.schemeAndroid(),
            button.bizFormId(),
            button.pluginId()
        ))
        .toList();
  }

  public CreateKakaotalkTemplateRepresentLinkDto toCreateRepresentLinkDto() {
    if (ObjectUtils.isAllFieldsNull(representLink)) {
      return null;
    }

    return CreateKakaotalkTemplateRepresentLinkDto.of(
        representLink.linkMo(),
        representLink.linkPc(),
        representLink.schemeIos(),
        representLink.schemeAndroid()
    );
  }

  public void validate() {
    if (EmphasizeType.IMAGE.name().equals(emphasizeType) &&
        (StringUtils.isBlank(imageUrl) || StringUtils.isBlank(imageName))) {
      var errorType = ErrorType.KAKAOTALK_TEMPLATE_IMAGE_TYPE_INVALID_IMAGE;
      throw KakaotalkException.of(errorType.getMessage(), errorType);
    }
  }
}
