package com.hmg.notification.integration.api.admin.config;

import com.hmg.notification.integration.api.admin.interceptor.ProductOwnershipInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableConfigurationProperties(AdminSecurityProperties.class)
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

  private final AdminSecurityProperties adminSecurityProperties;

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(
            new ProductOwnershipInterceptor(adminSecurityProperties.adminProductId()))
        .addPathPatterns("/api/v1/admin/**");
  }
}