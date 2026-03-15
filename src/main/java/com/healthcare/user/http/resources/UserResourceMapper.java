package com.healthcare.user.http.resources;

import com.healthcare.user.domain.entities.User;
import org.springframework.stereotype.Component;
import org.springframework.data.domain.Page;

@Component
public class UserResourceMapper {

    public UserResource toResource(User user) {
        return UserResource.builder()
                .id(user.getId())
                .email(user.getEmail())
                .role(user.getRole())
                .enabled(user.getEnabled())
                .build();
    }

    public Page<UserResource> toResourcePage(Page<User> users) {
        return users.map(this::toResource);
    }
}
