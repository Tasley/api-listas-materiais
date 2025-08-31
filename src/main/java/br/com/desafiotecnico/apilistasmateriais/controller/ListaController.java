package br.com.desafiotecnico.apilistasmateriais.controller;

import br.com.desafiotecnico.apilistasmateriais.dto.AddMaterialRequest;
import br.com.desafiotecnico.apilistasmateriais.dto.ListaDTO;
import br.com.desafiotecnico.apilistasmateriais.dto.ListaUpdateDTO;
import br.com.desafiotecnico.apilistasmateriais.dto.UpdateQuantidadeRequest;
import br.com.desafiotecnico.apilistasmateriais.model.Lista;
import br.com.desafiotecnico.apilistasmateriais.service.ListaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para o gerenciamento de listas de materiais.
 */
@RestController
@RequestMapping("/api/listas")
@RequiredArgsConstructor
public class ListaController {

    private final ListaService listaService;

    /**
     * Cria uma nova lista de materiais.
     *
     * @param listaDTO DTO com os dados para a criação da lista.
     * @return A lista recém-criada com status 201 (Created).
     */
    @PostMapping
    public ResponseEntity<Lista> criarLista(@Valid @RequestBody ListaDTO listaDTO) {
        Lista novaLista = listaService.criarLista(listaDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(novaLista);
    }

    /**
     * Busca uma lista de materiais pelo seu código único.
     *
     * @param codigo O código da lista a ser buscada.
     * @return A lista encontrada com status 200 (OK).
     */
    @GetMapping("/{codigo}")
    public ResponseEntity<Lista> buscarListaPorCodigo(@PathVariable String codigo) {
        Lista lista = listaService.findListaByCodigo(codigo);
        return ResponseEntity.ok(lista);
    }

    /**
     * Atualiza o título de uma lista de materiais existente.
     *
     * @param codigo O código da lista a ser atualizada.
     * @param listaUpdateDTO DTO com o novo título da lista.
     * @return A lista atualizada com status 200 (OK).
     */
    @PatchMapping("/{codigo}")
    public ResponseEntity<Lista> atualizarLista(@PathVariable String codigo, @Valid @RequestBody ListaUpdateDTO listaUpdateDTO) {
        Lista listaAtualizada = listaService.atualizarLista(codigo, listaUpdateDTO);
        return ResponseEntity.ok(listaAtualizada);
    }

    /**
     * Exclui uma lista de materiais com base no seu código.
     *
     * @param codigo O código da lista a ser excluída.
     * @return Resposta com status 204 (No Content) em caso de sucesso.
     */
    @DeleteMapping("/{codigo}")
    public ResponseEntity<Void> deletarLista(@PathVariable String codigo) {
        listaService.deletarLista(codigo);
        return ResponseEntity.noContent().build();
    }

    /**
     * Adiciona um novo material a uma lista existente.
     *
     * @param codigoLista O código da lista onde o material será adicionado.
     * @param request DTO com os dados do material a ser adicionado.
     * @return A lista atualizada com o novo material, com status 200 (OK).
     */
    @PostMapping("/{codigoLista}/materiais")
    public ResponseEntity<Lista> adicionarMaterial(@PathVariable String codigoLista, @Valid @RequestBody AddMaterialRequest request) {
        Lista listaAtualizada = listaService.adicionarMaterial(codigoLista, request);
        return ResponseEntity.ok(listaAtualizada);
    }

    /**
     * Solicita a impressão de uma lista de materiais no console do servidor.
     *
     * @param codigoLista O código da lista a ser impressa.
     * @return Resposta com status 204 (No Content) para indicar que a ação foi processada.
     */
    @PostMapping("/{codigoLista}/imprimir")
    public ResponseEntity<Void> imprimirLista(@PathVariable String codigoLista) {
        listaService.imprimirLista(codigoLista);
        return ResponseEntity.noContent().build();
    }

    /**
     * Endpoint para remover um material de uma lista específica.
     *
     * @param codigoLista    O código da lista da qual o material será removido.
     * @param codigoMaterial O código do material a ser removido.
     * @return Status 204 (No Content) em caso de sucesso.
     */
    @DeleteMapping("/{codigoLista}/materiais/{codigoMaterial}")
    public ResponseEntity<Void> removerMaterialDaLista(@PathVariable String codigoLista, @PathVariable String codigoMaterial) {
        listaService.removerMaterial(codigoLista, codigoMaterial);
        return ResponseEntity.noContent().build();
    }

    /**
     * Endpoint para atualizar a quantidade de um material em uma lista.
     *
     * @param codigoLista    O código da lista.
     * @param codigoMaterial O código do material.
     * @param request        DTO contendo a nova quantidade.
     * @return A entidade Lista atualizada com a nova quantidade.
     */
    @PatchMapping("/{codigoLista}/materiais/{codigoMaterial}")
    public ResponseEntity<Lista> atualizarQuantidadeMaterial(
            @PathVariable String codigoLista,
            @PathVariable String codigoMaterial,
            @Valid @RequestBody UpdateQuantidadeRequest request) {

        Lista listaAtualizada = listaService.atualizarQuantidadeMaterial(codigoLista, codigoMaterial, request.novaQuantidade());
        return ResponseEntity.ok(listaAtualizada);
    }
}
