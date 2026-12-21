package com.hmg.notification.modules.csp.infobip.mapper;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateButtonType;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateHeaderFormat;
import com.hmg.notification.modules.csp.infobip.model.WhatsAppTemplateBody;
import com.hmg.notification.modules.csp.infobip.model.WhatsAppTemplateButton;
import com.hmg.notification.modules.csp.infobip.model.WhatsAppTemplateCarousel;
import com.hmg.notification.modules.csp.infobip.model.WhatsAppTemplateCarouselCard;
import com.hmg.notification.modules.csp.infobip.model.WhatsAppTemplateFooter;
import com.hmg.notification.modules.csp.infobip.model.WhatsAppTemplateHeader;
import com.hmg.notification.modules.csp.infobip.model.WhatsAppTemplateStructure;
import com.infobip.model.WhatsAppAuthenticationBodyApiData;
import com.infobip.model.WhatsAppAuthenticationButtonApiData;
import com.infobip.model.WhatsAppAuthenticationButtonApiData.OtpTypeEnum;
import com.infobip.model.WhatsAppAuthenticationFooterApiData;
import com.infobip.model.WhatsAppAuthenticationTemplateStructureApiData;
import com.infobip.model.WhatsAppBodyApiData;
import com.infobip.model.WhatsAppButtonApiData;
import com.infobip.model.WhatsAppCardApiData;
import com.infobip.model.WhatsAppCarouselApiData;
import com.infobip.model.WhatsAppCatalogButtonApiData;
import com.infobip.model.WhatsAppCopyCodeButtonApiData;
import com.infobip.model.WhatsAppCopyCodeDefaultButtonApiData;
import com.infobip.model.WhatsAppDefaultTemplateStructureApiData;
import com.infobip.model.WhatsAppDocumentHeaderApiData;
import com.infobip.model.WhatsAppFlowButtonApiData;
import com.infobip.model.WhatsAppFlowButtonApiData.FlowActionEnum;
import com.infobip.model.WhatsAppFooterApiData;
import com.infobip.model.WhatsAppHeaderApiData;
import com.infobip.model.WhatsAppImageHeaderApiData;
import com.infobip.model.WhatsAppLocationHeaderApiData;
import com.infobip.model.WhatsAppMultiProductButtonApiData;
import com.infobip.model.WhatsAppOneTapButtonApiData;
import com.infobip.model.WhatsAppOrderDetailsButtonApiData;
import com.infobip.model.WhatsAppOrderDetailsButtonApiData.VariantEnum;
import com.infobip.model.WhatsAppPhoneNumberButtonApiData;
import com.infobip.model.WhatsAppQuickReplyButtonApiData;
import com.infobip.model.WhatsAppTextHeaderApiData;
import com.infobip.model.WhatsAppUrlButtonApiData;
import com.infobip.model.WhatsAppVideoHeaderApiData;
import com.infobip.model.WhatsAppVoiceCallButtonApiData;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

public class WhatsAppTemplateMapper {

  private WhatsAppTemplateMapper() {
  }

  public static WhatsAppTemplateStructure toWhatsAppTemplateStructure(final WhatsAppDefaultTemplateStructureApiData structure) {
    if (Objects.isNull(structure)) {
      return null;
    }

    return WhatsAppTemplateStructure.builder()
        .header(getWhatsAppHeader(structure.getHeader()))
        .body(getWhatsAppTemplateBody(structure.getBody()))
        .footer(getWhatsAppTemplateFooter(structure.getFooter()))
        .buttons(getWhatsAppTemplateButtons(structure.getButtons()))
        .carousel(getWhatsAppTemplateCarousel(structure.getCarousel()))
        .build();
  }

  public static WhatsAppTemplateStructure toWhatsAppTemplateStructure(final WhatsAppAuthenticationTemplateStructureApiData structure) {
    if (Objects.isNull(structure)) {
      return null;
    }

    return WhatsAppTemplateStructure.builder()
        .body(getWhatsAppTemplateBody(structure.getBody()))
        .footer(getWhatsAppTemplateFooter(structure.getFooter()))
        .buttons(getWhatsAppTemplateAuthButtons(structure.getButtons()))
        .build();
  }

