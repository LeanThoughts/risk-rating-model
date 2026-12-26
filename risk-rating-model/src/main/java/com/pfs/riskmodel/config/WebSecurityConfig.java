package com.pfs.riskmodel.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;

@Slf4j
@Configuration
@EnableWebSecurity
public class WebSecurityConfig extends WebSecurityConfigurerAdapter {

    @Value("${app.entra.logout-success-url}")
    private String logoutSuccessUrl;

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                .csrf().disable()
                .headers().frameOptions().disable()
                .and()
                .authorizeRequests()
                .antMatchers(
                        "/api/riskEvaluationSummary/**",
                        "/api/riskModelPDF/**",
                        "/api/riskModel",
                        "/login/**",
                        "/oauth2/**",
                        "/webjars/**",
                        "/error**").permitAll()
                .anyRequest().authenticated()
                .and()
                .oauth2Login()
                .loginPage("/oauth2/authorization/azure")
                .defaultSuccessUrl("/index.html", true)
                .failureHandler((request, response, exception) -> {
                    log.error("Entra login failed for {}: {}", request.getRequestURL(), exception.getMessage(), exception);
                    response.sendRedirect(request.getContextPath() + "/error");
                })
                .and()
                .logout()
                .logoutSuccessUrl(logoutSuccessUrl)
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID");
    }
}
