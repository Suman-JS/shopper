package com.sumanjs.shopper.modules.auth;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users", description = "APIs for managing user accounts")
public class AuthController {

  @GetMapping("/private")
  public String getHelloPrivate() {
    return "Hello world";
  }

  @GetMapping
  public String getHelloPublic() {
    return "Hello world";
  }
}
