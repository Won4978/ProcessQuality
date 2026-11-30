package com.processquality.config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
@Configuration
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // 관리자 URL은 ADMIN 권한만 허용한다. CSRF 보호는 유지한다.
        http.authorizeHttpRequests(auth -> auth
            .requestMatchers("/members/login", "/members/signup", "/css/**", "/error").permitAll()
            .requestMatchers("/admin/**", "/statistics", "/statistics/**").hasRole("ADMIN")
            .anyRequest().hasAnyRole("ADMIN", "WORKER"))
            .formLogin(form -> form.loginPage("/members/login")
                .loginProcessingUrl("/members/login").usernameParameter("userId")
                .defaultSuccessUrl("/", true).permitAll())
            .logout(logout -> logout.logoutUrl("/members/logout")
                .logoutSuccessUrl("/members/login?logout").invalidateHttpSession(true)
                .deleteCookies("JSESSIONID"));
        return http.build();
    }
}
