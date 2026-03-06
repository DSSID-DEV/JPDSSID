package com.dssid.dev.persistence.config.annotation.impl;

import com.dssid.dev.persistence.config.annotation.JPColumn;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class JPColumnValidate implements ConstraintValidator<JPColumn, Object> {

    private boolean isNullable = false;

    @Override
    public void initialize(JPColumn constraintAnnotation) {
        this.isNullable = constraintAnnotation.nullable();

    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        return value == null && isNullable;
    }
}
