package com.sumanjs.shopper.common.validators;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber.PhoneNumber;
import com.sumanjs.shopper.common.decorators.ValidPhoneDetails;
import com.sumanjs.shopper.common.interfaces.PhoneDetails;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PhoneNumberValidator implements ConstraintValidator<ValidPhoneDetails, PhoneDetails> {

  private final PhoneNumberUtil phoneUtil = PhoneNumberUtil.getInstance();

  @Override
  public boolean isValid(PhoneDetails details, ConstraintValidatorContext context) {

    if (details == null) {
      return true;
    }

    String countryCode = details.getCountryCode();
    String phoneNumber = details.getPhoneNumber();

    boolean hasCountryCode = countryCode != null && !countryCode.isBlank();
    boolean hasPhoneNumber = phoneNumber != null && !phoneNumber.isBlank();

    if (!hasCountryCode && !hasPhoneNumber) {
      return true;
    }

    if (hasCountryCode != hasPhoneNumber) {
      return addError(
          context,
          hasCountryCode ? "phoneNumber" : "countryCode",
          "Country code and phone number must be provided together.");
    }

    if (countryCode == null || phoneNumber == null) {
      return true;
    }

    if (!countryCode.matches("^\\+[1-9]\\d{0,3}$")) {
      return addError(context, "countryCode", "Invalid country calling code.");
    }

    try {
      int code = Integer.parseInt(countryCode.substring(1));

      String region = phoneUtil.getRegionCodeForCountryCode(code);

      if (region == null || region.equals(PhoneNumberUtil.REGION_CODE_FOR_NON_GEO_ENTITY)) {
        return addError(context, "countryCode", "Unsupported country calling code.");
      }

      PhoneNumber parsedNumber = phoneUtil.parse(phoneNumber, region);

      if (parsedNumber.getCountryCode() != code) {
        return addError(context, "countryCode", "Phone number does not match the country code.");
      }

      if (!phoneUtil.isValidNumberForRegion(parsedNumber, region)) {
        return addError(context, "phoneNumber", "Invalid phone number for the selected country.");
      }

      return true;

    } catch (NumberParseException | NumberFormatException ex) {
      return addError(context, "phoneNumber", "Invalid phone number.");
    }
  }

  private boolean addError(ConstraintValidatorContext context, String field, String message) {

    context.disableDefaultConstraintViolation();

    context
        .buildConstraintViolationWithTemplate(message)
        .addPropertyNode(field)
        .addConstraintViolation();

    return false;
  }
}
