package com.gpapak01.barbershop.controller;

import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class MeController {

    @GetMapping("/me")
    public Map<String, String> getCurrentUser(Authentication authentication) {
        // Use the database role, ignoring any other framework authorities.
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            String name = authority.getAuthority();
            if (name.startsWith("ROLE_")) {
                return Map.of("username", authentication.getName(),
                        "role", name.substring("ROLE_".length()));
            }
        }
        throw new IllegalStateException("Authenticated user has no role");
    }
}
