package br.com.fiap.api_rest.dto;

import java.util.UUID;

public record EstoqueResponse(
        UUID id,
        UUID produtoId,
        String produtoNome,
        UUID localidadeId,
        String localidadeNome,
        int quantidade
) {
}
