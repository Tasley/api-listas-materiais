package br.com.desafiotecnico.apilistasmateriais.controller;

import br.com.desafiotecnico.apilistasmateriais.dto.MaterialDTO;
import br.com.desafiotecnico.apilistasmateriais.dto.MaterialUpdateDTO;
import br.com.desafiotecnico.apilistasmateriais.model.Material;
import br.com.desafiotecnico.apilistasmateriais.service.MaterialService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para o gerenciamento de materiais.
 */
@RestController
@RequestMapping("/api/materiais")
@RequiredArgsConstructor
public class MaterialController {

    private final MaterialService materialService;

    /**
     * Cria um novo material.
     *
     * @param materialDTO DTO com os dados para a criação do material.
     * @return O material recém-criado com status 201 (Created).
     */
    @PostMapping
    public ResponseEntity<Material> criarMaterial(@Valid @RequestBody MaterialDTO materialDTO) {
        Material novoMaterial = materialService.criarMaterial(materialDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoMaterial);
    }

    /**
     * Busca um material pelo seu código único.
     *
     * @param codigo O código do material a ser buscado.
     * @return O material encontrado com status 200 (OK).
     */
    @GetMapping("/{codigo}")
    public ResponseEntity<Material> buscarMaterialPorCodigo(@PathVariable String codigo) {
        Material material = materialService.buscarPorCodigo(codigo);
        return ResponseEntity.ok(material);
    }

    /**
     * Atualiza a descrição de um material existente.
     *
     * @param codigo O código do material a ser atualizado.
     * @param materialUpdateDTO DTO com a nova descrição do material.
     * @return O material atualizado com status 200 (OK).
     */
    @PutMapping("/{codigo}")
    public ResponseEntity<Material> atualizarMaterial(@PathVariable String codigo, @Valid @RequestBody MaterialUpdateDTO materialUpdateDTO) {
        Material materialAtualizado = materialService.atualizarMaterial(codigo, materialUpdateDTO);
        return ResponseEntity.ok(materialAtualizado);
    }

    /**
     * Exclui um material com base no seu código.
     *
     * @param codigo O código do material a ser excluído.
     * @return Resposta com status 204 (No Content) em caso de sucesso.
     */
    @DeleteMapping("/{codigo}")
    public ResponseEntity<Void> deletarMaterial(@PathVariable String codigo) {
        materialService.deletarMaterial(codigo);
        return ResponseEntity.noContent().build();
    }
}
