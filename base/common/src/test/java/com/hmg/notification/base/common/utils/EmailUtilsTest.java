package com.hmg.notification.base.common.utils;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class EmailUtilsTest {

  @Test
  void getDomainMethod_ShouldReturnDomain_success() {
    //given
    final var case1 = "from@example.com";
    final var case2 = "\"@@test@@\"@example.com";
    final var case3 = "example.com";
    final var case4 = "@example.com";

    //when
    var domain1 = EmailUtils.parseDomain(case1);
    var domain2 = EmailUtils.parseDomain(case2);
    var domain3 = EmailUtils.parseDomain(case3);
    var domain4 = EmailUtils.parseDomain(case4);

    //then
    final var result = "example.com";
    Assertions.assertThat(domain1).isEqualTo(result);
    Assertions.assertThat(domain2).isEqualTo(result);
    Assertions.assertThat(domain3).isEqualTo(result);
    Assertions.assertThat(domain4).isEqualTo(result);
  }

}
