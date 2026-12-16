package br.edu.ifrn.chamados.controller;

import br.edu.ifrn.chamados.dto.request.*;
import br.edu.ifrn.chamados.dto.response.*;
import br.edu.ifrn.chamados.service.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/setores")
public class SetorController {
    private final SetorService service;
    private final CategoriaService categorias;

    public SetorController(SetorService service, CategoriaService categorias) {
        this.service = service;
        this.categorias = categorias;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SetorResponse criar(@Valid @RequestBody SetorRequest request) { return service.criar(request); }

    @GetMapping
    public PaginaResponse<SetorResponse> listar(@RequestParam(defaultValue = "") String nome,
                                                @PageableDefault(sort = "id") Pageable pageable) {
        return service.listar(nome, pageable);
    }

    @GetMapping("/{id}")
    public SetorResponse consultar(@PathVariable Long id) { return service.consultar(id); }

    @PutMapping("/{id}")
    public SetorResponse atualizar(@PathVariable Long id, @Valid @RequestBody SetorRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) { service.excluir(id); }

    @GetMapping("/{id}/categorias")
    public PaginaResponse<CategoriaResponse> categorias(@PathVariable Long id,
            @RequestParam(defaultValue = "") String nome, @PageableDefault(sort = "id") Pageable pageable) {
        return categorias.listarPorSetor(id, nome, pageable);
    }
}
