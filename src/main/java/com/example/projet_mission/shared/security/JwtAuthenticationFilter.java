package com.example.projet_mission.shared.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Authentifie la requete a partir de l'en-tete Authorization: Bearer &lt;jwt&gt;.
 *
 * Volontairement non annote @Component : il est instancie dans SecurityConfig
 * pour ne pas etre enregistre une seconde fois comme filtre servlet global.
 *
 * Le jeton n'est jamais journalise. Un compte verrouille ou desactive n'est pas
 * authentifie, meme si son jeton est encore valide.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtService jwtService, UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith(BEARER_PREFIX)
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            String token = header.substring(BEARER_PREFIX.length()).trim();
            jwtService.parse(token, TokenType.ACCESS)
                    .map(Claims::getSubject)
                    .ifPresent(email -> authentifier(email, request));
        }

        filterChain.doFilter(request, response);
    }

    private void authentifier(String email, HttpServletRequest request) {
        try {
            // Rechargement a chaque requete : un role modifie, un compte supprime ou
            // un compte verrouille est pris en compte immediatement.
            UserDetails user = userDetailsService.loadUserByUsername(email);
            if (!user.isEnabled() || !user.isAccountNonLocked()) {
                log.debug("Compte desactive ou verrouille : {}", email);
                return;
            }
            UsernamePasswordAuthenticationToken authentication =
                    UsernamePasswordAuthenticationToken.authenticated(user, null, user.getAuthorities());
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
        } catch (UsernameNotFoundException e) {
            log.debug("Jeton valide mais utilisateur inexistant : {}", email);
        }
    }
}
