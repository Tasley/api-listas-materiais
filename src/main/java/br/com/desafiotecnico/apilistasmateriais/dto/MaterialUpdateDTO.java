package br.com.desafiotecnico.apilistasmateriais.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO (Data Transfer Object) para a atualização da descrição de um material.
 * <p>
 * Este record é usado para encapsular a nova descrição de um material, garantindo que o dado
 * seja válido antes de ser processado pela camada de serviço.
 *
 * @param descricao A nova descrição para o material, que não pode ser nula ou vazia.
 */
public record MaterialUpdateDTO(

        /**
         * Nova descrição do material.
         * - {@code @NotBlank}: Garante que a descrição não seja nula nem composta apenas por espaços em branco.
         */
        @NotBlank(message = "A descrição é obrigatória.")
        String descricao
) {
}
