package com.pfs.riskmodel.config;

import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * The production proxy terminates TLS and forwards to this app over HTTP,
 * without X-Forwarded-Proto. Spring Security 5.1 then builds the login
 * callback as http://risk.pfs-ess.com/... and rejects it because the
 * authorization request used https://risk.pfs-ess.com/....
 */
public class PublicHttpsRequestFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if ("http".equalsIgnoreCase(request.getScheme())) {
            filterChain.doFilter(new PublicHttpsRequest(request), response);
        } else {
            filterChain.doFilter(request, response);
        }
    }

    private static final class PublicHttpsRequest extends HttpServletRequestWrapper {

        private PublicHttpsRequest(HttpServletRequest request) {
            super(request);
        }

        @Override
        public String getScheme() {
            return "https";
        }

        @Override
        public boolean isSecure() {
            return true;
        }

        @Override
        public int getServerPort() {
            return 443;
        }

        @Override
        public StringBuffer getRequestURL() {
            StringBuffer url = new StringBuffer();
            url.append("https://").append(getServerName()).append(getRequestURI());
            return url;
        }
    }
}
