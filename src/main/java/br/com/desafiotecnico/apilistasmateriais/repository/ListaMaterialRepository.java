package br.com.desafiotecnico.apilistasmateriais.repository;

import br.com.desafiotecnico.apilistasmateriais.model.ListaMaterial;
import br.com.desafiotecnico.apilistasmateriais.model.ListaMaterialId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositório Spring Data JPA para a entidade de associação {@link ListaMaterial}.
 * <p>
 * Esta interface gerencia a tabela de junção entre {@link br.com.desafiotecnico.apilistasmateriais.model.Lista}
 * e {@link br.com.desafiotecnico.apilistasmateriais.model.Material}, usando a chave primária composta {@link ListaMaterialId}.
 */
@Repository
public interface ListaMaterialRepository extends JpaRepository<ListaMaterial, ListaMaterialId> {

    /**
     * Verifica de forma otimizada se um material específico já está associado a alguma lista.
     * <p>
     * Este método é útil para, por exemplo, impedir a exclusão de um material que ainda está
     * sendo referenciado em uma ou mais listas.
     *
     * @param materialId O ID do material a ser verificado.
     * @return {@code true} se o material estiver em pelo menos uma lista, {@code false} caso contrário.
     */
    boolean existsByMaterialId(Long materialId);

    /**
     * Verifica se uma combinação específica de lista e material já existe na tabela de associação.
     * <p>
     * Este é o método mais eficiente para checar se um material já foi adicionado a uma determinada lista
     * antes de tentar uma nova inserção.
     *
     * @param listaId    O ID da lista.
     * @param materialId O ID do material.
     * @return {@code true} se a associação já existe, {@code false} caso contrário.
     */
    boolean existsById_ListaIdAndId_MaterialId(Long listaId, Long materialId);
}
