package br.edu.ifrn.chamados.dto.response;

import br.edu.ifrn.chamados.model.enums.*;
import jakarta.validation.constraints.*;
import br.edu.ifrn.chamados.model.*;
import java.time.LocalDateTime;
import java.util.List;

public record ChamadoDetalheResponse(
    Long id,
    String titulo,
    String descricao,
    String local,
    Prioridade prioridade,
    StatusChamado status,
    LocalDateTime dataAbertura,
    LocalDateTime dataFechamento,
    String solucao,
    Long categoriaId,
    String categoriaNome,
    Long setorId,
    String setorNome,
    Long solicitanteId,
    String solicitanteNome,
    Long tecnicoId,
    String tecnicoNome,
    List<InteracaoResponse> interacoes
) {}
