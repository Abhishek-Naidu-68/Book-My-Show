package com.abhi_project.book_my_show.security.config;

import java.util.Base64;
import java.util.List;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;

import com.abhi_project.book_my_show.security.service.CustomUserDetailsService;
import com.abhi_project.book_my_show.user.entity.User;
import com.abhi_project.book_my_show.user.repository.UserRepository;
import com.nimbusds.jose.jwk.source.ImmutableSecret;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public AuthenticationManager authenticationManager(
            CustomUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(
                        userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return new ProviderManager(provider);
    }

    @Bean
    public SecretKey jwtSecretKey(
            @Value("${app.jwt.secret}") String secret) {

        byte[] decodedKey =
                Base64.getDecoder().decode(secret);

        if (decodedKey.length < 32) {

            throw new IllegalArgumentException(
                    "JWT secret must contain at least 32 bytes");
        }

        return new SecretKeySpec(
                decodedKey,
                "HmacSHA256");
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey secretKey) {

        return new NimbusJwtEncoder(
                new ImmutableSecret<>(secretKey));
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey secretKey) {

        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        decoder.setJwtValidator(
                JwtValidators.createDefaultWithIssuer(
                        "book-my-show"));

        return decoder;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            UserRepository userRepository) throws Exception {

        http

            .csrf(AbstractHttpConfigurer::disable)

            .formLogin(AbstractHttpConfigurer::disable)

            .httpBasic(AbstractHttpConfigurer::disable)

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS)
            )

            .authorizeHttpRequests(auth -> auth

                // Public authentication endpoints

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/auth/register",
                    "/api/auth/login"
                ).permitAll()

                // Public discovery endpoints

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/cities/**",
                    "/api/movies/**",
                    "/api/theatres/**",
                    "/api/screens/**",
                    "/api/seats/**",
                    "/api/shows/**"
                ).permitAll()

                // Administrator endpoints

                .requestMatchers(
                    "/api/admin/**",
                    "/api/health/**"
                ).hasRole("ADMIN")

                // Administrator modification operations

                .requestMatchers(
                    "/api/cities/**",
                    "/api/movies/**",
                    "/api/theatres/**",
                    "/api/screens/**",
                    "/api/seats/**",
                    "/api/shows/**"
                ).hasRole("ADMIN")

                // User profile endpoints

                .requestMatchers(
                    "/api/users/me",
                    "/api/users/me/**"
                ).authenticated()

                // User administration

                .requestMatchers(
                    "/api/users/**"
                ).hasRole("ADMIN")

                // Booking endpoints

                .requestMatchers(
                    "/api/bookings",
                    "/api/bookings/**"
                ).hasRole("CUSTOMER")

                // Payment endpoints

                .requestMatchers(
                    "/api/payments",
                    "/api/payments/**"
                ).hasRole("CUSTOMER")

                // Cancellation and refund endpoints

                .requestMatchers(
                    "/api/cancellations",
                    "/api/cancellations/**"
                ).hasRole("CUSTOMER")

                .requestMatchers(
                    HttpMethod.GET,
        "/api/tickets",
                    "/api/tickets/**"
                ).hasRole("CUSTOMER")

                // Reject unconfigured endpoints

                .anyRequest().denyAll()
            )

            .oauth2ResourceServer(oauth -> oauth

                .jwt(jwt -> jwt

                    .jwtAuthenticationConverter(token -> {

                        User user = userRepository
                                .findByEmailIgnoreCase(
                                        token.getSubject())
                                .orElseThrow(() ->
                                    new BadCredentialsException(
                                        "Invalid account"));

                        if (!user.isActive()) {

                            throw new BadCredentialsException(
                                    "Account is inactive");
                        }

                        Number tokenUserId =
                                token.getClaim("userId");

                        if (tokenUserId == null
                                || tokenUserId.longValue()
                                    != user.getId().longValue()) {

                            throw new BadCredentialsException(
                                    "Invalid token identity");
                        }

                        return new JwtAuthenticationToken(
                                token,
                                List.of(
                                    new SimpleGrantedAuthority(
                                        "ROLE_"
                                        + user.getRole().name())
                                ),
                                user.getEmail());
                    })
                )
            );

        return http.build();
    }
}