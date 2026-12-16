package br.edu.ifrn.chamados.dto.request;

import jakarta.validation.constraints.*;
import br.edu.ifrn.chamados.model.*;
import java.time.LocalDateTime;
import java.util.List;

public record CategoriaRequest(
    @NotBlank @Size(max = 150) String nome,
    @NotBlank @Size(max = 1000) String descricao,
    @NotNull @Positive Long setorId
) {}
