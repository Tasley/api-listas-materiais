package br.com.desafiotecnico.apilistasmateriais.model;

import jakarta.persistence.*;
import lombok.*;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

/**
 * Representa a entidade "Material" no banco de dados.
 * <p>
 * Cada instância desta classe corresponde a uma linha na tabela "material".
 * A anotação {@code @EqualsAndHashCode(of = "id")} é usada para garantir que a igualdade
 * e o hash code sejam baseados apenas no ID, uma prática recomendada para entidades JPA.
 */
@Entity
@Table(name = "material")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString
@SQLDelete(sql = "UPDATE material SET ativo = false WHERE id = ?")
@Where(clause = "ativo = true")
public class Material {

    /**
     * Identificador único do material, gerado automaticamente pelo banco de dados.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Código único do material, definido pelo usuário (ex: "ABC-123-456").
     * É uma chave de negócio, não pode ser nula e deve ser única na tabela.
     */
    @Column(nullable = false, unique = true, length = 11)
    private String codigo;

    /**
     * Descrição detalhada do material.
     * Armazenada como um tipo TEXT no banco de dados para permitir descrições longas.
     */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String descricao;

    /**
     * Flag que controla a exclusão lógica do material.
     * Quando 'true', o material é consideradao ativo e aparecerá nas consultas.
     * Quando 'false', é considerado 'deletado' e será omitida pela cláusula {@code @Where}.
     */
    @Column(nullable = false)
    private boolean ativo = true;

}
