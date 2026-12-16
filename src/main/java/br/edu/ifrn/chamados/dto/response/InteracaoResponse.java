package br.edu.ifrn.chamados.dto.response;

import jakarta.validation.constraints.*;
import br.edu.ifrn.chamados.model.*;
import java.time.LocalDateTime;
import java.util.List;

public record InteracaoResponse(
    Long id,
    String texto,
    LocalDateTime dataHora,
    Long autorId,
    String autorNome,
    Long chamadoId
) {}
