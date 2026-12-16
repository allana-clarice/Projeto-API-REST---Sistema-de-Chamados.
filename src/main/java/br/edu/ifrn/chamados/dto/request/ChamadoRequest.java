package br.edu.ifrn.chamados.dto.request;

import br.edu.ifrn.chamados.model.enums.*;
import jakarta.validation.constraints.*;
import br.edu.ifrn.chamados.model.*;
import java.time.LocalDateTime;
import java.util.List;

public record ChamadoRequest(
    @NotBlank @Size(max = 200) String titulo,
    @NotBlank @Size(max = 4000) String descricao,
    @NotBlank @Size(max = 200) String local,
    Prioridade prioridade,
    @NotNull @Positive Long categoriaId
) {}
