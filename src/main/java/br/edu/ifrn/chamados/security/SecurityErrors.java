package br.edu.ifrn.chamados.security;

import br.edu.ifrn.chamados.exception.ApiError;
import jakarta.servlet.http.*;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.time.Instant;

@Component
public class SecurityErrors {
    private final ObjectMapper json;

    public SecurityErrors(ObjectMapper json) { this.json = json; }

    public void responder(HttpServletRequest request, HttpServletResponse response,
                          int status, String mensagem) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        json.writeValue(response.getOutputStream(),
                new ApiError(Instant.now(), status, mensagem, request.getRequestURI()));
    }
}
