package com.hmg.notification.base.send.whatsapp.model.communication;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateHeaderFormat;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateLanguage;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateParameterButtonType;
import com.hmg.notification.base.common.dto.whatsapp.model.communicate.WhatsAppSendParameter;
import com.infobip.model.WhatsAppMessage;
import com.infobip.model.WhatsAppMultiProductSectionContent;
import com.infobip.model.WhatsAppTemplateBodyContent;
import com.infobip.model.WhatsAppTemplateButtonContent;
import com.infobip.model.WhatsAppTemplateCardContent;
import com.infobip.model.WhatsAppTemplateCarouselContent;
import com.infobip.model.WhatsAppTemplateCatalogButtonContent;
import com.infobip.model.WhatsAppTemplateContent;
import com.infobip.model.WhatsAppTemplateCopyCodeButtonContent;
import com.infobip.model.WhatsAppTemplateDataContent;
import com.infobip.model.WhatsAppTemplateDocumentHeaderContent;
import com.infobip.model.WhatsAppTemplateFlowButtonContent;
import com.infobip.model.WhatsAppTemplateHeaderContent;
import com.infobip.model.WhatsAppTemplateImageHeaderContent;
import com.infobip.model.WhatsAppTemplateLimitedTimeOfferContent;
import com.infobip.model.WhatsAppTemplateLocationHeaderContent;
import com.infobip.model.WhatsAppTemplateMultiProductButtonContent;
import com.infobip.model.WhatsAppTemplateQuickReplyButtonContent;
import com.infobip.model.WhatsAppTemplateTextHeaderContent;
import com.infobip.model.WhatsAppTemplateUrlButtonContent;
import com.infobip.model.WhatsAppTemplateVideoHeaderContent;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.stream.Streams;