  public static WhatsAppTemplateHeader getWhatsAppHeader(WhatsAppHeaderApiData header) {
    if (Objects.isNull(header)) {
      return null;
    }

    final var format = WhatsAppTemplateHeaderFormat.valueOf(header.getFormat().name());

    return switch (format) {
      case TEXT -> {
        var headerData = (WhatsAppTextHeaderApiData) header;
        yield WhatsAppTemplateHeader.builder().format(format).text(headerData.getText()).example(headerData.getExample()).build();
      }
      case IMAGE -> {
        var headerData = (WhatsAppImageHeaderApiData) header;
        yield WhatsAppTemplateHeader.builder().format(format).example(headerData.getExample()).build();
      }
      case DOCUMENT -> {
        var headerData = (WhatsAppDocumentHeaderApiData) header;
        yield WhatsAppTemplateHeader.builder().format(format).example(headerData.getExample()).build();
      }
      case LOCATION -> WhatsAppTemplateHeader.builder().format(format).build();
      case VIDEO -> {
        var headerData = (WhatsAppVideoHeaderApiData) header;
        yield WhatsAppTemplateHeader.builder().format(format).example(headerData.getExample()).build();
      }
    };
  }

  public static WhatsAppTemplateBody getWhatsAppTemplateBody(final WhatsAppBodyApiData body) {
    if (Objects.isNull(body)) {
      return null;
    }

    return WhatsAppTemplateBody.builder()
        .text(body.getText())
        .examples(body.getExamples())
        .build();
  }

  public static WhatsAppTemplateBody getWhatsAppTemplateBody(final WhatsAppAuthenticationBodyApiData body) {
    if (Objects.isNull(body)) {
      return null;
    }

    return WhatsAppTemplateBody.builder()
        .addSecurityRecommendation(body.getAddSecurityRecommendation())
        .build();
  }

  public static WhatsAppTemplateFooter getWhatsAppTemplateFooter(final WhatsAppFooterApiData footer) {
    if (Objects.isNull(footer)) {
      return null;
    }

    return WhatsAppTemplateFooter.builder()
        .text(footer.getText())
        .build();
  }

  public static WhatsAppTemplateFooter getWhatsAppTemplateFooter(final WhatsAppAuthenticationFooterApiData footer) {
    if (Objects.isNull(footer)) {
      return null;
    }

    return WhatsAppTemplateFooter.builder()
        .codeExpirationMinutes(footer.getCodeExpirationMinutes())
        .build();
  }

  public static List<WhatsAppTemplateButton> getWhatsAppTemplateButtons(final List<WhatsAppButtonApiData> buttons) {
    if (Objects.isNull(buttons)) {
      return null;
    }

    return buttons.stream()
        .filter(Objects::nonNull)
        .map(WhatsAppTemplateMapper::getWhatsAppButton)
        .toList();
  }

  public static List<WhatsAppTemplateButton> getWhatsAppTemplateAuthButtons(final List<WhatsAppAuthenticationButtonApiData> buttons) {
    if (Objects.isNull(buttons)) {
      return null;
    }

    return buttons.stream()
        .filter(Objects::nonNull)
        .map(button -> WhatsAppTemplateButton.builder()
            .otpType(button.getOtpType().getValue())
            .build())
        .toList();
  }

  public static WhatsAppTemplateButton getWhatsAppButton(WhatsAppButtonApiData button) {
    if (Objects.isNull(button)) {
      return null;
    }

    final var type = WhatsAppTemplateButtonType.valueOf(button.getType().name());

    return switch (type) {
      case CATALOG -> {
        var buttonData = (WhatsAppCatalogButtonApiData) button;
        yield WhatsAppTemplateButton.builder().type(type).text(buttonData.getText()).build();
      }
      case COPY_CODE -> {
        var buttonData = (WhatsAppCopyCodeDefaultButtonApiData) button;
        yield WhatsAppTemplateButton.builder().type(type).text(buttonData.getText()).example(buttonData.getExample()).build();
      }
      case FLOW -> {
        var buttonData = (WhatsAppFlowButtonApiData) button;
        yield WhatsAppTemplateButton.builder().type(type).text(buttonData.getText()).flowId(buttonData.getFlowId()).flowAction(buttonData.getFlowAction().name())
            .navigateScreen(buttonData.getNavigateScreen()).build();
      }
      case MULTI_PRODUCT -> {
        var buttonData = (WhatsAppMultiProductButtonApiData) button;
        yield WhatsAppTemplateButton.builder().type(type).text(buttonData.getText()).build();
      }
      case ORDER_DETAILS -> {
        var buttonData = (WhatsAppOrderDetailsButtonApiData) button;
        yield WhatsAppTemplateButton.builder().type(type).variant(buttonData.getVariant().name()).build();
      }
      case PHONE_NUMBER -> {
        var buttonData = (WhatsAppPhoneNumberButtonApiData) button;
        yield WhatsAppTemplateButton.builder().type(type).text(buttonData.getText()).phoneNumber(buttonData.getPhoneNumber()).build();
      }
      case QUICK_REPLY -> {
        var buttonData = (WhatsAppQuickReplyButtonApiData) button;
        yield WhatsAppTemplateButton.builder().type(type).text(buttonData.getText()).build();
      }
      case URL -> {
        var buttonData = (WhatsAppUrlButtonApiData) button;
        yield WhatsAppTemplateButton.builder().type(type).text(buttonData.getText()).url(buttonData.getUrl()).example(buttonData.getExample()).build();
      }
      case VOICE_CALL -> {
        var buttonData = (WhatsAppVoiceCallButtonApiData) button;
        yield WhatsAppTemplateButton.builder().type(type).text(buttonData.getText()).build();
      }
    };
  }

