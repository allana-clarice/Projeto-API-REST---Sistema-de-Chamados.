package br.edu.ifrn.chamados.dto.request;

import jakarta.validation.constraints.*;
import br.edu.ifrn.chamados.model.*;
import java.time.LocalDateTime;
import java.util.List;

public record InteracaoRequest(
    @NotBlank @Size(max = 4000) String texto
) {}
