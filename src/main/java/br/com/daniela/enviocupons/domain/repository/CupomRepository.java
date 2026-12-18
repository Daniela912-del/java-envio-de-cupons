package br.com.daniela.enviocupons.domain.repository;

import br.com.daniela.enviocupons.domain.model.Cupom;
import br.com.daniela.enviocupons.domain.model.CupomId;
import java.util.List;
import java.util.Optional;

public interface CupomRepository {
   Cupom salvar(Cupom cupom);

   Optional<Cupom> buscarPorId(CupomId id);

   Optional<Cupom> buscarPorCodigo(String codigo);

   List<Cupom> listarTodos();

   void excluir(CupomId id);
}
