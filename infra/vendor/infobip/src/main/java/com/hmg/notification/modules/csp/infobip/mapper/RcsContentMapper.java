package com.hmg.notification.modules.csp.infobip.mapper;

import com.hmg.notification.base.common.dto.rcs.enumerate.RcsContentType;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent.RcsCardCarouselMedia;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent.RcsCardContent;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent.RcsCardContentMedia;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent.RcsCarouselContent;
import com.infobip.model.RcsAlignment;
import com.infobip.model.RcsCardMedia;
import com.infobip.model.RcsCardResourceSchema;
import com.infobip.model.RcsCreateCalendarEventSuggestion;
import com.infobip.model.RcsDialPhoneSuggestion;
import com.infobip.model.RcsHeight;
import com.infobip.model.RcsOpenUrlApplicationType;
import com.infobip.model.RcsOpenUrlSuggestion;
import com.infobip.model.RcsOrientation;
import com.infobip.model.RcsOutboundCardContent;
import com.infobip.model.RcsOutboundCarouselContent;
import com.infobip.model.RcsOutboundFileContent;
import com.infobip.model.RcsOutboundMessageContent;
import com.infobip.model.RcsOutboundTextContent;
import com.infobip.model.RcsReplySuggestion;
import com.infobip.model.RcsRequestLocationSuggestion;
import com.infobip.model.RcsResource;
import com.infobip.model.RcsResourceSchema;
import com.infobip.model.RcsShowLocationSuggestion;
import com.infobip.model.RcsSuggestion;
import com.infobip.model.RcsWebviewViewModeType;
import com.infobip.model.RcsWidth;
import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.apache.commons.lang3.EnumUtils;

public class RcsContentMapper {

  private RcsContentMapper() {
  }

  public static RcsOutboundMessageContent toRcsMessageContent(final RcsContent rcsContent) {
    final var contentType = EnumUtils.getEnumIgnoreCase(RcsContentType.class, rcsContent.type());

    return switch (contentType) {
      case TEXT -> toRcsOutboundTextContent(rcsContent);
      case FILE -> toRcsOutboundFileContent(rcsContent);
      case CARD -> toRcsOutboundCardContent(rcsContent);
      case CAROUSEL -> toRcsOutboundCarouselContent(rcsContent);
      default -> throw new IllegalStateException("Unexpected value: " + contentType);
    };
  }

  private static RcsOutboundMessageContent toRcsOutboundCarouselContent(RcsContent rcsContent) {
    return new RcsOutboundCarouselContent()
        .cardWidth(
            Optional.ofNullable(rcsContent.cardWidth())
                .map(RcsWidth::fromValue)
                .orElse(null)
        )
        .contents(toRcsCarouselContents(rcsContent.contents()))
        .suggestions(toSuggestions(rcsContent.suggestions()));
  }

  private static List<com.infobip.model.RcsCardContent> toRcsCarouselContents(
      List<RcsCarouselContent> contents) {
    return Optional.ofNullable(contents)
        .stream()
        .flatMap(Collection::stream)
        .map(RcsContentMapper::toRcsCarouselContent)
        .toList();
  }

  private static com.infobip.model.RcsCardContent toRcsCarouselContent(RcsCarouselContent rcsCarouselContent) {
    var carouselContent = Optional.ofNullable(rcsCarouselContent);

    var title = carouselContent
        .map(RcsCarouselContent::title)
        .orElse(null);
    var description = carouselContent
        .map(RcsCarouselContent::description)
        .orElse(null);
    var media = carouselContent
        .map(RcsCarouselContent::media)
        .orElse(null);
    var contentSuggestion = carouselContent
        .map(RcsCarouselContent::suggestions)
        .orElse(null);

    return new com.infobip.model.RcsCardContent()
        .title(title)
        .description(description)
        .media(toMedia(media))
        .suggestions(toSuggestions(contentSuggestion));
  }

  private static RcsOutboundMessageContent toRcsOutboundCardContent(RcsContent rcsContent) {
    return new RcsOutboundCardContent()
        .orientation(Optional.ofNullable(rcsContent.orientation())
            .map(RcsOrientation::fromValue)
            .orElse(null)
        )
        .alignment(Optional.ofNullable(rcsContent.alignment())
            .map(RcsAlignment::fromValue)
            .orElse(null)
        )
        .content(toRcsCardContent(rcsContent.content()))
        .suggestions(toSuggestions(rcsContent.suggestions()));
  }

  public static com.infobip.model.RcsCardContent toRcsCardContent(final RcsCardContent rcsCardContent) {
    var cardContent = Optional.ofNullable(rcsCardContent);
    var title = cardContent
        .map(RcsCardContent::title)
        .orElse(null);
    var description = cardContent
        .map(RcsCardContent::description)
        .orElse(null);
    var media = cardContent
        .map(RcsCardContent::media)
        .orElse(null);
    var contentSuggestion = cardContent
        .map(RcsCardContent::suggestions)
        .orElse(null);

    return new com.infobip.model.RcsCardContent()
        .title(title)
        .description(description)
        .media(toMedia(media))
        .suggestions(toSuggestions(contentSuggestion));
  }

