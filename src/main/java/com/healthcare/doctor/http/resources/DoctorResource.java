package com.healthcare.doctor.http.resources;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DoctorResource {

    private Long    id;
    private String  firstName;
    private String  lastName;
    private String  email;
    private String  phone;
    private String  specialty;
    private String  licenseNumber;
    private Boolean available;
}
