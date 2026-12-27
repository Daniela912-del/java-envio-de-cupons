package br.com.daniela.enviocupons.infrastructure.web.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    @GetMapping("/api/auth/csrf")
    public CsrfResponse csrfToken(CsrfToken csrfToken) {
        return new CsrfResponse(csrfToken.getHeaderName(), csrfToken.getToken());
    }

    @GetMapping("/api/auth/me")
    public AuthResponse currentUser(Authentication authentication) {
        boolean administrator = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        return new AuthResponse(authentication.getName(), administrator);
    }

    public record CsrfResponse(String headerName, String token) {
    }

    public record AuthResponse(String username, boolean administrator) {
    }
}
