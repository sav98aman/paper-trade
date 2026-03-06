package com.papertrade.config;
import com.papertrade.service.UserDetailsServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
@Configuration @RequiredArgsConstructor
public class SecurityConfig {
    private final UserDetailsServiceImpl userDetailsService;
    @Bean public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(a->a
                .requestMatchers("/auth/**","/css/**","/js/**","/ws/**","/api/v1/instruments/search").permitAll()
                .anyRequest().authenticated())
            .formLogin(f->f.loginPage("/auth/login").loginProcessingUrl("/auth/login")
                .defaultSuccessUrl("/dashboard",true).failureUrl("/auth/login?error=true").permitAll())
            .logout(l->l.logoutUrl("/auth/logout").logoutSuccessUrl("/auth/login?logout=true").permitAll())
            .csrf(c->c.ignoringRequestMatchers("/api/**","/ws/**"));
        return http.build();
    }
    @Bean public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
    @Bean public AuthenticationManager authenticationManager(AuthenticationConfiguration c) throws Exception { return c.getAuthenticationManager(); }
}
