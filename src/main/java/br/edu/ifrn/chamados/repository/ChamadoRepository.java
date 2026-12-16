package br.edu.ifrn.chamados.repository;

import br.edu.ifrn.chamados.model.enums.*;
import br.edu.ifrn.chamados.model.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import java.time.LocalDateTime;
import java.util.Optional;

public interface ChamadoRepository extends JpaRepository<Chamado, Long> {
    boolean existsByCategoriaId(Long categoriaId);
    boolean existsByCategoriaSetorId(Long setorId);
    boolean existsByTecnicoIdAndStatus(Long tecnicoId, StatusChamado status);

    // O bloqueio impede que dois técnicos assumam o mesmo chamado simultaneamente.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Chamado c WHERE c.id = :id")
    Optional<Chamado> buscarParaAlteracao(Long id);

    @EntityGraph(attributePaths = {"categoria", "categoria.setor", "solicitante", "tecnico"})
    @Query("""
        SELECT c FROM Chamado c LEFT JOIN c.tecnico t
        WHERE (:status IS NULL OR c.status = :status)
        AND (:prioridade IS NULL OR c.prioridade = :prioridade)
        AND (:setorId IS NULL OR c.categoria.setor.id = :setorId)
        AND (:categoriaId IS NULL OR c.categoria.id = :categoriaId)
        AND (:solicitanteId IS NULL OR c.solicitante.id = :solicitanteId)
        AND (:tecnicoId IS NULL OR t.id = :tecnicoId)
        AND c.dataAbertura >= :inicio
        AND c.dataAbertura < :fim
        """)
    Page<Chamado> filtrar(StatusChamado status, Prioridade prioridade, Long setorId,
                         Long categoriaId, Long solicitanteId, Long tecnicoId,
                         LocalDateTime inicio, LocalDateTime fim, Pageable pageable);
}
