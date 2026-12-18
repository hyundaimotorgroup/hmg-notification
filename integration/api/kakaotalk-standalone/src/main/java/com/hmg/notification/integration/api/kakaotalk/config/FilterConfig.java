package com.hmg.notification.integration.api.kakaotalk.config;

import com.hmg.notification.base.common.config.FilterOrder;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FilterConfig {

  @Bean
  public FilterRegistrationBean<AccessLogFilter> accessLogFilter() {
    FilterRegistrationBean<AccessLogFilter> registrationBean = new FilterRegistrationBean<>();
    registrationBean.setFilter(new AccessLogFilter());
    registrationBean.setOrder(FilterOrder.ACCESS_LOG_FILTER);
    return registrationBean;
  }
}
