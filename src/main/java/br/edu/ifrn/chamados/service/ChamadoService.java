package br.edu.ifrn.chamados.service;

import br.edu.ifrn.chamados.model.enums.*;
import br.edu.ifrn.chamados.dto.request.*;
import br.edu.ifrn.chamados.dto.response.*;
import br.edu.ifrn.chamados.exception.*;
import br.edu.ifrn.chamados.mapper.*;
import br.edu.ifrn.chamados.model.*;
import br.edu.ifrn.chamados.repository.*;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.Objects;

@Service
@Transactional
public class ChamadoService {
    private final ChamadoRepository chamados;
    private final InteracaoRepository interacoes;
    private final UsuarioRepository usuarios;
    private final CategoriaService categorias;
    private final ChamadoMapper mapper;
    private final InteracaoMapper interacaoMapper;

    public ChamadoService(ChamadoRepository chamados, InteracaoRepository interacoes, UsuarioRepository usuarios,
                          CategoriaService categorias, ChamadoMapper mapper, InteracaoMapper interacaoMapper) {
        this.chamados = chamados;
        this.interacoes = interacoes;
        this.usuarios = usuarios;
        this.categorias = categorias;
        this.mapper = mapper;
        this.interacaoMapper = interacaoMapper;
    }

    private Usuario autenticado(String email) {
        return usuarios.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new AccessDeniedException("Usuário não identificado"));
    }

    private Chamado buscar(Long id) {
        return chamados.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Chamado não encontrado"));
    }

    private Chamado buscarParaAlteracao(Long id) {
        return chamados.buscarParaAlteracao(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Chamado não encontrado"));
    }

    @PreAuthorize("hasRole('SOLICITANTE')")
    public ChamadoResponse abrir(ChamadoRequest request, String email) {
        Usuario usuario = autenticado(email);
        exigirPerfil(usuario, TipoUsuario.SOLICITANTE);
        Chamado chamado = mapper.toEntity(request);
        chamado.setSolicitante(usuario);
        chamado.setCategoria(categorias.buscar(request.categoriaId()));
        chamado.setStatus(StatusChamado.ABERTO);
        chamado.setDataAbertura(LocalDateTime.now());
        if (chamado.getPrioridade() == null) chamado.setPrioridade(Prioridade.MEDIA);
        return mapper.toResponse(chamados.save(chamado));
    }

    @Transactional(readOnly = true)
    public PaginaResponse<ChamadoResponse> listar(String email, StatusChamado status, Prioridade prioridade,
            Long setorId, Long categoriaId, Long solicitanteId, Long tecnicoId,
            LocalDate dataInicio, LocalDate dataFim, Pageable pageable) {
        Usuario ator = autenticado(email);
        // O filtro de segurança nunca depende de um id escolhido pelo cliente.
        if (ator.getTipo() == TipoUsuario.SOLICITANTE) {
            if (solicitanteId != null && !Objects.equals(solicitanteId, ator.getId()))
                throw new AccessDeniedException("Não é permitido listar chamados de outro solicitante");
            solicitanteId = ator.getId();
        } else if (ator.getTipo() == TipoUsuario.TECNICO) {
            if (setorId != null && !Objects.equals(setorId, ator.getSetor().getId()))
                throw new AccessDeniedException("Não é permitido listar chamados de outro setor");
            setorId = ator.getSetor().getId();
        }
        if (dataInicio != null && dataFim != null && dataInicio.isAfter(dataFim))
            throw new DadosInvalidosException("dataInicio deve ser anterior ou igual a dataFim");
        LocalDateTime inicio = (dataInicio == null ? LocalDate.of(1, 1, 1) : dataInicio).atStartOfDay();
        LocalDateTime fim = (dataFim == null ? LocalDate.of(9999, 12, 30) : dataFim).plusDays(1).atStartOfDay();
        var pagina = chamados.filtrar(status, prioridade, setorId, categoriaId, solicitanteId, tecnicoId, inicio, fim, pageable);
        return PaginaResponse.of(pagina, mapper.toResponseList(pagina.getContent()));
    }

    @Transactional(readOnly = true)
    public PaginaResponse<ChamadoResponse> listarPorUsuario(Long id, String email, StatusChamado status, Pageable pageable) {
        Usuario ator = autenticado(email);
        if (ator.getTipo() != TipoUsuario.ADMIN && !Objects.equals(ator.getId(), id))
            throw new AccessDeniedException("Não é permitido listar chamados de outro usuário");
        Usuario alvo = usuarios.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));
        if (alvo.getTipo() == TipoUsuario.ADMIN)
            throw new DadosInvalidosException("O ADMIN não abre nem assume chamados");
        Long solicitanteId = alvo.getTipo() == TipoUsuario.SOLICITANTE ? id : null;
        Long tecnicoId = alvo.getTipo() == TipoUsuario.TECNICO ? id : null;
        return listar(email, status, null, null, null, solicitanteId, tecnicoId, null, null, pageable);
    }

    @Transactional(readOnly = true)
    public ChamadoDetalheResponse consultar(Long id, String email) {
        Usuario ator = autenticado(email);
        Chamado chamado = buscar(id);
        if (ator.getTipo() == TipoUsuario.SOLICITANTE) exigirDono(chamado, ator);
        if (ator.getTipo() == TipoUsuario.TECNICO) exigirMesmoSetor(chamado, ator);
        return mapper.toDetalhe(chamado);
    }

    public ChamadoResponse assumir(Long id, String email) {
        Usuario tecnico = autenticado(email);
        exigirPerfil(tecnico, TipoUsuario.TECNICO);
        Chamado chamado = buscarParaAlteracao(id);
        exigirMesmoSetor(chamado, tecnico);
        exigirStatus(chamado, StatusChamado.ABERTO);
        chamado.setTecnico(tecnico);
        chamado.setStatus(StatusChamado.EM_ATENDIMENTO);
        return mapper.toResponse(chamado);
    }

    public ChamadoResponse resolver(Long id, ResolucaoRequest request, String email) {
        Usuario tecnico = autenticado(email);
        exigirPerfil(tecnico, TipoUsuario.TECNICO);
        Chamado chamado = buscarParaAlteracao(id);
        exigirMesmoSetor(chamado, tecnico);
        exigirTecnicoAtribuido(chamado, tecnico);
        exigirStatus(chamado, StatusChamado.EM_ATENDIMENTO);
        chamado.setSolucao(request.solucao());
        chamado.setStatus(StatusChamado.RESOLVIDO);
        chamado.setDataFechamento(LocalDateTime.now());
        return mapper.toResponse(chamado);
    }

    public ChamadoResponse cancelar(Long id, String email) {
        Usuario solicitante = autenticado(email);
        exigirPerfil(solicitante, TipoUsuario.SOLICITANTE);
        Chamado chamado = buscarParaAlteracao(id);
        exigirDono(chamado, solicitante);
        exigirStatus(chamado, StatusChamado.ABERTO);
        chamado.setStatus(StatusChamado.CANCELADO);
        chamado.setDataFechamento(LocalDateTime.now());
        return mapper.toResponse(chamado);
    }

    public InteracaoResponse interagir(Long id, InteracaoRequest request, String email) {
        Usuario ator = autenticado(email);
        Chamado chamado = buscarParaAlteracao(id);
        if (ator.getTipo() == TipoUsuario.SOLICITANTE) {
            exigirDono(chamado, ator);
        } else if (ator.getTipo() == TipoUsuario.TECNICO) {
            exigirMesmoSetor(chamado, ator);
            exigirTecnicoAtribuido(chamado, ator);
        } else {
            throw new AccessDeniedException("Apenas o solicitante e o técnico atribuído podem interagir");
        }
        if (chamado.getStatus() == StatusChamado.RESOLVIDO || chamado.getStatus() == StatusChamado.CANCELADO)
            throw new RegraNegocioException("Chamado encerrado não aceita novas interações");
        Interacao interacao = interacaoMapper.toEntity(request);
        interacao.setChamado(chamado);
        interacao.setAutor(ator);
        interacao.setDataHora(LocalDateTime.now());
        return interacaoMapper.toResponse(interacoes.save(interacao));
    }

    private void exigirPerfil(Usuario usuario, TipoUsuario tipo) {
        if (usuario.getTipo() != tipo) throw new AccessDeniedException("Perfil não autorizado para esta ação");
    }

    private void exigirDono(Chamado chamado, Usuario ator) {
        if (!Objects.equals(chamado.getSolicitante().getId(), ator.getId()))
            throw new AccessDeniedException("Chamado pertence a outro solicitante");
    }

    private void exigirMesmoSetor(Chamado chamado, Usuario tecnico) {
        if (tecnico.getSetor() == null || !Objects.equals(chamado.getCategoria().getSetor().getId(), tecnico.getSetor().getId()))
            throw new AccessDeniedException("Chamado pertence a outro setor");
    }

    private void exigirTecnicoAtribuido(Chamado chamado, Usuario tecnico) {
        if (chamado.getTecnico() == null || !Objects.equals(chamado.getTecnico().getId(), tecnico.getId()))
            throw new AccessDeniedException("Somente o técnico atribuído pode executar esta ação");
    }

    private void exigirStatus(Chamado chamado, StatusChamado esperado) {
        if (chamado.getStatus() != esperado)
            throw new RegraNegocioException("Operação exige status " + esperado + "; status atual: " + chamado.getStatus());
    }
}