  public static RcsOutboundTextContent toRcsOutboundTextContent(final RcsContent rcsContent) {
    return new RcsOutboundTextContent()
        .text(rcsContent.text())
        .suggestions(toSuggestions(rcsContent.suggestions()));

  }

  public static RcsOutboundFileContent toRcsOutboundFileContent(final RcsContent rcsContent) {
    return new RcsOutboundFileContent()
        ._file(Optional.ofNullable(rcsContent.file())
            .map(file -> new RcsResourceSchema().url(file.url()))
            .orElse(null))
        .thumbnail(Optional.ofNullable(rcsContent.thumbnail())
            .map(thumb -> new RcsResource().url(thumb.url()))
            .orElse(null))
        .suggestions(toSuggestions(rcsContent.suggestions()));
  }

  public static RcsCardMedia toMedia(RcsCardContentMedia rcsCardContentMedia) {
    if (rcsCardContentMedia == null) {
      return null;
    }

    var file = Optional.ofNullable(rcsCardContentMedia.file())
        .map(rcsFile -> new RcsCardResourceSchema().url(rcsFile.url()))
        .orElse(null);

    var thumbnail = Optional.ofNullable(rcsCardContentMedia.thumbnail())
        .map(rcsThumbnail -> new RcsResource().url(rcsThumbnail.url()))
        .orElse(null);

    var height = Optional.ofNullable(rcsCardContentMedia.height())
        .map(RcsHeight::fromValue)
        .orElse(null);

    return new RcsCardMedia()
        ._file(file)
        .thumbnail(thumbnail)
        .height(height);
  }

  public static RcsCardMedia toMedia(RcsCardCarouselMedia rcsCarouselCarouselMedia) {
    if (rcsCarouselCarouselMedia == null) {
      return null;
    }

    var file = Optional.ofNullable(rcsCarouselCarouselMedia.file())
        .map(rcsFile -> new RcsCardResourceSchema().url(rcsFile.url()))
        .orElse(null);

    var thumbnail = Optional.ofNullable(rcsCarouselCarouselMedia.thumbnail())
        .map(rcsThumbnail -> new RcsResource().url(rcsThumbnail.url()))
        .orElse(null);

    var height = Optional.ofNullable(rcsCarouselCarouselMedia.height())
        .map(RcsHeight::fromValue)
        .orElse(null);

    return new RcsCardMedia()
        ._file(file)
        .thumbnail(thumbnail)
        .height(height);
  }

  public static List<RcsSuggestion> toSuggestions(List<RcsContent.RcsSuggestion> suggestions) {
    return Optional.ofNullable(suggestions)
        .stream()
        .flatMap(Collection::stream)
        .map(RcsContentMapper::toRcsSuggestion)
        .toList();
  }

  public static RcsSuggestion toRcsSuggestion(RcsContent.RcsSuggestion suggestion) {
    return switch (suggestion.type()) {
      case REPLY -> new RcsReplySuggestion()
          .text(suggestion.text())
          .postbackData(suggestion.postbackData());
      case OPEN_URL -> new RcsOpenUrlSuggestion()
          .text(suggestion.text())
          .postbackData(suggestion.postbackData())
          .url(suggestion.url())
          .application(Optional.ofNullable(suggestion.application())
              .map(RcsOpenUrlApplicationType::fromValue)
              .orElse(null))
          .webviewViewMode(Optional.ofNullable(suggestion.webviewViewMode())
              .map(RcsWebviewViewModeType::fromValue)
              .orElse(null));
      case DIAL_PHONE -> new RcsDialPhoneSuggestion()
          .text(suggestion.text())
          .postbackData(suggestion.postbackData())
          .phoneNumber(suggestion.phoneNumber());
      case SHOW_LOCATION -> new RcsShowLocationSuggestion()
          .text(suggestion.text())
          .postbackData(suggestion.postbackData())
          .latitude(suggestion.latitude())
          .longitude(suggestion.longitude())
          .label(suggestion.label());
      case REQUEST_LOCATION -> new RcsRequestLocationSuggestion()
          .text(suggestion.text())
          .postbackData(suggestion.postbackData());
      case CREATE_CALENDAR_EVENT -> new RcsCreateCalendarEventSuggestion()
          .text(suggestion.text())
          .postbackData(suggestion.postbackData())
          .startTime(Optional.ofNullable(suggestion.startTime())
              .map(ZonedDateTime::toOffsetDateTime)
              .orElse(null))
          .endTime(Optional.ofNullable(suggestion.endTime())
              .map(ZonedDateTime::toOffsetDateTime)
              .orElse(null))
          .description(suggestion.description())
          .title(suggestion.title());
    };
  }

}
