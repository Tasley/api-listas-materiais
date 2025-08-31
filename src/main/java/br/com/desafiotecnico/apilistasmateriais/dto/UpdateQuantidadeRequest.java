package br.com.desafiotecnico.apilistasmateriais.dto;

import jakarta.validation.constraints.Min;

public record UpdateQuantidadeRequest(
        @Min(value = 1, message = "A quantidade deve ser no mínimo 1.")
        int novaQuantidade
) {}