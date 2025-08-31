package br.com.desafiotecnico.apilistasmateriais.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * DTO (Data Transfer Object) para representar a requisição de adição de um material a uma lista.
 * <p>
 * Utiliza um {@code record} do Java para garantir a imutabilidade dos dados e reduzir código boilerplate,
 * como construtores, getters, equals, hashCode e toString.
 *
 * @param codigoMaterial O código único do material a ser adicionado. Não pode ser nulo ou vazio.
 * @param quantidade     A quantidade do material a ser adicionado. Deve ser um valor maior que zero.
 */
public record AddMaterialRequest(

        /**
         * Valida que o código do material não é nulo nem composto apenas por espaços em branco.
         * A mensagem de erro é personalizada para maior clareza.
         */
        @NotBlank(message = "O código do material é obrigatório.")
        String codigoMaterial,

        /**
         * Garante que a quantidade seja no mínimo 1.
         * A mensagem de erro informa a restrição de forma clara.
         */
        @Min(value = 1, message = "A quantidade deve ser maior que zero.")
        int quantidade
) {
}