  public static WhatsAppTemplateCarousel getWhatsAppTemplateCarousel(final WhatsAppCarouselApiData carousel) {
    if (Objects.isNull(carousel)) {
      return null;
    }

    return WhatsAppTemplateCarousel.builder()
        .cards(Stream.ofNullable(carousel.getCards())
            .flatMap(Collection::stream)
            .map(WhatsAppTemplateMapper::getWhatsAppCard)
            .toList())
        .build();
  }

  public static WhatsAppTemplateCarouselCard getWhatsAppCard(final WhatsAppCardApiData card) {
    if (Objects.isNull(card)) {
      return null;
    }

    return WhatsAppTemplateCarouselCard.builder()
        .header(getWhatsAppHeader(card.getHeader()))
        .body(Objects.isNull(card.getBody()) ? null : WhatsAppTemplateBody.builder()
            .text(card.getBody().getText())
            .examples(card.getBody().getExamples())
            .build()
        )
        .buttons(getWhatsAppTemplateButtons(card.getButtons()))
        .build();
  }

  public static WhatsAppAuthenticationTemplateStructureApiData toWhatsAppAuthenticationTemplateStructureApiData(final WhatsAppTemplateStructure structure) {
    if (Objects.isNull(structure)) {
      return null;
    }

    return new WhatsAppAuthenticationTemplateStructureApiData()
        .body(Optional.ofNullable(structure.body())
            .map(body -> new WhatsAppAuthenticationBodyApiData().addSecurityRecommendation(body.addSecurityRecommendation()))
            .orElse(null))
        .footer(Optional.ofNullable(structure.footer())
            .map(footer -> new WhatsAppAuthenticationFooterApiData().codeExpirationMinutes(footer.codeExpirationMinutes()))
            .orElse(null))
        .buttons(Stream.ofNullable(structure.buttons())
            .flatMap(Collection::stream)
            .map(WhatsAppTemplateMapper::getWhatsAppAuthenticationButton)
            .toList());
  }

  public static WhatsAppDefaultTemplateStructureApiData toWhatsAppDefaultTemplateStructureApiData(final WhatsAppTemplateStructure structure) {
    if (Objects.isNull(structure)) {
      return null;
    }

    return new WhatsAppDefaultTemplateStructureApiData()
        .header(getWhatsAppHeader(structure.header()))
        .body(getWhatsAppBody(structure.body()))
        .footer(getWhatsAppFooter(structure.footer()))
        .buttons(getWhatsAppButtons(structure.buttons()))
        .carousel(getWhatsAppCarousel(structure.carousel()));
  }

  public static WhatsAppHeaderApiData getWhatsAppHeader(final WhatsAppTemplateHeader header) {
    if (Objects.isNull(header)) {
      return null;
    }

    return switch (header.format()) {
      case WhatsAppTemplateHeaderFormat.TEXT -> new WhatsAppTextHeaderApiData().text(header.text()).example(header.example());
      case WhatsAppTemplateHeaderFormat.IMAGE -> new WhatsAppImageHeaderApiData().example(header.example());
      case WhatsAppTemplateHeaderFormat.DOCUMENT -> new WhatsAppDocumentHeaderApiData().example(header.example());
      case WhatsAppTemplateHeaderFormat.LOCATION -> new WhatsAppLocationHeaderApiData();
      case WhatsAppTemplateHeaderFormat.VIDEO -> new WhatsAppVideoHeaderApiData().example(header.example());
    };
  }

