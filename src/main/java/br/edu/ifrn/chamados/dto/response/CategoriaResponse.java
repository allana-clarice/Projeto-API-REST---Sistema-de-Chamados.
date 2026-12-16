package br.edu.ifrn.chamados.dto.response;

import jakarta.validation.constraints.*;
import br.edu.ifrn.chamados.model.*;
import java.time.LocalDateTime;
import java.util.List;

public record CategoriaResponse(
    Long id,
    String nome,
    String descricao,
    Long setorId,
    String setorNome
) {}
