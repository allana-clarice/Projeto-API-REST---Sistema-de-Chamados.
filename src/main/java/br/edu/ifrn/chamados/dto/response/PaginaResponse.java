package br.edu.ifrn.chamados.dto.response;

import org.springframework.data.domain.Page;
import java.util.List;

public record PaginaResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {
    public static <T> PaginaResponse<T> of(Page<?> resultado, List<T> itens) {
        return new PaginaResponse<>(itens, resultado.getNumber(), resultado.getSize(),
                resultado.getTotalElements(), resultado.getTotalPages());
    }
}