public record WhatsAppSendParameterDto(
    WhatsAppContentParameterImpl content) implements WhatsAppSendParameter {

  public static WhatsAppSendParameterDto of(final WhatsAppSendParameter parameter) {
    if (parameter == null) {
      return null;
    }
    return new WhatsAppSendParameterDto(WhatsAppContentParameterImpl.of(parameter.content()));
  }

  record WhatsAppContentParameterImpl(
      WhatsAppTemplateDataParameterImpl templateData) implements Content {

    private static WhatsAppContentParameterImpl of(final Content content) {
      if (content == null) {
        return null;
      }
      return new WhatsAppContentParameterImpl(WhatsAppTemplateDataParameterImpl.of(content.templateData()));
    }

    private static WhatsAppTemplateContent toInfobipRequest(
        final WhatsAppContentParameterImpl content,
        final String templateName,
        final WhatsAppTemplateLanguage language) {
      if (content == null) {
        return null;
      }
      return new WhatsAppTemplateContent().templateName(templateName)
          .language(language.toString())
          .templateData(WhatsAppTemplateDataParameterImpl.toInfobipRequest(content.templateData));
    }

  }

  record WhatsAppTemplateDataParameterImpl(
      WhatsAppBodyParameterImpl body,
      WhatsAppHeaderParameterImpl header,
      List<WhatsAppButtonParameterImpl> buttons,
      WhatsAppCarouselParameterImpl carousel,
      WhatsAppLimitedTimeOfferParameterImpl limitedTimeOffer) implements TemplateData {

    private static WhatsAppTemplateDataParameterImpl of(final TemplateData templateData) {
      if (templateData == null) {
        return new WhatsAppTemplateDataParameterImpl(
            new WhatsAppBodyParameterImpl(List.of()),
            null,
            null,
            null,
            null);
      }

      return new WhatsAppTemplateDataParameterImpl(
          WhatsAppBodyParameterImpl.of(templateData.body()),
          WhatsAppHeaderParameterImpl.of(templateData.header()),
          Streams.of(templateData.buttons())
              .map(WhatsAppButtonParameterImpl::of)
              .toList(),
          WhatsAppCarouselParameterImpl.of(templateData.carousel()),
          WhatsAppLimitedTimeOfferParameterImpl.of(templateData.limitedTimeOffer()));
    }

    private static WhatsAppTemplateDataContent toInfobipRequest(final WhatsAppTemplateDataParameterImpl templateData) {
      if (templateData == null) {
        return null;
      }
      return new WhatsAppTemplateDataContent().header(WhatsAppHeaderParameterImpl.toInfobipRequest(templateData.header))
          .body(WhatsAppBodyParameterImpl.toInfobipRequest(templateData.body))
          .buttons(WhatsAppButtonParameterImpl.toInfobipRequest(templateData.buttons))
          .carousel(WhatsAppCarouselParameterImpl.toInfobipRequest(templateData.carousel))
          .limitedTimeOffer(WhatsAppLimitedTimeOfferParameterImpl.toInfobipRequest(templateData.limitedTimeOffer));
    }

  }

  record WhatsAppBodyParameterImpl(List<String> placeholders) implements Body {

    private static WhatsAppBodyParameterImpl of(final Body body) {
      if (body == null) {
        return null;
      }
      return new WhatsAppBodyParameterImpl(body.placeholders());
    }

    private static WhatsAppTemplateBodyContent toInfobipRequest(final WhatsAppBodyParameterImpl body) {
      if (body == null) {
        return null;
      }
      return new WhatsAppTemplateBodyContent().placeholders(body.placeholders());
    }

  }

  record WhatsAppHeaderParameterImpl(
      WhatsAppTemplateHeaderFormat type,
      String placeholder,
      String mediaUrl,
      String filename,
      Double latitude,
      Double longitude) implements Header {

    private static WhatsAppHeaderParameterImpl of(final Header header) {
      if (header == null) {
        return null;
      }
      return new WhatsAppHeaderParameterImpl(
          header.type(),
          header.placeholder(),
          header.mediaUrl(),
          header.filename(),
          header.latitude(),
          header.longitude());
    }

    private static WhatsAppTemplateHeaderContent toInfobipRequest(final WhatsAppHeaderParameterImpl header) {
      if (header == null) {
        return null;
      }
      return switch (header.type) {
        case TEXT -> new WhatsAppTemplateTextHeaderContent().placeholder(header.placeholder);
        case IMAGE -> new WhatsAppTemplateImageHeaderContent().mediaUrl(header.mediaUrl);
        case DOCUMENT -> new WhatsAppTemplateDocumentHeaderContent().mediaUrl(header.mediaUrl)
            .filename(header.filename);
        case VIDEO -> new WhatsAppTemplateVideoHeaderContent().mediaUrl(header.mediaUrl);
        case LOCATION -> new WhatsAppTemplateLocationHeaderContent().latitude(header.latitude)
            .longitude(header.longitude);
      };
    }

  }

  record WhatsAppButtonParameterImpl(
      WhatsAppTemplateParameterButtonType type,
      String parameter,
      String flowToken,
      Map<String, Object> data,
      String thumbnailProductRetailerId,
      List<WhatsAppSectionParameterImpl> sections) implements Button {

    private static WhatsAppButtonParameterImpl of(final Button button) {
      if (button == null) {
        return null;
      }
      return new WhatsAppButtonParameterImpl(
          button.type(),
          button.parameter(),
          button.flowToken(),
          button.data(),
          button.thumbnailProductRetailerId(),
          Streams.of(button.sections())
              .map(WhatsAppSectionParameterImpl::of)
              .toList());
    }

    private static List<WhatsAppTemplateButtonContent> toInfobipRequest(final List<WhatsAppButtonParameterImpl> buttons) {
      if (CollectionUtils.isEmpty(buttons)) {
        return null;
      }
      return Streams.of(buttons)
          .map(WhatsAppButtonParameterImpl::toInfobipRequest)
          .toList();
    }

    private static WhatsAppTemplateButtonContent toInfobipRequest(final WhatsAppButtonParameterImpl button) {
      if (button == null) {
        return null;
      }
      return switch (button.type) {
        case URL -> new WhatsAppTemplateUrlButtonContent().parameter(button.parameter);
        case QUICK_REPLY -> new WhatsAppTemplateQuickReplyButtonContent().parameter(button.parameter);
        case COPY_CODE -> new WhatsAppTemplateCopyCodeButtonContent().parameter(button.parameter);
        case FLOW -> new WhatsAppTemplateFlowButtonContent().flowToken(button.flowToken)
            .data(button.data);
        case CATALOG -> new WhatsAppTemplateCatalogButtonContent().thumbnailProductRetailerId(button.thumbnailProductRetailerId);
        case MULTI_PRODUCT -> new WhatsAppTemplateMultiProductButtonContent().sections(WhatsAppSectionParameterImpl.toInfobipRequest(button.sections));
        default -> throw new UnsupportedOperationException("content.templateData.button.type == ORDER_DETAILS is not supported. Please contact hmg-Notification.");
      };
    }

  }

  record WhatsAppCarouselParameterImpl(
      List<WhatsAppCardParameterImpl> cards) implements Carousel {

    private static WhatsAppCarouselParameterImpl of(final Carousel carousel) {
      if (carousel == null) {
        return null;
      }
      return new WhatsAppCarouselParameterImpl(Streams.of(carousel.cards())
          .map(WhatsAppCardParameterImpl::of)
          .toList());
    }

    private static WhatsAppTemplateCarouselContent toInfobipRequest(final WhatsAppCarouselParameterImpl carousel) {
      if (carousel == null) {
        return null;
      }
      return new WhatsAppTemplateCarouselContent().cards(WhatsAppCardParameterImpl.toInfobipRequest(carousel.cards));
    }

  }

  record WhatsAppLimitedTimeOfferParameterImpl(ZonedDateTime expirationTime) implements
      LimitedTimeOffer {

    private static WhatsAppLimitedTimeOfferParameterImpl of(final LimitedTimeOffer limitedTimeOffer) {
      if (limitedTimeOffer == null) {
        return null;
      }
      return new WhatsAppLimitedTimeOfferParameterImpl(limitedTimeOffer.expirationTime());
    }

    private static WhatsAppTemplateLimitedTimeOfferContent toInfobipRequest(final WhatsAppLimitedTimeOfferParameterImpl limitedTimeOffer) {
      if (limitedTimeOffer == null || limitedTimeOffer.expirationTime == null) {
        return null;
      }
      return new WhatsAppTemplateLimitedTimeOfferContent().expirationTime(limitedTimeOffer.expirationTime.toOffsetDateTime());
    }

  }

  record WhatsAppSectionParameterImpl(
      String title,
      List<String> productRetailerIds) implements Section {

    private static WhatsAppSectionParameterImpl of(final Section section) {
      if (section == null) {
        return null;
      }
      return new WhatsAppSectionParameterImpl(
          section.title(),
          section.productRetailerIds());
    }

    private static List<WhatsAppMultiProductSectionContent> toInfobipRequest(final List<WhatsAppSectionParameterImpl> sections) {
      if (CollectionUtils.isEmpty(sections)) {
        return null;
      }
      return Streams.of(sections)
          .map(WhatsAppSectionParameterImpl::toInfobipRequest)
          .toList();
    }

    private static WhatsAppMultiProductSectionContent toInfobipRequest(final WhatsAppSectionParameterImpl section) {
      if (section == null) {
        return null;
      }
      return new WhatsAppMultiProductSectionContent().title(section.title())
          .productRetailerIds(section.productRetailerIds);
    }

  }

  record WhatsAppCardParameterImpl(
      WhatsAppHeaderParameterImpl header,
      WhatsAppBodyParameterImpl body,
      List<WhatsAppButtonParameterImpl> buttons) implements Card {

    private static WhatsAppCardParameterImpl of(final Card card) {
      if (card == null) {
        return null;
      }
      return new WhatsAppCardParameterImpl(
          WhatsAppHeaderParameterImpl.of(card.header()),
          WhatsAppBodyParameterImpl.of(card.body()),
          Streams.of(card.buttons())
              .map(WhatsAppButtonParameterImpl::of)
              .toList());
    }

    private static List<WhatsAppTemplateCardContent> toInfobipRequest(final List<WhatsAppCardParameterImpl> cards) {
      if (CollectionUtils.isEmpty(cards)) {
        return null;
      }
      return Streams.of(cards)
          .map(WhatsAppCardParameterImpl::toInfobipRequest)
          .toList();
    }

    private static WhatsAppTemplateCardContent toInfobipRequest(final WhatsAppCardParameterImpl card) {
      if (card == null) {
        return null;
      }
      return new WhatsAppTemplateCardContent().header(WhatsAppHeaderParameterImpl.toInfobipRequest(card.header()))
          .body(WhatsAppBodyParameterImpl.toInfobipRequest(card.body()))
          .buttons(WhatsAppButtonParameterImpl.toInfobipRequest(card.buttons()));
    }

  }

  public WhatsAppMessage toInfobipRequest(
      final String from,
      final String to,
      final String templateName,
      final WhatsAppTemplateLanguage language) {
    return new WhatsAppMessage()
        .from(from)
        .to(to)
        .content(WhatsAppContentParameterImpl.toInfobipRequest(
            content,
            templateName,
            language));
  }

}
