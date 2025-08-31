package br.com.desafiotecnico.apilistasmateriais.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * DTO (Data Transfer Object) para a criação de um novo material.
 * <p>
 * Este record encapsula os dados necessários para criar um material, aplicando validações
 * para garantir a integridade dos dados desde a entrada na API.
 *
 * @param codigo    O código único do material, que deve seguir o formato "XXX-000-000".
 * @param descricao A descrição do material, que não pode ser nula ou vazia.
 */
public record MaterialDTO(

        /**
         * Código único do material.
         * - {@code @NotBlank}: Garante que o código não seja nulo ou vazio.
         * - {@code @Pattern}: Valida o formato do código, que deve ser três letras maiúsculas,
         *   seguidas por um hífen, três dígitos, outro hífen e mais três dígitos (ex: "ABC-123-456").
         */
        @NotBlank(message = "O código é obrigatório.")
        @Pattern(regexp = "^[A-Z]{3}-\\\\d{3}-\\\\d{3}$", message = "O código do material deve seguir o padrão XXX-000-000.")
        String codigo,

        /**
         * Descrição do material.
         * - {@code @NotBlank}: Assegura que a descrição não seja nula nem composta apenas por espaços em branco.
         */
        @NotBlank(message = "A descrição é obrigatória.")
        String descricao
) {
}
