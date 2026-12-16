package br.edu.ifrn.chamados.mapper;

import br.edu.ifrn.chamados.dto.request.*;
import br.edu.ifrn.chamados.dto.response.*;
import br.edu.ifrn.chamados.model.*;
import org.mapstruct.*;
import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface SetorMapper {
    SetorResponse toResponse(Setor setor);
    List<SetorResponse> toResponseList(List<Setor> setores);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "categorias", ignore = true)
    @Mapping(target = "tecnicos", ignore = true)
    Setor toEntity(SetorRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "categorias", ignore = true)
    @Mapping(target = "tecnicos", ignore = true)
    void update(SetorRequest request, @MappingTarget Setor setor);
}
