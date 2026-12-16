package br.edu.ifrn.chamados.dto.request;

import jakarta.validation.constraints.*;
import br.edu.ifrn.chamados.model.*;
import java.time.LocalDateTime;
import java.util.List;

public record UsuarioUpdateRequest(
    @Size(min = 1, max = 150) @Pattern(regexp = ".*\\S.*") String nome,
    @Email @Size(min = 1, max = 150) String email,
    @Size(min = 8, max = 72) String senha,
    @Size(min = 1, max = 50) @Pattern(regexp = ".*\\S.*") String matricula,
    @Positive Long setorId
) {}