  public static WhatsAppBodyApiData getWhatsAppBody(final WhatsAppTemplateBody body) {
    if (Objects.isNull(body)) {
      return null;
    }

    return new WhatsAppBodyApiData()
        .text(body.text())
        .examples(body.examples());
  }

  public static WhatsAppFooterApiData getWhatsAppFooter(final WhatsAppTemplateFooter footer) {
    if (Objects.isNull(footer)) {
      return null;
    }

    return new WhatsAppFooterApiData()
        .text(footer.text());
  }

  public static List<WhatsAppButtonApiData> getWhatsAppButtons(final List<WhatsAppTemplateButton> buttons) {
    if (Objects.isNull(buttons)) {
      return null;
    }

    return buttons.stream()
        .map(WhatsAppTemplateMapper::getWhatsAppButton)
        .toList();
  }

  public static WhatsAppButtonApiData getWhatsAppButton(final WhatsAppTemplateButton button) {
    return switch (button.type()) {
      case WhatsAppTemplateButtonType.CATALOG -> new WhatsAppCatalogButtonApiData().text(button.text());
      case WhatsAppTemplateButtonType.COPY_CODE -> new WhatsAppCopyCodeDefaultButtonApiData().text(button.text()).example(button.example());
      case WhatsAppTemplateButtonType.FLOW ->
          new WhatsAppFlowButtonApiData().text(button.text()).flowId(button.flowId()).flowAction(FlowActionEnum.valueOf(button.flowAction())).navigateScreen(button.navigateScreen());
      case WhatsAppTemplateButtonType.MULTI_PRODUCT -> new WhatsAppMultiProductButtonApiData().text(button.text());
      case WhatsAppTemplateButtonType.ORDER_DETAILS -> new WhatsAppOrderDetailsButtonApiData().variant(VariantEnum.fromValue(button.variant()));
      case WhatsAppTemplateButtonType.PHONE_NUMBER -> new WhatsAppPhoneNumberButtonApiData().text(button.text()).phoneNumber(button.phoneNumber());
      case WhatsAppTemplateButtonType.QUICK_REPLY -> new WhatsAppQuickReplyButtonApiData().text(button.text());
      case WhatsAppTemplateButtonType.URL -> new WhatsAppUrlButtonApiData().text(button.text()).url(button.url()).example(button.example());
      case WhatsAppTemplateButtonType.VOICE_CALL -> new WhatsAppVoiceCallButtonApiData().text(button.text());
    };
  }

  public static WhatsAppAuthenticationButtonApiData getWhatsAppAuthenticationButton(final WhatsAppTemplateButton button) {
    if (Objects.equals(button.otpType(), OtpTypeEnum.COPY_CODE.getValue())) {
      return new WhatsAppCopyCodeButtonApiData().text(button.text());
    } else {
      return new WhatsAppOneTapButtonApiData().text(button.text()).autofillText(button.autofillText()).packageName(button.packageName()).signatureHash(button.signatureHash());
    }
  }

  public static WhatsAppCarouselApiData getWhatsAppCarousel(final WhatsAppTemplateCarousel carousel) {
    if (Objects.isNull(carousel)) {
      return null;
    }

    return new WhatsAppCarouselApiData()
        .cards(Stream.ofNullable(carousel.cards())
            .flatMap(Collection::stream)
            .map(WhatsAppTemplateMapper::getWhatsAppCard)
            .toList());
  }

  public static WhatsAppCardApiData getWhatsAppCard(WhatsAppTemplateCarouselCard card) {
    if (Objects.isNull(card)) {
      return null;
    }

    return new WhatsAppCardApiData()
        .header(getWhatsAppHeader(card.header()))
        .body(Objects.isNull(card.body()) ? null :
            new WhatsAppBodyApiData()
                .text(card.body().text())
                .examples(card.body().examples())
        )
        .buttons(
            Stream.ofNullable(card.buttons())
                .flatMap(Collection::stream)
                .map(WhatsAppTemplateMapper::getWhatsAppButton)
                .toList()
        );
  }
}
