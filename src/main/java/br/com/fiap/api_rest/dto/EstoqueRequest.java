package br.com.fiap.api_rest.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record EstoqueRequest(
        @NotNull(message = "O id do produto é obrigatório")
        UUID produtoId,
        @NotNull(message = "O id da localidade é obrigatório")
        UUID localidadeId,
        @NotNull(message = "A quantidade é obrigatória")
        @Min(value = 0, message = "A quantidade deve ser maior ou igual a 0")
        Integer quantidade
) {
}
