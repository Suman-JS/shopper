package com.sumanjs.shopper.common.decorators.validator;

import com.sumanjs.shopper.common.decorators.StrongPassword;

import jakarta.validation.ConstraintDeclarationException;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class StrongPasswordValidator implements ConstraintValidator<StrongPassword, String> {

  private int uppercase;
  private int lowercase;
  private int numbers;
  private int specialChars;
  private int minLength;
  private int maxLength;

  @Override
  public void initialize(StrongPassword annotation) {
    this.uppercase = annotation.uppercase();
    this.lowercase = annotation.lowercase();
    this.numbers = annotation.numbers();
    this.specialChars = annotation.specialChars();
    this.minLength = annotation.minLength();
    this.maxLength = annotation.maxLength();

    if (uppercase < 0
        || lowercase < 0
        || numbers < 0
        || specialChars < 0
        || minLength < 0
        || maxLength < minLength) {

      throw new ConstraintDeclarationException("Invalid StrongPassword configuration");
    }
  }

  @Override
  public boolean isValid(String password, ConstraintValidatorContext context) {
    // Use @NotBlank separately if null or blank values are forbidden.
    if (password == null) {
      return true;
    }

    int length = password.codePointCount(0, password.length());

    if (length < minLength || length > maxLength) {
      return false;
    }

    int upperCount = 0;
    int lowerCount = 0;
    int numberCount = 0;
    int specialCount = 0;

    for (int i = 0; i < password.length(); ) {
      int codePoint = password.codePointAt(i);
      i += Character.charCount(codePoint);

      if (Character.isUpperCase(codePoint)) {
        upperCount++;
      } else if (Character.isLowerCase(codePoint)) {
        lowerCount++;
      } else if (Character.isDigit(codePoint)) {
        numberCount++;
      } else if (!Character.isWhitespace(codePoint)
          && !Character.isSpaceChar(codePoint)
          && !Character.isLetterOrDigit(codePoint)) {
        specialCount++;
      }
    }

    return upperCount >= uppercase
        && lowerCount >= lowercase
        && numberCount >= numbers
        && specialCount >= specialChars;
  }
}
