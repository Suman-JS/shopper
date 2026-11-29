package com.sumanjs.shopper.common.decorators;

import com.sumanjs.shopper.common.decorators.validator.StrongPasswordValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = StrongPasswordValidator.class)
@Target({
  ElementType.FIELD,
  ElementType.PARAMETER,
  ElementType.METHOD,
  ElementType.ANNOTATION_TYPE,
  ElementType.RECORD_COMPONENT
})
@Retention(RetentionPolicy.RUNTIME)
public @interface StrongPassword {

  Class<?>[] groups() default {};

  int lowercase() default 1;

  int maxLength() default 255;

  String message() default
      "Password must contain at least {uppercase} uppercase, "
          + "{lowercase} lowercase, {numbers} number(s), and "
          + "{specialChars} special character(s), and be between "
          + "{minLength} and {maxLength} characters long";

  int minLength() default 8;

  int numbers() default 1;

  Class<? extends Payload>[] payload() default {};

  int specialChars() default 1;

  int uppercase() default 1;
}
