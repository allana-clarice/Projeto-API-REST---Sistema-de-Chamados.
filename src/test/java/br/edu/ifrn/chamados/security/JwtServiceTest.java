package br.edu.ifrn.chamados.security;

import br.edu.ifrn.chamados.model.enums.*;
import br.edu.ifrn.chamados.model.*;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    @Test
    void tokenValidoPermiteExtrairEmailEAssinaturaDiferenteFalha() {
        JwtService jwt = new JwtService("chave-exclusiva-de-teste-com-mais-de-32-bytes", 60000);
        Usuario usuario = new Usuario();
        usuario.setEmail("aluno@demo.com");
        usuario.setTipo(TipoUsuario.SOLICITANTE);
        String token = jwt.emitir(usuario);
        assertEquals(usuario.getEmail(), jwt.validarEExtrairEmail(token));
        JwtService outro = new JwtService("outra-chave-exclusiva-de-teste-com-mais-de-32-bytes", 60000);
        assertThrows(JwtException.class, () -> outro.validarEExtrairEmail(token));
    }
}
