package com.example.api.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/// # @NotFutureYear
/// Validates that an Integer year is not greater than the current calendar year.
@Documented
@Constraint(validatedBy = NotFutureYearValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface NotFutureYear {
    String message() default "year must not be in the future";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
