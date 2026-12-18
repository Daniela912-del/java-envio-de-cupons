package br.com.daniela.enviocupons.domain.repository;

import br.com.daniela.enviocupons.domain.model.ClienteId;
import br.com.daniela.enviocupons.domain.model.EnvioCupom;
import br.com.daniela.enviocupons.domain.model.EnvioCupomId;
import java.util.List;
import java.util.Optional;

public interface EnvioCupomRepository {
   EnvioCupom salvar(EnvioCupom envioCupom);

   Optional<EnvioCupom> buscarPorId(EnvioCupomId id);

   List<EnvioCupom> buscarPorClienteId(ClienteId clienteId);

   List<EnvioCupom> listarTodos();

   void excluir(EnvioCupomId id);
}
