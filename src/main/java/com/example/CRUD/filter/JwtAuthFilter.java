package com.example.CRUD.filter;

import com.example.CRUD.server.JwtServerClient;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtServerClient jwtServerClient;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        // No token → skip, Spring Security will handle the 401
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        // Ask jwt-server to validate and extract claims
        JwtServerClient.ValidateResult result = jwtServerClient.validateToken(token);

        if (result.valid() && result.role() != null) {

            // role is either "ROLE_USER" or "ROLE_ADMIN"
            // Spring Security uses this to enforce @PreAuthorize rules
            SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + result.role());

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            result.email(),       // principal — used by authentication.getName()
                            null,
                            List.of(authority)    // granted authority based on role
                    );

            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }
}
