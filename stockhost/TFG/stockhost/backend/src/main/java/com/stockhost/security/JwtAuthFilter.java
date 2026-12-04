package com.stockhost.security;

import com.stockhost.model.Usuario;
import com.stockhost.repository.UsuarioRepository;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Filtro que se ejecuta en cada petición: si trae la cabecera
 * "Authorization: Bearer <token>" válida, identifica al usuario.
 * El usuario autenticado queda disponible en los controladores con @AuthenticationPrincipal.
 */
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    public JwtAuthFilter(JwtService jwtService, UsuarioRepository usuarioRepository) {
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String cabecera = request.getHeader("Authorization");

        if (cabecera != null && cabecera.startsWith("Bearer ")) {
            String token = cabecera.substring(7);
            try {
                String email = jwtService.extraerEmail(token);
                usuarioRepository.findByEmailIgnoreCase(email)
                        .filter(Usuario::isActivo)
                        .ifPresent(usuario -> {
                            var permisos = List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name()));
                            var auth = new UsernamePasswordAuthenticationToken(usuario, null, permisos);
                            SecurityContextHolder.getContext().setAuthentication(auth);
                        });
            } catch (JwtException | IllegalArgumentException e) {
                // Token caducado o manipulado: la petición sigue sin autenticar y Spring devolverá 401
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }
}
