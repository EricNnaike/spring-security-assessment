package com.example.coresecuritystarter.filter;

import com.example.coresecuritystarter.model.UserPrincipal;
import com.example.coresecuritystarter.properties.SecurityProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@RequiredArgsConstructor
public class RequestLoggingFilter extends OncePerRequestFilter{
    private final SecurityProperties securityProperties;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        if (securityProperties.isEnableRequestLogging()) {
            long startTime = System.currentTimeMillis();

            try {
                filterChain.doFilter(request, response);
            } finally {
                logRequest(request, response, System.currentTimeMillis() - startTime);
            }
        } else {
            filterChain.doFilter(request, response);
        }
    }

    private void logRequest(HttpServletRequest request, HttpServletResponse response, long duration) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = "anonymous";

        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal userPrincipal) {
            username = userPrincipal.getUsername();
        }

        log.info("User: {} | Method: {} | Path: {} | Status: {} | Duration: {}ms",
                username,
                request.getMethod(),
                request.getRequestURI(),
                response.getStatus(),
                duration);
    }
}
