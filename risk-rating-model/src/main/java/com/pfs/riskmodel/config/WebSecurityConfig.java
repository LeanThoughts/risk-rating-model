package com.pfs.riskmodel.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.web.access.channel.ChannelProcessingFilter;

@Slf4j
@Configuration
@EnableWebSecurity
public class WebSecurityConfig extends WebSecurityConfigurerAdapter {

    @Value("${app.entra.logout-success-url}")
    private String logoutSuccessUrl;

    @Autowired
    private Environment environment;

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        if (environment.acceptsProfiles("prdentra100")) {
            http.addFilterBefore(new PublicHttpsRequestFilter(), ChannelProcessingFilter.class);
        }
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
