package br.com.desafiotecnico.apilistasmateriais.repository;

import br.com.desafiotecnico.apilistasmateriais.model.Material;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

/**
 * Repositório Spring Data JPA para a entidade {@link Material}.
 * <p>
 * Esta interface fornece automaticamente as operações de CRUD (Create, Read, Update, Delete)
 * para a entidade Material, além de permitir a definição de métodos de consulta customizados.
 */
@Repository
public interface MaterialRepository extends JpaRepository<Material, Long> {

    /**
     * Busca um material pelo seu código de negócio único.
     *
     * @param codigo O código do material a ser procurado.
     * @return Um {@link Optional} contendo o material encontrado, ou um Optional vazio se nenhum material com o código for encontrado.
     */
    Optional<Material> findByCodigo(String codigo);

    /**
     * Verifica de forma otimizada se já existe um material com o código especificado.
     *
     * @param codigo O código a ser verificado.
     * @return {@code true} se um material com o código já existe, {@code false} caso contrário.
     */
    boolean existsByCodigo(String codigo);

    /**
     * Verifica se um material com o código especificado existe, incluindo registros marcados como inativos (exclusão lógica).
     * <p>
     * Este método é crucial para garantir a unicidade do código em toda a tabela,
     * evitando que um novo registro seja criado com o mesmo código de um item que foi logicamente excluído.
     *
     * @param codigo O código a ser verificado em todos os registros (ativos e inativos).
     * @return {@code true} se um material com o código já existe (ativo ou inativo), {@code false} caso contrário.
     */
    @Query("SELECT COUNT(m) > 0 FROM Material m WHERE m.codigo = :codigo")
    boolean existsByCodigoInAllMaterials(String codigo);
}
