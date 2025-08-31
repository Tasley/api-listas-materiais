package br.com.desafiotecnico.apilistasmateriais.dto;

import br.com.desafiotecnico.apilistasmateriais.model.TipoLista;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * DTO (Data Transfer Object) para a criação de uma nova lista de materiais.
 * <p>
 * Este record encapsula os dados necessários para criar uma lista, aplicando validações
 * para garantir a integridade dos dados desde a entrada na API.
 *
 * @param codigo O código único da lista, que deve seguir o formato "LML" ou "LMC" seguido por 3 dígitos.
 * @param titulo O título da lista, com um limite de 255 caracteres.
 * @param tipo   O tipo da lista, que deve ser um dos valores definidos no enum {@link TipoLista}.
 */
public record ListaDTO(

        /**
         * Código da lista.
         * - {@code @NotBlank}: Garante que o código não seja nulo ou vazio.
         * - {@code @Pattern}: Valida o formato do código, que deve começar com "LML" ou "LMC"
         *   e ser seguido por exatamente três dígitos numéricos (ex: "LML001", "LMC123").
         */
        @NotBlank(message = "O código é obrigatório.")
        @Pattern(regexp = "^(LML|LMC)\\\\d{3}$", message = "O código da lista deve iniciar com LML ou LMC seguido de 3 números.")
        String codigo,

        /**
         * Título da lista.
         * - {@code @NotBlank}: Assegura que o título não seja nulo ou vazio.
         * - {@code @Size}: Limita o comprimento do título a um máximo de 255 caracteres.
         */
        @NotBlank(message = "O título é obrigatório.")
        @Size(max = 255, message = "O título não pode exceder 255 caracteres.")
        String titulo,

        /**
         * Tipo da lista.
         * - {@code @NotNull}: Garante que o tipo da lista seja especificado.
         *   O valor deve corresponder a uma das constantes do enum {@link TipoLista}.
         */
        @NotNull(message = "O tipo é obrigatório.")
        TipoLista tipo
) {
}
