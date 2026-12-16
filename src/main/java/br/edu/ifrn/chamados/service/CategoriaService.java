package br.edu.ifrn.chamados.service;

import br.edu.ifrn.chamados.dto.request.*;
import br.edu.ifrn.chamados.dto.response.*;
import br.edu.ifrn.chamados.exception.*;
import br.edu.ifrn.chamados.mapper.CategoriaMapper;
import br.edu.ifrn.chamados.model.Categoria;
import br.edu.ifrn.chamados.repository.*;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Objects;

@Service
@Transactional
public class CategoriaService {
    private final CategoriaRepository categorias;
    private final ChamadoRepository chamados;
    private final SetorService setores;
    private final CategoriaMapper mapper;

    public CategoriaService(CategoriaRepository categorias, ChamadoRepository chamados,
                            SetorService setores, CategoriaMapper mapper) {
        this.categorias = categorias;
        this.chamados = chamados;
        this.setores = setores;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public Categoria buscar(Long id) {
        return categorias.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada"));
    }

    @Transactional(readOnly = true)
    public CategoriaResponse consultar(Long id) { return mapper.toResponse(buscar(id)); }

    @Transactional(readOnly = true)
    public PaginaResponse<CategoriaResponse> listar(String nome, Long setorId, Pageable pageable) {
        var pagina = categorias.filtrar(nome, setorId, pageable);
        return PaginaResponse.of(pagina, mapper.toResponseList(pagina.getContent()));
    }

    @Transactional(readOnly = true)
    public PaginaResponse<CategoriaResponse> listarPorSetor(Long id, String nome, Pageable pageable) {
        setores.buscar(id);
        return listar(nome, id, pageable);
    }

    public CategoriaResponse criar(CategoriaRequest request) {
        Categoria categoria = mapper.toEntity(request);
        categoria.setSetor(setores.buscar(request.setorId()));
        return mapper.toResponse(categorias.save(categoria));
    }

    public CategoriaResponse atualizar(Long id, CategoriaRequest request) {
        Categoria categoria = buscar(id);
        if (!Objects.equals(categoria.getSetor().getId(), request.setorId()) && chamados.existsByCategoriaId(id))
            throw new RegraNegocioException("Categoria com chamados não pode mudar de setor");
        mapper.update(request, categoria);
        categoria.setSetor(setores.buscar(request.setorId()));
        return mapper.toResponse(categoria);
    }

    public void excluir(Long id) {
        Categoria categoria = buscar(id);
        if (chamados.existsByCategoriaId(id)) throw new RegraNegocioException("Categoria possui chamados vinculados");
        categorias.delete(categoria);
    }
}
