package br.com.fiap.api_rest.repository;

import br.com.fiap.api_rest.model.Estoque;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EstoqueRepository extends JpaRepository<Estoque, UUID> {
    Optional<Estoque> findByProdutoIdAndLocalidadeId(UUID produtoId, UUID localidadeId);
    List<Estoque> findByProdutoId(UUID produtoId);
    List<Estoque> findByLocalidadeId(UUID localidadeId);
}
