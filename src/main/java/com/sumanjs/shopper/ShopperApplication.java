package com.sumanjs.shopper;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ShopperApplication {

  public static void main(String[] args) {
    SpringApplication.run(ShopperApplication.class, args);
  }
}
