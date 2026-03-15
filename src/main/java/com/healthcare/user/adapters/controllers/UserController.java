
package com.healthcare.user.adapters.controllers;

import com.healthcare.user.domain.entities.User;
import com.healthcare.user.domain.services.CreateUserService;
import com.healthcare.user.domain.services.DeleteUserService;
import com.healthcare.user.domain.services.FindByIdUserService;
import com.healthcare.user.domain.services.ListUsersService;
import com.healthcare.user.domain.services.UpdateUserService;
import com.healthcare.user.http.requests.StoreUserRequest;
import com.healthcare.user.http.resources.UserResource;
import com.healthcare.user.http.resources.UserResourceMapper;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "user management")
public class UserController {

    private final UserResourceMapper mapper;
    private final PasswordEncoder passwordEncoder;
    private final ListUsersService listUsersService;
    private final FindByIdUserService findByIdUserService;
    private final CreateUserService createUserService;
    private final UpdateUserService updateUserService;
    private final DeleteUserService deleteUserService;

    @GetMapping
    public ResponseEntity<Page<UserResource>> getAll(
            @PageableDefault(size = 10, page = 0, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<User> users = listUsersService.getAll(pageable);
        Page<UserResource> response = mapper.toResourcePage(users);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResource> getById(@PathVariable Long id) {
        User user = findByIdUserService.find(id);
        UserResource response = mapper.toResource(user);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/hash")
    public String hashPassword(@RequestParam String password) {
        return passwordEncoder.encode(password);
    }

    @PostMapping
    public ResponseEntity<UserResource> create(@Valid @RequestBody StoreUserRequest request) {
        User user = User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(request.role())
                .enabled(true)
                .build();

        UserResource response = mapper.toResource(createUserService.create(user));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResource> update(
            @PathVariable Long id,
            @Valid @RequestBody StoreUserRequest request) {
        User user = User.builder()
                .email(request.email())
                .password(request.password())
                .role(request.role())
                .enabled(true)
                .build();

        UserResource response = mapper.toResource(updateUserService.update(id, user));
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        deleteUserService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
