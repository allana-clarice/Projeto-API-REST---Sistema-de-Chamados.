package br.edu.ifrn.chamados.mapper;

import br.edu.ifrn.chamados.dto.request.*;
import br.edu.ifrn.chamados.dto.response.*;
import br.edu.ifrn.chamados.model.*;
import org.mapstruct.*;
import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface InteracaoMapper {
    @Mapping(target = "autorId", source = "autor.id")
    @Mapping(target = "autorNome", source = "autor.nome")
    @Mapping(target = "chamadoId", source = "chamado.id")
    InteracaoResponse toResponse(Interacao interacao);
    List<InteracaoResponse> toResponseList(List<Interacao> interacoes);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dataHora", ignore = true)
    @Mapping(target = "autor", ignore = true)
    @Mapping(target = "chamado", ignore = true)
    Interacao toEntity(InteracaoRequest request);
}
