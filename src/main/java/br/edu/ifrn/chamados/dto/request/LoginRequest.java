package br.edu.ifrn.chamados.dto.request;

import jakarta.validation.constraints.*;
import br.edu.ifrn.chamados.model.*;
import java.time.LocalDateTime;
import java.util.List;

public record LoginRequest(
    @NotBlank @Email @Size(max = 150) String email,
    @NotBlank @Size(max = 72) String senha
) {}
