package br.edu.ifrn.chamados.service;

import br.edu.ifrn.chamados.dto.request.*;
import br.edu.ifrn.chamados.dto.response.*;
import br.edu.ifrn.chamados.exception.*;
import br.edu.ifrn.chamados.mapper.SetorMapper;
import br.edu.ifrn.chamados.model.Setor;
import br.edu.ifrn.chamados.repository.*;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;

@Service
@Transactional
public class SetorService {
    private final SetorRepository setores;
    private final CategoriaRepository categorias;
    private final UsuarioRepository usuarios;
    private final ChamadoRepository chamados;
    private final SetorMapper mapper;

    public SetorService(SetorRepository setores, CategoriaRepository categorias, UsuarioRepository usuarios,
                        ChamadoRepository chamados, SetorMapper mapper) {
        this.setores = setores;
        this.categorias = categorias;
        this.usuarios = usuarios;
        this.chamados = chamados;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public Setor buscar(Long id) {
        return setores.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Setor não encontrado"));
    }

    @Transactional(readOnly = true)
    public SetorResponse consultar(Long id) { return mapper.toResponse(buscar(id)); }

    @Transactional(readOnly = true)
    public PaginaResponse<SetorResponse> listar(String nome, Pageable pageable) {
        var pagina = setores.findByNomeContainingIgnoreCase(nome, pageable);
        return PaginaResponse.of(pagina, mapper.toResponseList(pagina.getContent()));
    }

    public SetorResponse criar(SetorRequest request) {
        String sigla = request.sigla().trim().toUpperCase(Locale.ROOT);
        if (setores.existsBySiglaIgnoreCase(sigla)) throw new RegraNegocioException("Sigla já cadastrada");
        Setor setor = mapper.toEntity(request);
        setor.setSigla(sigla);
        return mapper.toResponse(setores.save(setor));
    }

    public SetorResponse atualizar(Long id, SetorRequest request) {
        Setor setor = buscar(id);
        String sigla = request.sigla().trim().toUpperCase(Locale.ROOT);
        if (setores.existsBySiglaIgnoreCaseAndIdNot(sigla, id)) throw new RegraNegocioException("Sigla já cadastrada");
        mapper.update(request, setor);
        setor.setSigla(sigla);
        return mapper.toResponse(setor);
    }

    public void excluir(Long id) {
        Setor setor = buscar(id);
        if (chamados.existsByCategoriaSetorId(id)) throw new RegraNegocioException("Setor possui chamados vinculados");
        if (categorias.existsBySetorId(id) || usuarios.existsBySetorId(id))
            throw new RegraNegocioException("Setor possui categorias ou usuários vinculados");
        setores.delete(setor);
    }
}
