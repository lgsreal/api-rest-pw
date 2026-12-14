package br.com.fiap.api_rest.mapper;

import br.com.fiap.api_rest.dto.EstoqueResponse;
import br.com.fiap.api_rest.model.Estoque;
import org.springframework.stereotype.Component;

@Component
public class EstoqueMapper {
    public EstoqueResponse estoqueToResponse(Estoque estoque) {
        return new EstoqueResponse(
                estoque.getId(),
                estoque.getProduto().getId(),
                estoque.getProduto().getNome(),
                estoque.getLocalidade().getId(),
                estoque.getLocalidade().getNome(),
                estoque.getQuantidade()
        );
    }
}
