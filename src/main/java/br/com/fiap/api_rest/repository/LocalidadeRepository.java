package br.com.fiap.api_rest.repository;

import br.com.fiap.api_rest.model.Localidade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface LocalidadeRepository extends JpaRepository<Localidade, UUID> {
}
