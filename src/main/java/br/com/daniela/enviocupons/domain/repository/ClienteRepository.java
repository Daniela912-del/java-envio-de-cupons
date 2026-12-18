package br.com.daniela.enviocupons.domain.repository;

import br.com.daniela.enviocupons.domain.model.Cliente;
import br.com.daniela.enviocupons.domain.model.ClienteId;
import java.util.List;
import java.util.Optional;

public interface ClienteRepository {
   Cliente salvar(Cliente cliente);

   Optional<Cliente> buscarPorId(ClienteId id);

   Optional<Cliente> buscarPorEmail(String email);

   List<Cliente> listarTodos();

   void excluir(ClienteId id);
}
