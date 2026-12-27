package br.com.daniela.enviocupons.infrastructure.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.http.HttpStatus;
import br.com.daniela.enviocupons.infrastructure.persistence.repository.AppUserJpaRepository;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(
            @Value("${APP_USERNAME}") String username,
            @Value("${APP_PASSWORD}") String password,
            PasswordEncoder passwordEncoder,
            AppUserJpaRepository users
    ) {
        if (username.isBlank()) {
            throw new IllegalStateException("APP_USERNAME deve estar configurado");
        }
        if (password.length() < 12) {
            throw new IllegalStateException("APP_PASSWORD deve ter pelo menos 12 caracteres");
        }

        String encodedPassword = passwordEncoder.encode(password);
        return requestedUsername -> {
            if (username.equals(requestedUsername)) {
                return User.withUsername(username)
                        .password(encodedPassword)
                        .roles("ADMIN")
                        .build();
            }
            return users.findById(requestedUsername)
                    .map(account -> User.withUsername(account.getUsername())
                            .password(account.getPasswordHash())
                            .roles("USER")
                            .build())
                    .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
        };
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        CookieCsrfTokenRepository csrfTokenRepository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        CsrfTokenRequestAttributeHandler csrfTokenRequestHandler = new CsrfTokenRequestAttributeHandler();

        http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/", "/index.html", "/styles.css", "/app.js", "/setup.html", "/setup.js", "/api/auth/csrf", "/api/auth/activate", "/login").permitAll()
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().permitAll()
                )
                .csrf(csrf -> csrf
                        .csrfTokenRepository(csrfTokenRepository)
                        .csrfTokenRequestHandler(csrfTokenRequestHandler)
                )
                .formLogin(Customizer.withDefaults())
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .exceptionHandling(exceptions -> exceptions
                        .defaultAuthenticationEntryPointFor(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                                request -> request.getServletPath().startsWith("/api/")
                        )
                )
                .headers(headers -> headers
                        .contentSecurityPolicy(csp -> csp.policyDirectives(
                                "default-src 'self'; script-src 'self'; style-src 'self'; " +
                                        "img-src 'self' data:; object-src 'none'; base-uri 'self'; frame-ancestors 'none'"
                        ))
                );

        return http.build();
    }
}
