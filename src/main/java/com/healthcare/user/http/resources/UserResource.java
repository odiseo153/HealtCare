package com.healthcare.user.http.resources;

import com.healthcare.user.domain.entities.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResource {

    private Long id;
    private String email;
    private User.Role role;
    private Boolean enabled;
}
