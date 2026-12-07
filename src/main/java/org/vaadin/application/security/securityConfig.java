package org.vaadin.application.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.vaadin.application.databaseCommands;
import org.vaadin.application.views.loginView;

import com.vaadin.flow.spring.security.VaadinSecurityConfigurer;


@EnableWebSecurity 
@Configuration 
public class securityConfig{
    
    private final databaseCommands databaseCommands;

    securityConfig(databaseCommands databaseCommands) {
        this.databaseCommands = databaseCommands;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        //gives access to images and cssapplicationfolders for non signed in users
        http.authorizeHttpRequests(auth -> auth .requestMatchers("/images/**", "/styles/**", "/themes/**", "/*.css").permitAll());
        
        //builds the chain and sets the view to the login form
        return http.with(VaadinSecurityConfigurer.vaadin(), configurer -> {
            configurer.loginView(loginView.class);
        }).build();
    }

    //login form user check
    @Bean 
    AuthenticationProvider authenticationProvider() {
        //teels springto use my auth method
        return new AuthenticationProvider() {
            @Override
            public Authentication authenticate(Authentication authentication) throws AuthenticationException {
                String username = authentication.getName();
                String password = authentication.getCredentials().toString();

                try {
                    if (databaseCommands.userCheck(username, password)) {
                        return new UsernamePasswordAuthenticationToken(
                            username,
                            null,
                            java.util.Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))
                        );
                    }
                } catch (Exception e) {
                    System.out.println("An error occurred while checking user credentials: " + e.getMessage());
                }

                throw new BadCredentialsException("Invalid username or password");
            }

            @Override
            public boolean supports(Class<?> authentication) {
                return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
            }
        };
    }       
        
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}