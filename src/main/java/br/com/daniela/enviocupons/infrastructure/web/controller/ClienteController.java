package br.com.daniela.enviocupons.infrastructure.web.controller;

import br.com.daniela.enviocupons.domain.model.ClienteId;
import br.com.daniela.enviocupons.infrastructure.web.dto.ClienteRequest;
import br.com.daniela.enviocupons.infrastructure.web.dto.ClienteResponse;
import br.com.daniela.enviocupons.infrastructure.web.exception.ResourceNotFoundException;
import br.com.daniela.enviocupons.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService service;

    public ClienteController(ClienteService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClienteResponse criar(@Valid @RequestBody ClienteRequest request) {
        return ClienteResponse.from(service.criar(
                request.nome(),
                request.email(),
                request.whatsapp(),
                request.whatsappOptIn()
        ));
    }

    @GetMapping("/{id}")
    public ClienteResponse buscarPorId(@PathVariable UUID id) {
        return service.buscarPorId(new ClienteId(id))
                .map(ClienteResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado"));
    }

    @GetMapping
    public List<ClienteResponse> listarTodos() {
        return service.listarTodos().stream()
                .map(ClienteResponse::from)
                .toList();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable UUID id) {
        ClienteId clienteId = new ClienteId(id);
        if (service.buscarPorId(clienteId).isEmpty()) {
            throw new ResourceNotFoundException("Cliente não encontrado");
        }
        service.excluir(clienteId);
    }
}
