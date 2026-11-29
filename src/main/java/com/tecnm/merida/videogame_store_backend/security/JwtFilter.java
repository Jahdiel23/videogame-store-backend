package com.tecnm.merida.videogame_store_backend.security;

import com.tecnm.merida.videogame_store_backend.persistence.crud.ClienteCrudRepository;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;
@Component
public class JwtFilter extends OncePerRequestFilter {
    private final JwtUtil jwtUtil;
    private final ClienteCrudRepository clients;
    public JwtFilter(JwtUtil jwtUtil, ClienteCrudRepository clients) { this.jwtUtil = jwtUtil; this.clients = clients; }
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return ("POST".equals(request.getMethod()) && "/auth/login".equals(path))
                || path.equals("/swagger-ui.html") || path.startsWith("/swagger-ui/")
                || path.equals("/v3/api-docs") || path.startsWith("/v3/api-docs/");
    }
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null) {
            String clientId;
            try {
                if (!header.regionMatches(true, 0, "Bearer ", 0, 7)) throw new IllegalArgumentException("Invalid scheme");
                clientId = jwtUtil.extractClientId(header.substring(7).trim());
                if (clientId == null || clientId.isBlank()) throw new IllegalArgumentException("Empty subject");
            } catch (JwtException | IllegalArgumentException ex) {
                SecurityContextHolder.clearContext(); SecurityResponse.unauthorized(response); return;
            }
            if (!clients.existsById(clientId)) {
                SecurityContextHolder.clearContext(); SecurityResponse.unauthorized(response); return;
            }
            var authentication = new UsernamePasswordAuthenticationToken(clientId, null, List.of());
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }
        chain.doFilter(request, response);
    }
}
