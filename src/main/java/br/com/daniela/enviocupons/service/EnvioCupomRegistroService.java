package br.com.daniela.enviocupons.service;

import br.com.daniela.enviocupons.domain.model.EnvioCupom;
import br.com.daniela.enviocupons.domain.repository.EnvioCupomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Mantém as transações de gravação curtas, fora da chamada externa. */
@Service
public class EnvioCupomRegistroService {
    private final EnvioCupomRepository repository;

    public EnvioCupomRegistroService(EnvioCupomRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public EnvioCupom registrar(EnvioCupom envio) {
        return repository.salvar(envio);
    }
}
