package br.com.daniela.enviocupons.service;

import br.com.daniela.enviocupons.domain.model.Cliente;
import br.com.daniela.enviocupons.domain.model.ClienteId;
import br.com.daniela.enviocupons.domain.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ClienteService {

    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Cliente criar(String nome, String email, String whatsapp) {
        return repository.salvar(new Cliente(nome, email, whatsapp));
    }

    @Transactional
    public Cliente criar(String nome, String email, String whatsapp, boolean whatsappOptIn) {
        return repository.salvar(new Cliente(nome, email, whatsapp, whatsappOptIn));
    }

    @Transactional(readOnly = true)
    public Optional<Cliente> buscarPorId(ClienteId id) {
        return repository.buscarPorId(id);
    }

    @Transactional(readOnly = true)
    public List<Cliente> listarTodos() {
        return repository.listarTodos();
    }

    @Transactional
    public void excluir(ClienteId id) {
        repository.excluir(id);
    }
}
