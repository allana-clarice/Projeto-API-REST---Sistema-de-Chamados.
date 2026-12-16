package br.edu.ifrn.chamados.service;

import br.edu.ifrn.chamados.dto.request.*;
import br.edu.ifrn.chamados.dto.response.*;
import br.edu.ifrn.chamados.model.Usuario;
import br.edu.ifrn.chamados.security.JwtService;
import org.springframework.security.authentication.*;
import org.springframework.stereotype.Service;
import java.util.Locale;

@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwt;

    public AuthService(AuthenticationManager authenticationManager, JwtService jwt) {
        this.authenticationManager = authenticationManager;
        this.jwt = jwt;
    }

    public TokenResponse login(LoginRequest request) {
        var autenticacao = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                request.email().trim().toLowerCase(Locale.ROOT), request.senha()));
        Usuario usuario = (Usuario) autenticacao.getPrincipal();
        return new TokenResponse(jwt.emitir(usuario), "Bearer", jwt.getExpiracaoMs());
    }
}
