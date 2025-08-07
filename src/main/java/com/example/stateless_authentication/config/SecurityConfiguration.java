package com.example.stateless_authentication.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfiguration
{
    @Autowired
    private AuthenticationFilter authenticationFilter;
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) {

        try
        {
            httpSecurity.csrf(csrfConfigurer -> csrfConfigurer.disable())
                    .formLogin(formLoginConfigurer -> formLoginConfigurer.disable())
                    .httpBasic(httpBasicConfigurer -> httpBasicConfigurer.disable())
                    .sessionManagement(sessionManagementConfigurer -> sessionManagementConfigurer
                            .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                    .authorizeHttpRequests(httpRequestsConfigurer -> httpRequestsConfigurer
                            .requestMatchers("/signIn", "/register", "/error")
                            .permitAll()
                            .anyRequest()
                            .authenticated())
                    .addFilterBefore(authenticationFilter, UsernamePasswordAuthenticationFilter.class);
            
            return httpSecurity.build();
        } catch(Exception e)
        {
            throw new RuntimeException(e);
        }
    }
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
    
}
