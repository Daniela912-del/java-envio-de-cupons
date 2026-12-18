package br.com.daniela.enviocupons.infrastructure.web.controller;

import br.com.daniela.enviocupons.domain.model.ClienteId;
import br.com.daniela.enviocupons.domain.model.CupomId;
import br.com.daniela.enviocupons.domain.model.EnvioCupomId;
import br.com.daniela.enviocupons.infrastructure.web.dto.EnvioCupomRequest;
import br.com.daniela.enviocupons.infrastructure.web.dto.EnvioCupomResponse;
import br.com.daniela.enviocupons.infrastructure.web.exception.ResourceNotFoundException;
import br.com.daniela.enviocupons.service.EnvioCupomService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/envios-cupons")
public class EnvioCupomController {

    private final EnvioCupomService service;

    public EnvioCupomController(EnvioCupomService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnvioCupomResponse criar(@Valid @RequestBody EnvioCupomRequest request) {
        return EnvioCupomResponse.from(service.criar(
                new ClienteId(request.clienteId()),
                new CupomId(request.cupomId())
        ));
    }

    @GetMapping("/{id}")
    public EnvioCupomResponse buscarPorId(@PathVariable UUID id) {
        return service.buscarPorId(new EnvioCupomId(id))
                .map(EnvioCupomResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Envio de cupom não encontrado"));
    }

    @GetMapping
    public List<EnvioCupomResponse> listarTodos() {
        return service.listarTodos().stream()
                .map(EnvioCupomResponse::from)
                .toList();
    }

    @GetMapping("/cliente/{clienteId}")
    public List<EnvioCupomResponse> buscarPorCliente(@PathVariable UUID clienteId) {
        return service.buscarPorClienteId(new ClienteId(clienteId)).stream()
                .map(EnvioCupomResponse::from)
                .toList();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable UUID id) {
        EnvioCupomId envioId = new EnvioCupomId(id);
        if (service.buscarPorId(envioId).isEmpty()) {
            throw new ResourceNotFoundException("Envio de cupom não encontrado");
        }
        service.excluir(envioId);
    }
}
