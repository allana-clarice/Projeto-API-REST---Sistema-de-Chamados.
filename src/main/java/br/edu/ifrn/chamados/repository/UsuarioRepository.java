package br.edu.ifrn.chamados.repository;

import br.edu.ifrn.chamados.model.enums.*;
import br.edu.ifrn.chamados.model.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    @EntityGraph(attributePaths = "setor")
    Optional<Usuario> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
    boolean existsBySetorId(Long setorId);

    @EntityGraph(attributePaths = "setor")
    @Query("""
        SELECT u FROM Usuario u LEFT JOIN u.setor s
        WHERE lower(u.nome) LIKE lower(concat('%', :nome, '%'))
        AND (:tipo IS NULL OR u.tipo = :tipo)
        AND (:setorId IS NULL OR s.id = :setorId)
        """)
    Page<Usuario> filtrar(String nome, TipoUsuario tipo, Long setorId, Pageable pageable);
}
