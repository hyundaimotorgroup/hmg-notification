package com.hmg.notification.base.domain.admin.product;

import static org.junit.jupiter.api.Assertions.assertEquals;

//@Slf4j
//@DataJpaTest
//@AutoConfigureTestDatabase
//@ActiveProfiles("embed")
//@Import({AuroraConfig.class, ProductService.class})
public class ProductServiceTest {
//
//  private final ProductService productService;
//  private final EntityManager entityManager;
//
//  public ProductServiceTest(
//      @Autowired final ProductService productService,
//      @Autowired final EntityManager entityManager,
//      @Value("${spring.profiles.active}") final String activeProfiles) {
//    this.productService = productService;
//    this.entityManager = entityManager;
//  }
//
//  @Test
//  public void createTest_Success() throws AdminException {
//    // given
//    var createProduct =
//        CreateProductDto.builder().name("test_product").phase(PhaseType.DEV).build();
//
//    // when
//    var result = productService.create(createProduct);
//    log.info("Result: {}", result);
//
//    // then
//    var builder = entityManager.getCriteriaBuilder();
//
//    var productCountQuery = builder.createQuery(Long.class);
//    var productRoot = productCountQuery.from(ProductEntity.class);
//    productCountQuery.select(builder.count(productRoot));
//    assertEquals(1L, entityManager.createQuery(productCountQuery).getSingleResult());

    //    var quotaCountQuery = builder.createQuery(Long.class);
    //    var quotaRoot = quotaCountQuery.from(QuotaEntity.class);
    //    quotaCountQuery.select(builder.count(quotaRoot));
    //    assertEquals(1L, entityManager.createQuery(quotaCountQuery).getSingleResult());
//  }
}
