package br.edu.ifrn.chamados.service;

import br.edu.ifrn.chamados.model.enums.*;
import br.edu.ifrn.chamados.dto.request.*;
import br.edu.ifrn.chamados.dto.response.*;
import br.edu.ifrn.chamados.exception.RegraNegocioException;
import br.edu.ifrn.chamados.mapper.*;
import br.edu.ifrn.chamados.model.*;
import br.edu.ifrn.chamados.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ChamadoServiceTest {
    private ChamadoService service;
    private ChamadoRepository chamados;
    private UsuarioRepository usuarios;
    private Chamado chamado;
    private Usuario tecnico;
    private Usuario outroTecnico;
    private Usuario solicitante;
    private Usuario outroSolicitante;

    @BeforeEach
    void preparar() {
        chamados = mock(ChamadoRepository.class);
        usuarios = mock(UsuarioRepository.class);
        service = new ChamadoService(chamados, mock(InteracaoRepository.class), usuarios,
                mock(CategoriaService.class), mock(ChamadoMapper.class), mock(InteracaoMapper.class));
        Setor cotic = new Setor();
        cotic.setId(1L);
        Setor manut = new Setor();
        manut.setId(2L);
        tecnico = usuario(10L, "tec@demo.com", TipoUsuario.TECNICO, cotic);
        outroTecnico = usuario(11L, "outro@demo.com", TipoUsuario.TECNICO, manut);
        solicitante = usuario(12L, "aluno@demo.com", TipoUsuario.SOLICITANTE, null);
        outroSolicitante = usuario(13L, "outroaluno@demo.com", TipoUsuario.SOLICITANTE, null);
        Categoria categoria = new Categoria();
        categoria.setSetor(cotic);
        chamado = new Chamado();
        chamado.setId(1L);
        chamado.setCategoria(categoria);
        chamado.setSolicitante(solicitante);
        chamado.setStatus(StatusChamado.ABERTO);
        when(chamados.buscarParaAlteracao(1L)).thenReturn(Optional.of(chamado));
        when(chamados.findById(1L)).thenReturn(Optional.of(chamado));
    }

    private Usuario usuario(Long id, String email, TipoUsuario tipo, Setor setor) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setEmail(email);
        u.setTipo(tipo);
        u.setSetor(setor);
        when(usuarios.findByEmailIgnoreCase(email)).thenReturn(Optional.of(u));
        return u;
    }

    @Test
    void tecnicoDoSetorPodeAssumir() {
        service.assumir(1L, tecnico.getEmail());
        assertEquals(StatusChamado.EM_ATENDIMENTO, chamado.getStatus());
        assertSame(tecnico, chamado.getTecnico());
    }

    @Test
    void tecnicoDeOutroSetorNaoPodeAssumir() {
        assertThrows(AccessDeniedException.class, () -> service.assumir(1L, outroTecnico.getEmail()));
        assertEquals(StatusChamado.ABERTO, chamado.getStatus());
    }

    @Test
    void solicitanteNaoConsultaChamadoDeOutro() {
        assertThrows(AccessDeniedException.class, () -> service.consultar(1L, outroSolicitante.getEmail()));
    }

    @Test
    void tecnicoAtribuidoResolveComSolucao() {
        service.assumir(1L, tecnico.getEmail());
        service.resolver(1L, new ResolucaoRequest("Problema corrigido"), tecnico.getEmail());
        assertEquals(StatusChamado.RESOLVIDO, chamado.getStatus());
        assertEquals("Problema corrigido", chamado.getSolucao());
        assertNotNull(chamado.getDataFechamento());
    }

    @Test
    void chamadoResolvidoNaoAceitaInteracoes() {
        chamado.setStatus(StatusChamado.RESOLVIDO);
        assertThrows(RegraNegocioException.class,
                () -> service.interagir(1L, new InteracaoRequest("Comentário"), solicitante.getEmail()));
    }

    @Test
    void cancelamentoSomentePeloDonoEnquantoAberto() {
        assertThrows(AccessDeniedException.class, () -> service.cancelar(1L, outroSolicitante.getEmail()));
        service.cancelar(1L, solicitante.getEmail());
        assertEquals(StatusChamado.CANCELADO, chamado.getStatus());
        assertThrows(RegraNegocioException.class, () -> service.assumir(1L, tecnico.getEmail()));
    }
}
