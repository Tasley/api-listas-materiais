package br.com.desafiotecnico.apilistasmateriais.repository;

import br.com.desafiotecnico.apilistasmateriais.model.Lista;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

/**
 * Repositório Spring Data JPA para a entidade {@link Lista}.
 * <p>
 * Esta interface fornece automaticamente as operações de CRUD (Create, Read, Update, Delete)
 * para a entidade Lista, além de permitir a definição de métodos de consulta customizados.
 */
@Repository
public interface ListaRepository extends JpaRepository<Lista, Long> {

    /**
     * Busca uma lista pelo seu código de negócio único.
     *
     * @param codigo O código da lista a ser procurada.
     * @return Um {@link Optional} contendo a lista encontrada, ou um Optional vazio se nenhuma lista com o código for encontrada.
     */
    Optional<Lista> findByCodigo(String codigo);

    /**
     * Verifica de forma otimizada se já existe uma lista com o código especificado.
     *
     * @param codigo O código a ser verificado.
     * @return {@code true} se uma lista com o código já existe, {@code false} caso contrário.
     */
    boolean existsByCodigo(String codigo);

    /**
     * Verifica se uma lista com o código especificado existe, incluindo registros marcados como inativos (exclusão lógica).
     * <p>
     * Este método é crucial para garantir a unicidade do código em toda a tabela,
     * evitando que um novo registro seja criado com o mesmo código de um item que foi logicamente excluído.
     *
     * @param codigo O código a ser verificado em todos os registros (ativos e inativos).
     * @return {@code true} se uma lista com o código já existe (ativa ou inativa), {@code false} caso contrário.
     */
    @Query("SELECT COUNT(l) > 0 FROM Lista l WHERE l.codigo = :codigo")
    boolean existsByCodigoInAllLists(String codigo);

}
