
package com.arrivo.controller;

import com.arrivo.entity.User;
import com.arrivo.service.UserService;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:5173")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Register a new user
    @PostMapping
    public User registerUser(
            @RequestBody User user,
            @RequestParam(required = false) Long organizationId) {

        return userService.registerUser(user, organizationId);
    }

    // Get all users
    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('ORGANIZATION')")
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    // Get user by ID
    @GetMapping("/{id}")
    public User getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }

    // Get user by email
    @GetMapping("/email/{email}")
    public User getUserByEmail(@PathVariable String email) {
        return userService.getUserByEmail(email);
    }

    // Get users by role
    @GetMapping("/role/{role}")
    public List<User> getUsersByRole(@PathVariable String role) {
        return userService.getUsersByRole(role);
    }

    // Get users by organization
    @GetMapping("/organization/{organizationId}")
    public List<User> getUsersByOrganization(
            @PathVariable Long organizationId) {
        return userService.getUsersByOrganization(organizationId);
    }
}
