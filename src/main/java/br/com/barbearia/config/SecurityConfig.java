package br.com.barbearia.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filtro(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(a -> a
                .requestMatchers("/login", "/registro", "/css/**", "/error").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/barbeiro/**").hasRole("BARBEIRO")
                .requestMatchers("/cliente/**").hasRole("CLIENTE")
                .requestMatchers("/servicos/**").hasAnyRole("ADMIN", "BARBEIRO")
                .requestMatchers("/balcao/**").hasAnyRole("ADMIN", "BARBEIRO")
                .anyRequest().authenticated())
            .formLogin(f -> f
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .permitAll())
            .logout(l -> l
                .logoutSuccessUrl("/login?logout")
                .permitAll())
            .exceptionHandling(e -> e.accessDeniedPage("/acesso-negado"));
        return http.build();
    }
}