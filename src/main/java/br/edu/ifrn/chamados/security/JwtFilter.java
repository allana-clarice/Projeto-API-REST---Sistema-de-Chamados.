package br.edu.ifrn.chamados.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.*;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

public class JwtFilter extends OncePerRequestFilter {
    private final JwtService jwt;
    private final UsuarioDetailsService usuarios;
    private final SecurityErrors erros;

    public JwtFilter(JwtService jwt, UsuarioDetailsService usuarios, SecurityErrors erros) {
        this.jwt = jwt;
        this.usuarios = usuarios;
        this.erros = erros;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res,
                                    FilterChain chain) throws ServletException, IOException {
        String header = req.getHeader("Authorization");
        if (header != null) {
            try {
                if (!header.startsWith("Bearer ")) {
                    throw new IllegalArgumentException("Cabeçalho inválido");
                }
                String email = jwt.validarEExtrairEmail(header.substring(7));
                if (email == null || email.isBlank()) {
                    throw new IllegalArgumentException("Subject inválido");
                }
                UserDetails usuario = usuarios.loadUserByUsername(email);
                if (!usuario.isEnabled()) {
                    throw new IllegalArgumentException("Usuário desativado");
                }
                // A assinatura e a expiração já foram verificadas. O perfil vem do banco.
                var autenticacao = new UsernamePasswordAuthenticationToken(
                        usuario, null, usuario.getAuthorities());
                var contexto = SecurityContextHolder.createEmptyContext();
                contexto.setAuthentication(autenticacao);
                SecurityContextHolder.setContext(contexto);
            } catch (JwtException | IllegalArgumentException | UsernameNotFoundException e) {
                SecurityContextHolder.clearContext();
                erros.responder(req, res, 401, "Token inválido, expirado ou usuário inativo");
                return;
            }
        }
        chain.doFilter(req, res);
    }
}
