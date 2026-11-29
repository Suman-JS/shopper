package com.sumanjs.shopper.common.decorators;

import com.sumanjs.shopper.common.validators.PhoneNumberValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PhoneNumberValidator.class)
@Documented
public @interface ValidPhoneDetails {

  Class<?>[] groups() default {};

  String message() default "Invalid phone details.";

  Class<? extends Payload>[] payload() default {};
}
