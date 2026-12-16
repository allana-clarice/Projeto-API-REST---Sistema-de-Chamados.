package br.edu.ifrn.chamados.dto.request;

import jakarta.validation.constraints.*;
import br.edu.ifrn.chamados.model.*;
import java.time.LocalDateTime;
import java.util.List;

public record UsuarioRequest(
    @NotBlank @Size(max = 150) String nome,
    @NotBlank @Email @Size(max = 150) String email,
    @NotBlank @Size(min = 8, max = 72) String senha,
    @NotBlank @Size(max = 50) String matricula,
    @NotNull @Positive Long setorId
) {}
