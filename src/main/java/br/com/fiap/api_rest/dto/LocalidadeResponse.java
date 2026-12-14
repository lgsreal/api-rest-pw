package br.com.fiap.api_rest.dto;

import org.springframework.hateoas.Link;

import java.util.UUID;

public record LocalidadeResponse(
        UUID id,
        String nome,
        String cidade,
        String estado,
        String endereco,
        String cep,
        boolean ativo,
        Link link
) {
}
