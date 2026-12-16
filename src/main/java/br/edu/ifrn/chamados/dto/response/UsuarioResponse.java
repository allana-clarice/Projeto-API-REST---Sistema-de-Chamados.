package br.edu.ifrn.chamados.dto.response;

import br.edu.ifrn.chamados.model.enums.*;
import jakarta.validation.constraints.*;
import br.edu.ifrn.chamados.model.*;
import java.time.LocalDateTime;
import java.util.List;

public record UsuarioResponse(
    Long id,
    String nome,
    String email,
    String matricula,
    TipoUsuario tipo,
    boolean ativo,
    Long setorId,
    String setorNome
) {}
