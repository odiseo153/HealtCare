package com.healthcare.appointment.http.validations;


import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

// shared/validation/UniqueEmail.java
@Documented
@Constraint(validatedBy = DoctorHasAppointmentValidator.class)
@Target({ ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
public @interface DoctorHasAppointment {
    String table();    // ← sin paréntesis en el nombre, sin default
    String message() default "That Entity aren't available because is deleted or doesn't exist";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}


