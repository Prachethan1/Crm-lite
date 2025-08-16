package com.crm_backend.crm.config;

import com.crm_backend.crm.security.JwtService;
import com.crm_backend.crm.user.User;
import com.crm_backend.crm.user.UserRepository;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.util.Optional;

@Component
public class JwtAuthFilter extends GenericFilter {
    private final JwtService jwtService;
    private final UserRepository users;

    public JwtAuthFilter(JwtService jwtService, UserRepository users) {
        this.jwtService = jwtService; this.users = users;
    }

    @Override public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest http = (HttpServletRequest) req;
        String auth = Optional.ofNullable(http.getHeader("Authorization")).orElse("");
        if (auth.startsWith("Bearer ")) {
            String token = auth.substring(7);
            try {
                var jws = jwtService.parse(token);
                Long userId = Long.valueOf(jws.getBody().getSubject());
                User user = users.findById(userId).orElse(null);
                if (user != null) {
                    var authn = new UsernamePasswordAuthenticationToken(user, null, null);
                    SecurityContextHolder.getContext().setAuthentication(authn);
                }
            } catch (Exception ignored) {}
        }
        chain.doFilter(req, res);
    }
}

