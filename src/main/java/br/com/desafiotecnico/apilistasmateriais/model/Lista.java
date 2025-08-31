package br.com.desafiotecnico.apilistasmateriais.model;

import jakarta.persistence.*;
import lombok.*;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.util.HashSet;
import java.util.Set;

/**
 * Representa a entidade "Lista" no banco de dados.
 * <p>
 * Cada instância desta classe corresponde a uma linha na tabela "lista".
 * A anotação {@code @EqualsAndHashCode(of = "id")} é usada para garantir que a igualdade
 * e o hash code sejam baseados apenas no ID, o que é uma prática recomendada para entidades JPA.
 * O campo 'materiais' é excluído do {@code @ToString} para evitar LazyInitializationException.
 */
@Entity
@Table(name = "lista")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString
@SQLDelete(sql = "UPDATE lista SET ativo = false WHERE id = ?")
@Where(clause = "ativo = true")
public class Lista {

    /**
     * Identificador único da lista, gerado automaticamente pelo banco de dados.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Código único da lista, definido pelo usuário (ex: "LML001").
     * É uma chave de negócio, não pode ser nula e deve ser única na tabela.
     */
    @Column(nullable = false, unique = true, length = 6)
    private String codigo;

    /**
     * Título descritivo da lista.
     * Não pode ser nulo.
     */
    @Column(nullable = false)
    private String titulo;

    /**
     * Tipo da lista.
     * Armazenado como uma String no banco de dados para maior clareza.
     * O tamanho da coluna foi ajustado para acomodar os nomes dos enums.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private TipoLista tipo;

    /**
     * Flag que controla a exclusão lógica da lista.
     * Quando 'true', a lista é considerada ativa e aparecerá nas consultas.
     * Quando 'false', é considerada 'deletada' e será omitida pela cláusula {@code @Where}.
     */
    @Column(nullable = false)
    private boolean ativo = true;

    /**
     * Conjunto de materiais associados a esta lista.
     * <p>
     * - {@code @OneToMany}: Define uma relação de um-para-muitos com {@link ListaMaterial}.
     * - {@code mappedBy = "lista"}: Indica que a entidade {@link ListaMaterial} é a dona do relacionamento (possui a coluna de chave estrangeira).
     * - {@code cascade = CascadeType.ALL}: Propaga todas as operações de ciclo de vida (salvar, atualizar, excluir) da Lista para seus ListaMaterial associados.
     * - {@code orphanRemoval = true}: Garante que, se um ListaMaterial for removido desta coleção, ele também será excluído do banco de dados.
     * - {@code fetch = FetchType.LAZY}: Os materiais só serão carregados do banco de dados quando forem explicitamente acessados, otimizando a performance.
     */
    @ToString.Exclude
    @OneToMany(mappedBy = "lista", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<ListaMaterial> materiais = new HashSet<>();
}
