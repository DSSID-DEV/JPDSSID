package com.dssid.dev.persistence.config.annotation;

import com.dssid.dev.persistence.config.annotation.impl.JPColumnValidate;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Target(ElementType.FIELD)
@Constraint(validatedBy = JPColumnValidate.class)
@Retention(RetentionPolicy.RUNTIME)
public @interface JPColumn {
    String name() default "";
    boolean nullable() default false;
    String message() default "O campo é Obrigatório!";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
