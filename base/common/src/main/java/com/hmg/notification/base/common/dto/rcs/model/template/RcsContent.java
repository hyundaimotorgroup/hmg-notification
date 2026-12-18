package com.hmg.notification.base.common.dto.rcs.model.template;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsContentType;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsSuggestionType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.ZonedDateTime;
import java.util.List;
import lombok.Builder;
import org.hibernate.validator.constraints.Length;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public record RcsContent(
    @NotBlank(message = "{type} must be given")
    @Enum(message = "{type} must be one of (TEXT, FILE, CARD, CAROUSEL)", clazz = RcsContentType.class)
    String type,
    @Length(max = 3072, message = "{text} of locale must be smaller than 3072")
    String text,
    @Valid
    RcsFile file,
    @Valid
    RcsThumbnail thumbnail,
    String orientation,
    String alignment,
    @Valid
    RcsCardContent content,
    String cardWidth,
    @Valid
    List<RcsCarouselContent> contents,
    @Valid
    @Size(message = "Number of {suggestions} must be between 0 to 11", max = 11)
    List<RcsSuggestion> suggestions
) {

  public record RcsCardContentMedia(
      @Valid
      RcsFile file,
      @Valid
      RcsThumbnail thumbnail,
      String height
  ) {

  }

  public record RcsThumbnail(
      @Length(max = 2048, message = "{url} of locale must be smaller than 2048")
      String url
  ) {

  }

  public record RcsSuggestion(
      RcsSuggestionType type,
      @Length(max = 25, message = "{text} of locale must be smaller than 25")
      String text,
      @Length(max = 2048, message = "{postbackData} of locale must be smaller than 2048")
      String postbackData,
      @Length(max = 2048, message = "{url} of locale must be smaller than 2048")
      String url,
      String application,
      String webviewViewMode,
      String phoneNumber,
      @DecimalMin(value = "-90.0", message = "{latitude} must be between -90 and 90")
      @DecimalMax(value = "90.0", message = "{latitude} must be between -90 and 90")
      Double latitude,
      @DecimalMin(value = "-180.0", message = "{longitude} must be between -180 and 180")
      @DecimalMax(value = "180.0", message = "{longitude} must be between -180 and 180")
      Double longitude,
      @Length(max = 100, message = "{label} of locale must be smaller than 100")
      String label,
      ZonedDateTime startTime,
      ZonedDateTime endTime,
      @Length(max = 100, message = "{title} of locale must be smaller than 100")
      String title,
      @Length(max = 500, message = "{description} of locale must be smaller than 500")
      String description
  ) {

  }

  public record RcsCardContent(
      @Length(max = 200, message = "{title} of locale must be smaller than 200")
      String title,
      @Length(max = 2000, message = "{description} of locale must be smaller than 2000")
      String description,
      @Valid
      RcsCardContentMedia media,
      @Valid
      @Size(message = "Number of {suggestions} must be between 0 to 4", max = 4)
      List<RcsSuggestion> suggestions
  ) {

  }

  public record RcsCarouselContent(
      @Length(max = 200, message = "{title} of locale must be smaller than 200")
      String title,
      @Length(max = 2000, message = "{description} of locale must be smaller than 2000")
      String description,
      @Valid
      RcsCardCarouselMedia media,
      @Valid
      @Size(message = "Number of {suggestions} must be between 0 to 4", max = 4)
      List<RcsSuggestion> suggestions
  ) {

  }

  public record RcsCardCarouselMedia(
      @Valid
      RcsFile file,
      @Valid
      RcsThumbnail thumbnail,
      String height
  ) {

  }

  public record RcsFile(
      @Length(max = 2048, message = "{url} of locale must be smaller than 2048")
      String url
  ) {

  }

}
