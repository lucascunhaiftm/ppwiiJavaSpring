package br.edu.iftm.meuAppSpringJava.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
public class AuthRestController {

    @GetMapping("/me")
    public Map<String, Object> getAuthenticatedUser(Authentication authentication) {
        // Este endpoint só é acessado se o Basic Auth passar
        return Map.of(
            "username", authentication.getName(),
            "roles", authentication.getAuthorities().stream()
                .map(auth -> auth.getAuthority())
                .collect(Collectors.toList())
        );
    }
}