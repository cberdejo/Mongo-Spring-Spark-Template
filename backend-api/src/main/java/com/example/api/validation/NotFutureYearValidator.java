package com.example.api.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.Year;

/// # NotFutureYearValidator
/// Returns true if the value is null or <= current year.
public class NotFutureYearValidator implements ConstraintValidator<NotFutureYear, Integer> {
    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        if (value == null) return true; // let @NotNull handle null if needed
        int current = Year.now().getValue();
        return value <= current;
    }
}
