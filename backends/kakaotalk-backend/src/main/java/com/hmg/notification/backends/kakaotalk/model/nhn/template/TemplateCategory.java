package com.hmg.notification.backends.kakaotalk.model.nhn.template;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class TemplateCategory {

  private String name;
  private List<TemplateSubCategory> subCategories;

  @AllArgsConstructor
  @NoArgsConstructor
  @Getter
  @Setter
  @ToString
  public static class TemplateSubCategory {

    private String code;
    private String name;
    private String groupName;
    private String inclusion;
    private String exclusion;
  }
}
