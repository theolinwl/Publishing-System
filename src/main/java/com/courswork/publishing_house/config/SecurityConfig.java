package com.courswork.publishing_house.config;

import com.courswork.publishing_house.services.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService){
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // публичные страницы GET
                        .requestMatchers(HttpMethod.GET, "/", "/register", "/login", "/about", "/css/**", "/images/**").permitAll()
                        // публичные запросы POST
                        .requestMatchers(HttpMethod.POST, "/register").permitAll()
                        // роли
                        .requestMatchers(HttpMethod.GET, "/authors").authenticated()
                        .requestMatchers("/authors/**").hasAnyRole("ADMIN", "EMPLOYEE")
                        .requestMatchers(HttpMethod.GET, "/publications").authenticated()
                        .requestMatchers(HttpMethod.GET, "/publications/**").hasAnyRole("ADMIN", "EMPLOYEE")
                        .requestMatchers(HttpMethod.POST, "/publications/**").hasAnyRole("ADMIN", "EMPLOYEE", "AUTHOR")
                        .requestMatchers("/profile/mypublication/**").hasRole("AUTHOR")
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )

                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/profile")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/?logout")
                        .permitAll()
                )
                .headers(headers -> headers
                        // X-Content-Type-Options: nosniff
                        .contentTypeOptions(withDefaults())

                        // X-Frame-Options: DENY — никто не может вставить страницу в iframe
                        .frameOptions(frame -> frame.deny())

                        .referrerPolicy(ref -> ref.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER_WHEN_DOWNGRADE))

                        .contentSecurityPolicy(csp -> csp.policyDirectives(
                                "default-src 'self'; " +     // брать всё только с localhost
                                        "script-src 'self' 'unsafe-inline'; " + // разрешаем inline скрипты
                                        "style-src 'self' 'unsafe-inline'; " +  // inline стили тоже разрешаем
                                        "img-src 'self' data:;"                 // картинки только с локалки и data URI
                        ))
                )
                .exceptionHandling(ex -> ex
                        .accessDeniedPage("/error") // редирект на кастомную страницу ошибок
                );
        return http.build();
    }
}
