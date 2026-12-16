package br.edu.ifrn.chamados.service;

import br.edu.ifrn.chamados.model.enums.*;
import br.edu.ifrn.chamados.dto.request.*;
import br.edu.ifrn.chamados.dto.response.*;
import br.edu.ifrn.chamados.exception.*;
import br.edu.ifrn.chamados.mapper.UsuarioMapper;
import br.edu.ifrn.chamados.model.*;
import br.edu.ifrn.chamados.repository.*;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Objects;

@Service
@Transactional
public class UsuarioService {
    private final UsuarioRepository usuarios;
    private final ChamadoRepository chamados;
    private final SetorService setores;
    private final UsuarioMapper mapper;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository usuarios, ChamadoRepository chamados, SetorService setores,
                          UsuarioMapper mapper, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.chamados = chamados;
        this.setores = setores;
        this.mapper = mapper;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public Usuario buscar(Long id) {
        return usuarios.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse consultar(Long id) { return mapper.toResponse(buscar(id)); }

    @Transactional(readOnly = true)
    public PaginaResponse<UsuarioResponse> listar(String nome, TipoUsuario tipo, Long setorId, Pageable pageable) {
        var pagina = usuarios.filtrar(nome, tipo, setorId, pageable);
        return PaginaResponse.of(pagina, mapper.toResponseList(pagina.getContent()));
    }

    private String normalizarEmail(String email) { return email.trim().toLowerCase(Locale.ROOT); }

    private String gerarHashSenha(String senha) {
        if (senha.isBlank() || senha.getBytes(StandardCharsets.UTF_8).length > 72)
            throw new DadosInvalidosException("A senha não pode ser vazia nem ultrapassar 72 bytes");
        return encoder.encode(senha);
    }

    private void validarEmailNovo(String email) {
        if (usuarios.existsByEmailIgnoreCase(email)) throw new RegraNegocioException("Email já cadastrado");
    }

    public UsuarioResponse registrar(RegistroRequest request) {
        String email = normalizarEmail(request.email());
        validarEmailNovo(email);
        Usuario usuario = mapper.toEntity(request);
        usuario.setEmail(email);
        usuario.setSenha(gerarHashSenha(request.senha()));
        usuario.setTipo(TipoUsuario.SOLICITANTE);
        usuario.setAtivo(true);
        return mapper.toResponse(usuarios.save(usuario));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public UsuarioResponse criarTecnico(UsuarioRequest request) {
        String email = normalizarEmail(request.email());
        validarEmailNovo(email);
        Usuario usuario = mapper.toEntity(request);
        usuario.setEmail(email);
        usuario.setSenha(gerarHashSenha(request.senha()));
        usuario.setTipo(TipoUsuario.TECNICO);
        usuario.setSetor(setores.buscar(request.setorId()));
        usuario.setAtivo(true);
        return mapper.toResponse(usuarios.save(usuario));
    }

    public UsuarioResponse atualizarTecnico(Long id, UsuarioUpdateRequest request) {
        Usuario usuario = buscar(id);
        exigirTecnico(usuario);
        if (request.email() != null && usuarios.existsByEmailIgnoreCaseAndIdNot(normalizarEmail(request.email()), id))
            throw new RegraNegocioException("Email já cadastrado");
        if (request.setorId() != null && !Objects.equals(request.setorId(), usuario.getSetor().getId())) {
            if (chamados.existsByTecnicoIdAndStatus(id, StatusChamado.EM_ATENDIMENTO))
                throw new RegraNegocioException("Técnico possui chamado em atendimento");
            usuario.setSetor(setores.buscar(request.setorId()));
        }
        mapper.update(request, usuario);
        if (request.email() != null) usuario.setEmail(normalizarEmail(request.email()));
        if (request.senha() != null) usuario.setSenha(gerarHashSenha(request.senha()));
        return mapper.toResponse(usuario);
    }

    public UsuarioResponse desativar(Long id) {
        Usuario usuario = buscar(id);
        exigirTecnico(usuario);
        if (chamados.existsByTecnicoIdAndStatus(id, StatusChamado.EM_ATENDIMENTO))
            throw new RegraNegocioException("Técnico possui chamado em atendimento");
        usuario.setAtivo(false);
        return mapper.toResponse(usuario);
    }

    private void exigirTecnico(Usuario usuario) {
        if (usuario.getTipo() != TipoUsuario.TECNICO)
            throw new RegraNegocioException("Esta operação é exclusiva para cadastro de técnicos");
    }
}
