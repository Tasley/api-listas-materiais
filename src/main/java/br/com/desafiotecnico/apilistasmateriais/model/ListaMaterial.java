package br.com.desafiotecnico.apilistasmateriais.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entidade associativa que representa a relação entre uma {@link Lista} e um {@link Material}.
 * <p>
 * Esta classe funciona como uma tabela de junção (join table) com um atributo extra: a {@code quantidade}.
 * Ela utiliza uma chave primária composta ({@link ListaMaterialId}) para garantir que cada material
 * apareça apenas uma vez por lista.
 * <p>
 * As anotações do Lombok foram ajustadas para seguir as melhores práticas com JPA:
 * - {@code @EqualsAndHashCode(of = "id")}: A igualdade é baseada apenas na chave primária composta.
 * - {@code @ToString(exclude = {"lista", "material"})}: Evita recursão e {@code LazyInitializationException}
 *   ao imprimir o objeto.
 */
@Entity
@Table(name = "lista_material")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(exclude = {"lista", "material"})
public class ListaMaterial {

    /**
     * Chave primária composta que combina o ID da lista e o ID do material.
     */
    @EmbeddedId
    private ListaMaterialId id;

    /**
     * A lista à qual este item pertence.
     * - {@code @ManyToOne}: Define a relação muitos-para-um com a entidade {@link Lista}.
     * - {@code fetch = FetchType.LAZY}: A lista associada só será carregada do banco de dados quando for acessada.
     * - {@code @MapsId("listaId")}: Mapeia o campo {@code listaId} da chave embutida ({@link ListaMaterialId})
     *   para a chave estrangeira desta associação.
     * - {@code @JoinColumn}: Especifica a coluna de chave estrangeira na tabela "lista_material".
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("listaId")
    @JoinColumn(name = "lista_id")
    private Lista lista;

    /**
     * O material que faz parte desta lista.
     * - {@code @ManyToOne}: Define a relação muitos-para-um com a entidade {@link Material}.
     * - {@code @MapsId("materialId")}: Mapeia o campo {@code materialId} da chave embutida ({@link ListaMaterialId})
     *   para a chave estrangeira desta associação.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("materialId")
    @JoinColumn(name = "material_id")
    private Material material;

    /**
     * A quantidade do material especificado para esta lista.
     * Não pode ser nula.
     */
    @Column(nullable = false)
    private Integer quantidade;

    /**
     * Construtor para criar uma nova associação entre uma lista e um material.
     *
     * @param lista      A entidade {@link Lista} a ser associada.
     * @param material   A entidade {@link Material} a ser associada.
     * @param quantidade A quantidade do material na lista.
     */
    public ListaMaterial(Lista lista, Material material, Integer quantidade) {
        this.lista = lista;
        this.material = material;
        this.quantidade = quantidade;
        // Cria a chave primária composta a partir dos IDs das entidades associadas.
        this.id = new ListaMaterialId(lista.getId(), material.getId());
    }
}
