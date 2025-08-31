package br.com.desafiotecnico.apilistasmateriais.model;

import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

/**
 * Representa a chave primária composta para a entidade {@link ListaMaterial}.
 * <p>
 * Uma chave primária composta é necessária porque a tabela {@code lista_material}
 * é uma tabela de junção que conecta {@link Lista} e {@link Material},
 * e a combinação do ID da lista e do ID do material identifica unicamente cada linha.
 * <p>
 * A classe é anotada com {@link Embeddable} para que possa ser incorporada
 * em outra entidade e implementa {@link Serializable} como exigido pela especificação JPA
 * para classes de chave primária. O uso de {@code @EqualsAndHashCode} garante que
 * a igualdade seja corretamente avaliada com base em todos os campos da chave.
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class ListaMaterialId implements Serializable {

    /**
     * Corresponde à coluna 'lista_id' na tabela 'lista_material'.
     * Faz parte da chave primária composta e é uma chave estrangeira para a entidade {@link Lista}.
     */
    private Long listaId;

    /**
     * Corresponde à coluna 'material_id' na tabela 'lista_material'.
     * Faz parte da chave primária composta e é uma chave estrangeira para a entidade {@link Material}.
     */
    private Long materialId;
}
