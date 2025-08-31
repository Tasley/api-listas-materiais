package br.com.desafiotecnico.apilistasmateriais.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO (Data Transfer Object) para a atualização do título de uma lista de materiais.
 * <p>
 * Este record é usado para encapsular o novo título de uma lista, garantindo que o dado
 * seja válido antes de ser processado pela camada de serviço.
 *
 * @param titulo O novo título para a lista, que não pode ser nulo ou vazio e deve ter no máximo 255 caracteres.
 */
public record ListaUpdateDTO(

        /**
         * Novo título da lista.
         * - {@code @NotBlank}: Garante que o título não seja nulo nem composto apenas por espaços em branco.
         * - {@code @Size}: Limita o comprimento do título a um máximo de 255 caracteres.
         */
        @NotBlank(message = "O título é obrigatório.")
        @Size(max = 255, message = "O título não pode exceder 255 caracteres.")
        String titulo
) {
}
