package com.hmg.notification.base.common.dto.whatsapp.model.communicate;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateHeaderFormat;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateLanguage;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateParameterButtonType;
import com.infobip.model.WhatsAppMessage;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;

public interface WhatsAppSendParameter {

  Content content();

  interface Content {

    TemplateData templateData();

  }

  interface TemplateData {

    Body body();

    Header header();

    List<? extends Button> buttons();

    Carousel carousel();

    LimitedTimeOffer limitedTimeOffer();

  }

  interface Body {

    List<String> placeholders();

  }

  interface Header {

    WhatsAppTemplateHeaderFormat type();

    String placeholder();

    String mediaUrl();

    String filename();

    Double latitude();

    Double longitude();

  }

  interface Button {

    WhatsAppTemplateParameterButtonType type();

    String parameter();

    String flowToken();

    Map<String, Object> data();

    String thumbnailProductRetailerId();

    List<? extends Section> sections();

  }

  interface Carousel {

    List<? extends Card> cards();

  }

  interface LimitedTimeOffer {

    ZonedDateTime expirationTime();

  }

  interface Section {

    String title();

    List<String> productRetailerIds();

  }

  interface Card {

    Header header();

    Body body();

    List<? extends Button> buttons();

  }

  WhatsAppMessage toInfobipRequest(String from, String to, String templateName, WhatsAppTemplateLanguage language);

}
