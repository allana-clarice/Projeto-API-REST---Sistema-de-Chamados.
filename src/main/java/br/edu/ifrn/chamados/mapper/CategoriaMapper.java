package br.edu.ifrn.chamados.mapper;

import br.edu.ifrn.chamados.dto.request.*;
import br.edu.ifrn.chamados.dto.response.*;
import br.edu.ifrn.chamados.model.*;
import org.mapstruct.*;
import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CategoriaMapper {
    @Mapping(target = "setorId", source = "setor.id")
    @Mapping(target = "setorNome", source = "setor.nome")
    CategoriaResponse toResponse(Categoria categoria);
    List<CategoriaResponse> toResponseList(List<Categoria> categorias);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "setor", ignore = true)
    Categoria toEntity(CategoriaRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "setor", ignore = true)
    void update(CategoriaRequest request, @MappingTarget Categoria categoria);
}
