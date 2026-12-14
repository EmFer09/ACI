package com.aci.aci.security;

import java.io.IOException;
import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// filtro jwt para que spring security reconosca el usuario cuando Android envíe su token
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtSecurity jwtSecurity;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        // se obtiene la cabecera Authorization
        String authHeader = request.getHeader("Authorization");

        // comprueba que contiene un token Bearer
        if (authHeader != null && authHeader.startsWith("Bearer ")) {

            String token = authHeader.substring(7); // quita "bearer" de la respuesta del token

            // se valida el token
            if (jwtSecurity.validarToken(token)) {

                Integer userId = jwtSecurity.getUserIdFromToken(token);

                // registra al usuario como autenticado en Spring Security
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userId,
                                null,
                                Collections.emptyList()
                        );

                SecurityContextHolder.getContext().setAuthentication(authentication); // registra el usuario
            }
        }

        // continuamos con la petición
        filterChain.doFilter(request, response);
    }
}
