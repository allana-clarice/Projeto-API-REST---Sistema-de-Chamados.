package br.edu.ifrn.chamados.controller;

import br.edu.ifrn.chamados.model.enums.*;
import br.edu.ifrn.chamados.dto.request.*;
import br.edu.ifrn.chamados.dto.response.*;
import br.edu.ifrn.chamados.model.*;
import br.edu.ifrn.chamados.service.ChamadoService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/chamados")
public class ChamadoController {
    private final ChamadoService service;

    public ChamadoController(ChamadoService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChamadoResponse abrir(@Valid @RequestBody ChamadoRequest request,
                                  @AuthenticationPrincipal(expression = "username") String email) {
        return service.abrir(request, email);
    }

    @GetMapping
    public PaginaResponse<ChamadoResponse> listar(@AuthenticationPrincipal(expression = "username") String email,
            @RequestParam(required = false) StatusChamado status, @RequestParam(required = false) Prioridade prioridade,
            @RequestParam(required = false) Long setorId, @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Long solicitanteId, @RequestParam(required = false) Long tecnicoId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @PageableDefault(sort = "dataAbertura", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.listar(email, status, prioridade, setorId, categoriaId, solicitanteId, tecnicoId, dataInicio, dataFim, pageable);
    }

    @GetMapping("/{id}")
    public ChamadoDetalheResponse consultar(@PathVariable Long id,
                                            @AuthenticationPrincipal(expression = "username") String email) {
        return service.consultar(id, email);
    }

    @PatchMapping("/{id}/assumir")
    public ChamadoResponse assumir(@PathVariable Long id, @AuthenticationPrincipal(expression = "username") String email) {
        return service.assumir(id, email);
    }

    @PatchMapping("/{id}/resolver")
    public ChamadoResponse resolver(@PathVariable Long id, @Valid @RequestBody ResolucaoRequest request,
                                     @AuthenticationPrincipal(expression = "username") String email) {
        return service.resolver(id, request, email);
    }

    @PatchMapping("/{id}/cancelar")
    public ChamadoResponse cancelar(@PathVariable Long id, @AuthenticationPrincipal(expression = "username") String email) {
        return service.cancelar(id, email);
    }

    @PostMapping("/{id}/interacoes")
    @ResponseStatus(HttpStatus.CREATED)
    public InteracaoResponse interagir(@PathVariable Long id, @Valid @RequestBody InteracaoRequest request,
                                       @AuthenticationPrincipal(expression = "username") String email) {
        return service.interagir(id, request, email);
    }
}
