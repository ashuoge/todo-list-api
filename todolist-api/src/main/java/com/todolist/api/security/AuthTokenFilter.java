package com.todolist.api.security;

import com.todolist.api.service.UserDetailsServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Enumeration;

@Slf4j
public class AuthTokenFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        try {
            String method = request.getMethod();
            String path = request.getServletPath();
            log.info("Processing {} request for path: {}", method, path);
            
            // Log all headers for debugging
            Enumeration<String> headerNames = request.getHeaderNames();
            while (headerNames.hasMoreElements()) {
                String headerName = headerNames.nextElement();
                String headerValue = request.getHeader(headerName);
                // Don't log full token for security
                if ("Authorization".equals(headerName) && headerValue != null && headerValue.startsWith("Bearer ")) {
                    log.info("Header: {} = Bearer [...]", headerName);
                    log.debug("Full Authorization header: {}", headerValue);
                } else {
                    log.info("Header: {} = {}", headerName, headerValue);
                }
            }
            
            String jwt = parseJwt(request);
            log.info("JWT token found: {}, token value: {}", jwt != null, jwt != null ? jwt.substring(0, 20) + "..." : "null");
            
            if (jwt != null) {
                log.info("Attempting to validate JWT token");
                if (jwtUtils.validateJwtToken(jwt)) {
                    String username = jwtUtils.getUserNameFromJwtToken(jwt);
                    log.info("Valid JWT for user: {}", username);

                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                    log.info("Loaded user details: {}, authorities: {}", userDetails.getUsername(), userDetails.getAuthorities());
                    
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    log.info("User authenticated: {}, authentication set to SecurityContext", username);
                    log.info("Authentication in SecurityContext: {}", SecurityContextHolder.getContext().getAuthentication() != null);
                } else {
                    log.info("JWT token is invalid");
                }
            } else {
                log.info("JWT token not found in request");
            }
        } catch (Exception e) {
            log.error("Cannot set user authentication: {}", e);
            e.printStackTrace();
        }

        filterChain.doFilter(request, response);
    }

    private String parseJwt(HttpServletRequest request) {
        String headerAuth = request.getHeader("Authorization");

        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
            return headerAuth.substring(7);
        }

        return null;
    }
}
