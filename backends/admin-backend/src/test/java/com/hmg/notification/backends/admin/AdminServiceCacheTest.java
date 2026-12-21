package com.hmg.notification.backends.admin;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.common.cache.CacheConfig;
import com.hmg.notification.base.common.cache.CaffeineCacheProperties;
import com.hmg.notification.base.common.dto.admin.service.AdminServiceInterface;
import com.hmg.notification.base.domain.admin.applications.email.EmailApplicationService;
import com.hmg.notification.base.domain.admin.applications.kakaotalk.KakaotalkApplicationService;
import com.hmg.notification.base.domain.admin.applications.push.PushApplicationService;
import com.hmg.notification.base.domain.admin.applications.sms.SmsApplicationService;
import com.hmg.notification.base.domain.admin.billings.BillingHistoryService;
import com.hmg.notification.base.domain.admin.billings.BillingKeyService;
import com.hmg.notification.base.domain.admin.payer.VendorPayerService;
import com.hmg.notification.base.domain.admin.product.ProductService;
import com.hmg.notification.base.domain.admin.product.model.dto.ProductDetailDto;
import com.hmg.notification.base.domain.admin.resource.owner.ResourceOwnerService;
import com.hmg.notification.base.domain.admin.resource.sector.ResourceSectorService;
import com.hmg.notification.base.domain.sms.record.SmsRecordService;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig(classes = {CacheConfig.class, AdminServiceCacheTest.Config.class})
@TestPropertySource(properties = {"caffeine.ttl-seconds=60", "caffeine.cache-size=100", "caffeine.long-ttl-seconds=3600"})
class AdminServiceCacheTest {

  @Autowired
  private AdminServiceInterface adminService;

  @MockitoBean
  private ProductService productService;

  @Test
  @DisplayName("getProductFromId - second call with same id is served from cache")
  void getProductFromId_returnsCachedResultOnSecondCall() {
    var productId = UUID.randomUUID();
    when(productService.getDetailFromId(productId))
        .thenReturn(ProductDetailDto.builder().productId(productId).build());

    adminService.getProductFromId(productId);
    adminService.getProductFromId(productId);

    verify(productService, times(1)).getDetailFromId(productId);
  }

  @Configuration
  @EnableConfigurationProperties(CaffeineCacheProperties.class)
  static class Config {

    @Bean
    AdminService adminService(ProductService productService) {
      return new AdminService(
          null, null, null,
          productService,
          mock(VendorPayerService.class),
          mock(PushApplicationService.class),
          mock(EmailApplicationService.class),
          mock(SmsApplicationService.class),
          mock(KakaotalkApplicationService.class),
          mock(ResourceSectorService.class),
          mock(NhnKtbAdminClient.class),
          mock(NhnSmsAdminClient.class),
          mock(BillingKeyService.class),
          mock(BillingHistoryService.class),
          mock(SmsRecordService.class),
          mock(ResourceOwnerService.class));
    }
  }
}