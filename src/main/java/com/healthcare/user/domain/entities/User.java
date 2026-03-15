package com.healthcare.user.domain.entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private Long id;
    private String email;
    private String password;
    private Role role;
    private Boolean enabled;


    public enum Role {
        ADMIN,
        DOCTOR,
        RECEPTIONIST
    }
}
