package br.edu.ifrn.chamados.controller;

import br.edu.ifrn.chamados.model.enums.*;
import br.edu.ifrn.chamados.dto.request.*;
import br.edu.ifrn.chamados.dto.response.*;
import br.edu.ifrn.chamados.model.*;
import br.edu.ifrn.chamados.service.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {
    private final UsuarioService service;
    private final ChamadoService chamados;

    public UsuarioController(UsuarioService service, ChamadoService chamados) {
        this.service = service;
        this.chamados = chamados;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse criar(@Valid @RequestBody UsuarioRequest request) {
        return service.criarTecnico(request);
    }

    @GetMapping
    public PaginaResponse<UsuarioResponse> listar(@RequestParam(defaultValue = "") String nome,
            @RequestParam(required = false) TipoUsuario tipo, @RequestParam(required = false) Long setorId,
            @PageableDefault(sort = "id") Pageable pageable) {
        return service.listar(nome, tipo, setorId, pageable);
    }

    @GetMapping("/{id}")
    public UsuarioResponse consultar(@PathVariable Long id) { return service.consultar(id); }

    @PutMapping("/{id}")
    public UsuarioResponse atualizar(@PathVariable Long id, @Valid @RequestBody UsuarioUpdateRequest request) {
        return service.atualizarTecnico(id, request);
    }

    @PatchMapping("/{id}/desativar")
    public UsuarioResponse desativar(@PathVariable Long id) { return service.desativar(id); }

    @GetMapping("/{id}/chamados")
    public PaginaResponse<ChamadoResponse> chamados(@PathVariable Long id,
            @AuthenticationPrincipal(expression = "username") String email, @RequestParam(required = false) StatusChamado status,
            @PageableDefault(sort = "dataAbertura", direction = Sort.Direction.DESC) Pageable pageable) {
        return chamados.listarPorUsuario(id, email, status, pageable);
    }
}
