package com.sumanjs.shopper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class ShopperApplicationTests {

  @Autowired private ApplicationContext applicationContext;

  @Autowired private Environment environment;

  @Test
  void applicationContextStarts() {
    assertThat(applicationContext.getBean(ShopperApplication.class)).isNotNull();
  }

  @Test
  void testProfileIsActive() {
    assertThat(environment.getActiveProfiles()).contains("test");
  }

  @Test
  void applicationNameIsConfigured() {
    assertThat(environment.getProperty("spring.application.name")).isEqualTo("shopper");
  }
}
