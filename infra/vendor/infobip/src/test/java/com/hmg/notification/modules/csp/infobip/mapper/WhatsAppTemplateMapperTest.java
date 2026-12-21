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
import com.infobip.model.WhatsAppAuthenticationFooterApiData;
import com.infobip.model.WhatsAppAuthenticationTemplateStructureApiData;
import com.infobip.model.WhatsAppBodyApiData;
import com.infobip.model.WhatsAppCardApiData;
import com.infobip.model.WhatsAppCarouselApiData;
import com.infobip.model.WhatsAppCopyCodeButtonApiData;
import com.infobip.model.WhatsAppCopyCodeDefaultButtonApiData;
import com.infobip.model.WhatsAppDefaultTemplateStructureApiData;
import com.infobip.model.WhatsAppFooterApiData;
import com.infobip.model.WhatsAppTextHeaderApiData;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class WhatsAppTemplateMapperTest {

  private static final String HEADER_TEXT = "header text";
  private static final String HEADER_EXAMPLE = "example";
  private static final String BODY_TEXT = "body text {{1}}";
  private static final List<String> BODY_EXAMPLES = List.of("example");
  private static final String FOOTER_TEXT = "footer text";
  private static final String BUTTON_TEXT = "button text";
  private static final String BUTTON_EXAMPLE = "example";

  @Test
  void toWhatsAppTemplateStructure() {
    WhatsAppDefaultTemplateStructureApiData apiData = new WhatsAppDefaultTemplateStructureApiData()
        .header(new WhatsAppTextHeaderApiData()
            .text(HEADER_TEXT)
            .example(HEADER_EXAMPLE))
        .body(new WhatsAppBodyApiData()
            .text(BODY_TEXT)
            .examples(BODY_EXAMPLES))
        .footer(new WhatsAppFooterApiData()
            .text(FOOTER_TEXT))
        .buttons(List.of(new WhatsAppCopyCodeDefaultButtonApiData()
            .text(BUTTON_TEXT)
            .example(BUTTON_EXAMPLE)))
        .carousel(new WhatsAppCarouselApiData()
            .cards(List.of(new WhatsAppCardApiData()
                .body(new WhatsAppBodyApiData()
                    .text(BODY_TEXT)
                    .examples(BODY_EXAMPLES)))));

    var structure = WhatsAppTemplateMapper.toWhatsAppTemplateStructure(apiData);

    Assertions.assertEquals(HEADER_TEXT, structure.header().text());
    Assertions.assertEquals(HEADER_EXAMPLE, structure.header().example());
    Assertions.assertEquals(WhatsAppTemplateHeaderFormat.TEXT, structure.header().format());

    Assertions.assertEquals(BODY_TEXT, structure.body().text());
    Assertions.assertEquals(BODY_EXAMPLES, structure.body().examples());

    Assertions.assertEquals(FOOTER_TEXT, structure.footer().text());

    Assertions.assertEquals(BUTTON_TEXT, structure.buttons().getFirst().text());
    Assertions.assertEquals(BUTTON_EXAMPLE, structure.buttons().getFirst().example());

    Assertions.assertEquals(BODY_TEXT, structure.carousel().cards().getFirst().body().text());
    Assertions.assertEquals(BODY_EXAMPLES, structure.carousel().cards().getFirst().body().examples());
  }

  @Test
  void toWhatsAppDefaultTemplateStructureApiData() {
    WhatsAppTemplateStructure structure = WhatsAppTemplateStructure.builder()
        .header(WhatsAppTemplateHeader.builder()
            .format(WhatsAppTemplateHeaderFormat.TEXT)
            .text(HEADER_TEXT)
            .example(HEADER_EXAMPLE)
            .build())
        .body(WhatsAppTemplateBody.builder()
            .text(BODY_TEXT)
            .examples(BODY_EXAMPLES)
            .build())
        .footer(WhatsAppTemplateFooter.builder()
            .text(FOOTER_TEXT)
            .build())
        .buttons(List.of(WhatsAppTemplateButton.builder()
            .type(WhatsAppTemplateButtonType.COPY_CODE)
            .text(BUTTON_TEXT)
            .example(BUTTON_EXAMPLE)
            .build()))
        .carousel(WhatsAppTemplateCarousel.builder()
            .cards(List.of(WhatsAppTemplateCarouselCard.builder()
                .body(WhatsAppTemplateBody.builder()
                    .text(BODY_TEXT)
                    .examples(BODY_EXAMPLES)
                    .build())
                .build()))
            .build())
        .build();

    var structureApiData = WhatsAppTemplateMapper.toWhatsAppDefaultTemplateStructureApiData(structure);

    var header = (WhatsAppTextHeaderApiData) structureApiData.getHeader();
    var body = structureApiData.getBody();
    var footer = structureApiData.getFooter();
    var button = (WhatsAppCopyCodeDefaultButtonApiData) structureApiData.getButtons().getFirst();
    var carouselBody = structureApiData.getCarousel().getCards().getFirst().getBody();

    Assertions.assertEquals(HEADER_TEXT, header.getText());
    Assertions.assertEquals(HEADER_EXAMPLE, header.getExample());
    Assertions.assertEquals(WhatsAppTemplateHeaderFormat.TEXT.name(), header.getFormat().name());

    Assertions.assertEquals(BODY_TEXT, body.getText());
    Assertions.assertEquals(BODY_EXAMPLES, body.getExamples());

    Assertions.assertEquals(FOOTER_TEXT, footer.getText());

    Assertions.assertEquals(BUTTON_TEXT, button.getText());
    Assertions.assertEquals(BUTTON_EXAMPLE, button.getExample());

    Assertions.assertEquals(BODY_TEXT, carouselBody.getText());
    Assertions.assertEquals(BODY_EXAMPLES, carouselBody.getExamples());
  }

  @Test
  void toWhatsAppTemplateStructure_authentication() {
    var apiData = new WhatsAppAuthenticationTemplateStructureApiData()
        .body(new WhatsAppAuthenticationBodyApiData().addSecurityRecommendation(true))
        .footer(new WhatsAppAuthenticationFooterApiData().codeExpirationMinutes(5))
        .buttons(List.of(new WhatsAppCopyCodeButtonApiData()));

    var structure = WhatsAppTemplateMapper.toWhatsAppTemplateStructure(apiData);

    Assertions.assertTrue(structure.body().addSecurityRecommendation());
    Assertions.assertEquals(5, structure.footer().codeExpirationMinutes());
    Assertions.assertEquals("COPY_CODE", structure.buttons().getFirst().otpType());
  }

  @Test
  void toWhatsAppAuthenticationTemplateStructureApiData() {
    var structure = WhatsAppTemplateStructure.builder()
        .body(WhatsAppTemplateBody.builder().addSecurityRecommendation(true).build())
        .footer(WhatsAppTemplateFooter.builder().codeExpirationMinutes(5).build())
        .buttons(List.of(WhatsAppTemplateButton.builder().otpType("ONE_TAP").build()))
        .build();

    var apiData = WhatsAppTemplateMapper.toWhatsAppAuthenticationTemplateStructureApiData(structure);

    Assertions.assertTrue(apiData.getBody().getAddSecurityRecommendation());
    Assertions.assertEquals(5, apiData.getFooter().getCodeExpirationMinutes());
    Assertions.assertEquals("ONE_TAP", apiData.getButtons().getFirst().getOtpType().getValue());
  }
}