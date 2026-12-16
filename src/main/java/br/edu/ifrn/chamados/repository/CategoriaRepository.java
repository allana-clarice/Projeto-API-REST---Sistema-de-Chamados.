package br.edu.ifrn.chamados.repository;

import br.edu.ifrn.chamados.model.Categoria;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    @EntityGraph(attributePaths = "setor")
    @Query("SELECT c FROM Categoria c WHERE lower(c.nome) LIKE lower(concat('%', :nome, '%')) AND (:setorId IS NULL OR c.setor.id = :setorId)")
    Page<Categoria> filtrar(String nome, Long setorId, Pageable pageable);
    boolean existsBySetorId(Long setorId);
}
