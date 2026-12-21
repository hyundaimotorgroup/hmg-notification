package com.hmg.notification.backends.kakaotalk.model.nhn.template;

import com.hmg.notification.modules.csp.nhn.model.NhnCloudAbstractResponse;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Getter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class NhnCloudTemplateCategoryResponse extends NhnCloudAbstractResponse<List<TemplateCategory>> {

  private List<TemplateCategory> categories;

  @Override
  protected List<TemplateCategory> getBody() {
    return categories;
  }
}
