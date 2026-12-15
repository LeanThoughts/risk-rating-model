package com.pfs.riskmodel.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

/**
 * Activiti's identity manager requires a {@link UserDetailsService}.
 * Sign-in is Microsoft Entra, so this bean is not used for login.
 */
@Configuration
public class ActivitiIdentityConfig {

    @Bean
    public UserDetailsService userDetailsService() {
        return new InMemoryUserDetailsManager();
    }
}
