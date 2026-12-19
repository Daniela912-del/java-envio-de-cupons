package br.com.daniela.enviocupons.infrastructure.web.controller;

import br.com.daniela.enviocupons.domain.model.CupomId;
import br.com.daniela.enviocupons.domain.model.CupomStatus;
import br.com.daniela.enviocupons.infrastructure.web.dto.CupomRequest;
import br.com.daniela.enviocupons.infrastructure.web.dto.CupomResponse;
import br.com.daniela.enviocupons.infrastructure.web.exception.ResourceNotFoundException;
import br.com.daniela.enviocupons.service.CupomService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/cupons")
public class CupomController {

    private final CupomService service;

    public CupomController(CupomService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CupomResponse criar(@Valid @RequestBody CupomRequest request) {
        CupomStatus status = request.status() == null ? CupomStatus.RASCUNHO : request.status();
        return CupomResponse.from(service.criar(
                request.codigo(),
                request.descontoPercentual(),
                status,
                request.titulo(),
                request.mensagem(),
                request.validade()
        ));
    }

    @GetMapping("/{id}")
    public CupomResponse buscarPorId(@PathVariable UUID id) {
        return service.buscarPorId(new CupomId(id))
                .map(CupomResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Cupom não encontrado"));
    }

    @GetMapping
    public List<CupomResponse> listarTodos() {
        return service.listarTodos().stream()
                .map(CupomResponse::from)
                .toList();
    }

    @GetMapping("/codigo/{codigo}")
    public CupomResponse buscarPorCodigo(@PathVariable String codigo) {
        return service.buscarPorCodigo(codigo)
                .map(CupomResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Cupom não encontrado"));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable UUID id) {
        CupomId cupomId = new CupomId(id);
        if (service.buscarPorId(cupomId).isEmpty()) {
            throw new ResourceNotFoundException("Cupom não encontrado");
        }
        service.excluir(cupomId);
    }
}
