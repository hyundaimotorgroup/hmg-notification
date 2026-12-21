package com.hmg.notification.modules.csp.infobip.mapper;

import com.hmg.notification.base.common.dto.rcs.enumerate.RcsContentType;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsSuggestionType;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent.RcsCardCarouselMedia;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent.RcsCardContent;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent.RcsCardContentMedia;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent.RcsCarouselContent;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent.RcsSuggestion;
import com.infobip.model.RcsAlignment;
import com.infobip.model.RcsCreateCalendarEventSuggestion;
import com.infobip.model.RcsDialPhoneSuggestion;
import com.infobip.model.RcsHeight;
import com.infobip.model.RcsOpenUrlSuggestion;
import com.infobip.model.RcsOrientation;
import com.infobip.model.RcsOutboundCardContent;
import com.infobip.model.RcsOutboundCarouselContent;
import com.infobip.model.RcsOutboundFileContent;
import com.infobip.model.RcsOutboundTextContent;
import com.infobip.model.RcsReplySuggestion;
import com.infobip.model.RcsRequestLocationSuggestion;
import com.infobip.model.RcsShowLocationSuggestion;
import com.infobip.model.RcsWidth;
import java.time.ZonedDateTime;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RcsContentMapperTest {

  @Test
  @DisplayName("TEXT → RcsOutboundTextContent")
  void toRcsMessageContent_Text() {
    var content = RcsContent.builder().type(RcsContentType.TEXT.name()).text("Hello").build();

    var result = RcsContentMapper.toRcsMessageContent(content);

    Assertions.assertInstanceOf(RcsOutboundTextContent.class, result);
  }

  @Test
  @DisplayName("FILE → RcsOutboundFileContent")
  void toRcsMessageContent_File() {
    var content = RcsContent.builder()
        .type(RcsContentType.FILE.name())
        .file(new RcsContent.RcsFile("https://example.com/file.pdf"))
        .thumbnail(new RcsContent.RcsThumbnail("https://example.com/thumb.png"))
        .build();

    var result = RcsContentMapper.toRcsMessageContent(content);

    Assertions.assertInstanceOf(RcsOutboundFileContent.class, result);
  }

  @Test
  @DisplayName("FILE - file null이어도 NPE 없이 변환")
  void toRcsOutboundFileContent_NullFile() {
    var content = RcsContent.builder()
        .type(RcsContentType.FILE.name())
        .file(null)
        .thumbnail(new RcsContent.RcsThumbnail("https://example.com/thumb.png"))
        .build();

    Assertions.assertDoesNotThrow(
        () -> RcsContentMapper.toRcsMessageContent(content));
  }

  // ── CARD ────────────────────────────────────────────────────────────────────

  @Test
  @DisplayName("CARD → RcsOutboundCardContent")
  void toRcsMessageContent_Card() {
    var content = RcsContent.builder().type(RcsContentType.CARD.name()).build();

    var result = RcsContentMapper.toRcsMessageContent(content);

    Assertions.assertInstanceOf(RcsOutboundCardContent.class, result);
  }

  @Test
  @DisplayName("CARD - orientation/alignment 올바르게 매핑")
  void toRcsMessageContent_Card_WithOrientationAndAlignment() {
    var content = RcsContent.builder()
        .type(RcsContentType.CARD.name())
        .orientation("HORIZONTAL")
        .alignment("LEFT")
        .build();

    var result = (RcsOutboundCardContent) RcsContentMapper.toRcsMessageContent(content);

    Assertions.assertEquals(RcsOrientation.HORIZONTAL, result.getOrientation());
    Assertions.assertEquals(RcsAlignment.LEFT, result.getAlignment());
  }

  @Test
  @DisplayName("CARD - orientation/alignment null이어도 NPE 없이 변환")
  void toRcsMessageContent_Card_NullOrientationAndAlignment() {
    var content = RcsContent.builder()
        .type(RcsContentType.CARD.name())
        .orientation(null)
        .alignment(null)
        .build();

    var result = (RcsOutboundCardContent) RcsContentMapper.toRcsMessageContent(content);

    Assertions.assertNull(result.getOrientation());
    Assertions.assertNull(result.getAlignment());
  }

  @Test
  @DisplayName("CARD - content null이어도 NPE 없이 변환")
  void toRcsMessageContent_Card_NullContent() {
    var content = RcsContent.builder()
        .type(RcsContentType.CARD.name())
        .content(null)
        .build();

    var result = (RcsOutboundCardContent) RcsContentMapper.toRcsMessageContent(content);

    var cardContent = result.getContent();
    Assertions.assertNull(cardContent.getTitle());
    Assertions.assertNull(cardContent.getDescription());
    Assertions.assertNull(cardContent.getMedia());
  }

  @Test
  @DisplayName("CARD - content title/description 올바르게 매핑")
  void toRcsMessageContent_Card_WithContent() {
    var cardContent = new RcsCardContent("제목", "설명", null, null);
    var content = RcsContent.builder()
        .type(RcsContentType.CARD.name())
        .content(cardContent)
        .build();

    var result = (RcsOutboundCardContent) RcsContentMapper.toRcsMessageContent(content);

    Assertions.assertEquals("제목", result.getContent().getTitle());
    Assertions.assertEquals("설명", result.getContent().getDescription());
  }

  // ── CAROUSEL ────────────────────────────────────────────────────────────────

  @Test
  @DisplayName("CAROUSEL → RcsOutboundCarouselContent")
  void toRcsMessageContent_Carousel() {
    var content = RcsContent.builder().type(RcsContentType.CAROUSEL.name()).build();

    var result = RcsContentMapper.toRcsMessageContent(content);

    Assertions.assertInstanceOf(RcsOutboundCarouselContent.class, result);
  }

  @Test
  @DisplayName("CAROUSEL - cardWidth 올바르게 매핑")
  void toRcsMessageContent_Carousel_WithCardWidth() {
    var content = RcsContent.builder()
        .type(RcsContentType.CAROUSEL.name())
        .cardWidth("SMALL")
        .build();

    var result = (RcsOutboundCarouselContent) RcsContentMapper.toRcsMessageContent(content);

    Assertions.assertEquals(RcsWidth.SMALL, result.getCardWidth());
  }

  @Test
  @DisplayName("CAROUSEL - cardWidth null이어도 NPE 없이 변환")
  void toRcsMessageContent_Carousel_NullCardWidth() {
    var content = RcsContent.builder()
        .type(RcsContentType.CAROUSEL.name())
        .cardWidth(null)
        .build();

    var result = (RcsOutboundCarouselContent) RcsContentMapper.toRcsMessageContent(content);

    Assertions.assertNull(result.getCardWidth());
  }

  @Test
  @DisplayName("CAROUSEL - contents null이면 빈 리스트 반환 (NPE 없음)")
  void toRcsMessageContent_Carousel_NullContents() {
    var content = RcsContent.builder()
        .type(RcsContentType.CAROUSEL.name())
        .contents(null)
        .build();

    var result = (RcsOutboundCarouselContent) RcsContentMapper.toRcsMessageContent(content);

    Assertions.assertNotNull(result.getContents());
    Assertions.assertTrue(result.getContents().isEmpty());
  }

  @Test
  @DisplayName("CAROUSEL - 복수 contents 올바르게 매핑")
  void toRcsMessageContent_Carousel_WithContents() {
    var carouselContent1 = new RcsCarouselContent("제목1", "설명1", null, null);
    var carouselContent2 = new RcsCarouselContent("제목2", "설명2", null, null);
    var content = RcsContent.builder()
        .type(RcsContentType.CAROUSEL.name())
        .contents(List.of(carouselContent1, carouselContent2))
        .build();

    var result = (RcsOutboundCarouselContent) RcsContentMapper.toRcsMessageContent(content);

    Assertions.assertEquals(2, result.getContents().size());
    Assertions.assertEquals("제목1", result.getContents().get(0).getTitle());
    Assertions.assertEquals("제목2", result.getContents().get(1).getTitle());
  }

  // ── toMedia ─────────────────────────────────────────────────────────────────

  @Test
  @DisplayName("toMedia(RcsCardContentMedia) - null 입력 → null 반환")
  void toMedia_CardContentMedia_Null() {
    Assertions.assertNull(RcsContentMapper.toMedia((RcsCardContentMedia) null));
  }

  @Test
  @DisplayName("toMedia(RcsCardContentMedia) - file/thumbnail/height 올바르게 매핑")
  void toMedia_CardContentMedia_MapsCorrectly() {
    var media = new RcsCardContentMedia(
        new RcsContent.RcsFile("https://example.com/card.jpg"),
        new RcsContent.RcsThumbnail("https://example.com/thumb.jpg"),
        "TALL"
    );

    var result = RcsContentMapper.toMedia(media);

    Assertions.assertNotNull(result);
    Assertions.assertEquals("https://example.com/card.jpg", result.getFile().getUrl());
    Assertions.assertEquals("https://example.com/thumb.jpg", result.getThumbnail().getUrl());
    Assertions.assertEquals(RcsHeight.TALL, result.getHeight());
  }

  @Test
  @DisplayName("toMedia(RcsCardCarouselMedia) - null 입력 → null 반환")
  void toMedia_CardCarouselMedia_Null() {
    Assertions.assertNull(RcsContentMapper.toMedia((RcsCardCarouselMedia) null));
  }

  @Test
  @DisplayName("toMedia(RcsCardCarouselMedia) - file/thumbnail/height 올바르게 매핑")
  void toMedia_CardCarouselMedia_MapsCorrectly() {
    var media = new RcsCardCarouselMedia(
        new RcsContent.RcsFile("https://example.com/carousel.jpg"),
        new RcsContent.RcsThumbnail("https://example.com/thumb.jpg"),
        "SHORT"
    );

    var result = RcsContentMapper.toMedia(media);

    Assertions.assertNotNull(result);
    Assertions.assertEquals("https://example.com/carousel.jpg", result.getFile().getUrl());
    Assertions.assertEquals("https://example.com/thumb.jpg", result.getThumbnail().getUrl());
    Assertions.assertEquals(RcsHeight.SHORT, result.getHeight());
  }

  @Test
  @DisplayName("CARD - content media의 thumbnail null이어도 NPE 없이 변환")
  void toRcsMessageContent_Card_MediaWithNullThumbnail() {
    var media = new RcsCardContentMedia(
        new RcsContent.RcsFile("https://example.com/card.jpg"),
        null,
        "TALL"
    );
    var cardContent = new RcsCardContent("제목", "설명", media, null);
    var content = RcsContent.builder()
        .type(RcsContentType.CARD.name())
        .content(cardContent)
        .build();

    var result = (RcsOutboundCardContent) RcsContentMapper.toRcsMessageContent(content);

    Assertions.assertNotNull(result.getContent().getMedia());
    Assertions.assertNull(result.getContent().getMedia().getThumbnail());
  }
  
  // ── toRcsCardContent ─────────────────────────────────────────────────────────

  @Test
  @DisplayName("toRcsCardContent - null 입력 → 필드 전체 null (NPE 없음)")
  void toRcsCardContent_NullInput() {
    var result = RcsContentMapper.toRcsCardContent(null);

    Assertions.assertNotNull(result);
    Assertions.assertNull(result.getTitle());
    Assertions.assertNull(result.getDescription());
    Assertions.assertNull(result.getMedia());
  }

  @Test
  @DisplayName("toRcsCardContent - title/description 올바르게 매핑")
  void toRcsCardContent_MapsCorrectly() {
    var cardContent = new RcsCardContent("카드제목", "카드설명", null, null);

    var result = RcsContentMapper.toRcsCardContent(cardContent);

    Assertions.assertEquals("카드제목", result.getTitle());
    Assertions.assertEquals("카드설명", result.getDescription());
  }

  @Test
  @DisplayName("suggestion REPLY")
  void toRcsSuggestion_Reply() {
    var suggestion = new RcsSuggestion(RcsSuggestionType.REPLY, "답장", "reply-postback",
        null, null, null, null, null, null, null, null, null, null, null);

    var result = RcsContentMapper.toRcsSuggestion(suggestion);

    Assertions.assertInstanceOf(RcsReplySuggestion.class, result);
    var reply = (RcsReplySuggestion) result;
    Assertions.assertEquals("답장", reply.getText());
    Assertions.assertEquals("reply-postback", reply.getPostbackData());
  }

  @Test
  @DisplayName("suggestion OPEN_URL")
  void toRcsSuggestion_OpenUrl() {
    var suggestion = new RcsSuggestion(RcsSuggestionType.OPEN_URL, "링크", "url-postback",
        "https://example.com", "BROWSER", "FULL", null, null, null, null, null, null, null, null);

    var result = RcsContentMapper.toRcsSuggestion(suggestion);

    Assertions.assertInstanceOf(RcsOpenUrlSuggestion.class, result);
    var openUrl = (RcsOpenUrlSuggestion) result;
    Assertions.assertEquals("링크", openUrl.getText());
    Assertions.assertEquals("https://example.com", openUrl.getUrl());
  }

  @Test
  @DisplayName("suggestion OPEN_URL - application/webviewViewMode null이어도 NPE 없이 변환")
  void toRcsSuggestion_OpenUrl_NullApplicationAndWebviewViewMode() {
    var suggestion = new RcsSuggestion(RcsSuggestionType.OPEN_URL, "링크", "url-postback",
        "https://example.com", null, null, null, null, null, null, null, null, null, null);

    var result = RcsContentMapper.toRcsSuggestion(suggestion);

    Assertions.assertInstanceOf(RcsOpenUrlSuggestion.class, result);
    var openUrl = (RcsOpenUrlSuggestion) result;
    Assertions.assertNull(openUrl.getApplication());
    Assertions.assertNull(openUrl.getWebviewViewMode());
  }

  @Test
  @DisplayName("suggestion DIAL_PHONE")
  void toRcsSuggestion_DialPhone() {
    var suggestion = new RcsSuggestion(RcsSuggestionType.DIAL_PHONE, "전화", "phone-postback",
        null, null, null, "01012345678", null, null, null, null, null, null, null);

    var result = RcsContentMapper.toRcsSuggestion(suggestion);

    Assertions.assertInstanceOf(RcsDialPhoneSuggestion.class, result);
    Assertions.assertEquals("01012345678", ((RcsDialPhoneSuggestion) result).getPhoneNumber());
  }

  @Test
  @DisplayName("suggestion SHOW_LOCATION")
  void toRcsSuggestion_ShowLocation() {
    var suggestion = new RcsSuggestion(RcsSuggestionType.SHOW_LOCATION, "위치", "loc-postback",
        null, null, null, null, 37.5665, 126.9780, "서울시청", null, null, null, null);

    var result = RcsContentMapper.toRcsSuggestion(suggestion);

    Assertions.assertInstanceOf(RcsShowLocationSuggestion.class, result);
    var showLoc = (RcsShowLocationSuggestion) result;
    Assertions.assertEquals(37.5665, showLoc.getLatitude());
    Assertions.assertEquals(126.9780, showLoc.getLongitude());
    Assertions.assertEquals("서울시청", showLoc.getLabel());
  }

  @Test
  @DisplayName("suggestion REQUEST_LOCATION")
  void toRcsSuggestion_RequestLocation() {
    var suggestion = new RcsSuggestion(RcsSuggestionType.REQUEST_LOCATION, "위치요청", "req-postback",
        null, null, null, null, null, null, null, null, null, null, null);

    var result = RcsContentMapper.toRcsSuggestion(suggestion);

    Assertions.assertInstanceOf(RcsRequestLocationSuggestion.class, result);
    Assertions.assertEquals("위치요청", ((RcsRequestLocationSuggestion) result).getText());
  }

  @Test
  @DisplayName("suggestion CREATE_CALENDAR_EVENT")
  void toRcsSuggestion_CreateCalendarEvent() {
    var start = ZonedDateTime.now();
    var end = start.plusHours(1);
    var suggestion = new RcsSuggestion(RcsSuggestionType.CREATE_CALENDAR_EVENT, "일정추가", "cal-postback",
        null, null, null, null, null, null, null, start, end, "제목", "설명");

    var result = RcsContentMapper.toRcsSuggestion(suggestion);

    Assertions.assertInstanceOf(RcsCreateCalendarEventSuggestion.class, result);
    var calEvent = (RcsCreateCalendarEventSuggestion) result;
    Assertions.assertEquals("제목", calEvent.getTitle());
    Assertions.assertEquals("설명", calEvent.getDescription());
    Assertions.assertEquals(start.toOffsetDateTime(), calEvent.getStartTime());
    Assertions.assertEquals(end.toOffsetDateTime(), calEvent.getEndTime());
  }

  @Test
  @DisplayName("suggestion CREATE_CALENDAR_EVENT - startTime/endTime null이어도 NPE 없이 변환")
  void toRcsSuggestion_CreateCalendarEvent_NullTimes() {
    var suggestion = new RcsSuggestion(RcsSuggestionType.CREATE_CALENDAR_EVENT, "일정추가", "cal-postback",
        null, null, null, null, null, null, null, null, null, "제목", "설명");

    var result = RcsContentMapper.toRcsSuggestion(suggestion);

    Assertions.assertInstanceOf(RcsCreateCalendarEventSuggestion.class, result);
    var calEvent = (RcsCreateCalendarEventSuggestion) result;
    Assertions.assertNull(calEvent.getStartTime());
    Assertions.assertNull(calEvent.getEndTime());
  }
}