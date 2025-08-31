package br.com.desafiotecn/**
     * Adiciona um novo material a uma lista existente.
     *
     * @param codigoLista O código da lista onde o material será adicionado.
     * @param request DTO com os dados do material a ser adicionado.
     * @return A lista atualizada com o novo material, com status 200 (OK).
     */ico.apilistasmateriais.service;

import br.com.desafiotecnico.apilistasmateriais.dto.MaterialDTO;
import br.com.desafiotecnico.apilistasmateriais.dto.MaterialUpdateDTO;
import br.com.desafiotecnico.apilistasmateriais.model.Material;
import br.com.desafiotecnico.apilistasmateriais.repository.ListaMaterialRepository;
import br.com.desafiotecnico.apilistasmateriais.repository.MaterialRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Camada de serviço responsável por conter toda a lógica de negócio
 * relacionada à entidade Material.
 */
@Service
@RequiredArgsConstructor
public class MaterialService {

    private final MaterialRepository materialRepository;
    private final ListaMaterialRepository listaMaterialRepository;

    /**
     * Cria um novo material no sistema, validando as regras de negócio.
     *
     * @param dto DTO contendo os dados para a criação do material.
     * @return A entidade {@link Material} recém-criada e persistida.
     * @throws IllegalArgumentException se o código do material já existir ou for inválido.
     */
    @Transactional
    public Material criarMaterial(MaterialDTO dto) {
        validarCodigoMaterial(dto.codigo());

        if (materialRepository.existsByCodigoInAllMaterials(dto.codigo())) {
            throw new IllegalArgumentException("Já existe um material com o código: " + dto.codigo());
        }

        Material novoMaterial = new Material();
        novoMaterial.setCodigo(dto.codigo());
        novoMaterial.setDescricao(dto.descricao());

        return materialRepository.save(novoMaterial);
    }

    /**
     * Atualiza a descrição de um material existente.
     *
     * @param codigo O código do material a ser atualizado.
     * @param dto    DTO contendo a nova descrição.
     * @return A entidade {@link Material} atualizada e persistida.
     * @throws EntityNotFoundException se o material com o código fornecido não for encontrado.
     */
    @Transactional
    public Material atualizarMaterial(String codigo, MaterialUpdateDTO dto) {
        Material material = buscarPorCodigo(codigo);
        material.setDescricao(dto.descricao());
        return materialRepository.save(material);
    }

    /**
     * Exclui um material do sistema, desde que ele não esteja associado a nenhuma lista.
     *
     * @param codigo O código do material a ser excluído.
     * @throws EntityNotFoundException se o material com o código fornecido não for encontrado.
     * @throws IllegalStateException   se o material estiver associado a uma ou mais listas, impedindo a exclusão.
     */
    @Transactional
    public void deletarMaterial(String codigo) {
        Material material = buscarPorCodigo(codigo);

        // Regra de negócio: Não permitir exclusão se o material estiver vinculado a alguma lista.
        if (listaMaterialRepository.existsByMaterialId(material.getId())) {
            throw new IllegalStateException("Não é possível excluir o material, pois ele está associado a uma ou mais listas.");
        }

        materialRepository.delete(material);
    }

    /**
     * Método público para buscar um material pelo seu código.
     * Este método é utilizado externamente, por isso permanece público.
     *
     * @param codigo O código do material.
     * @return A entidade {@link Material} encontrada.
     * @throws EntityNotFoundException se nenhum material for encontrado com o código fornecido.
     */
    public Material buscarPorCodigo(String codigo) {
        return materialRepository.findByCodigo(codigo)
                .orElseThrow(() -> new EntityNotFoundException("Material não encontrado com o código: " + codigo));
    }

    /**
     * Método auxiliar privado para validar as regras de negócio do código do material.
     *
     * @param codigo O código a ser validado.
     * @throws IllegalArgumentException se o código for inválido.
     */
    private void validarCodigoMaterial(String codigo) {
        if (codigo.endsWith("000")) {
            throw new IllegalArgumentException("Código do material não pode terminar em 000.");
        }
    }
}
