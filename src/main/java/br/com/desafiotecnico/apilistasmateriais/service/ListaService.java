package br.com.desafiotecnico.apilistasmateriais.service;

import br.com.desafiotecnico.apilistasmateriais.dto.AddMaterialRequest;
import br.com.desafiotecnico.apilistasmateriais.dto.ListaDTO;
import br.com.desafiotecnico.apilistasmateriais.dto.ListaUpdateDTO;
import br.com.desafiotecnico.apilistasmateriais.model.Lista;
import br.com.desafiotecnico.apilistasmateriais.model.ListaMaterial;
import br.com.desafiotecnico.apilistasmateriais.model.Material;
import br.com.desafiotecnico.apilistasmateriais.model.TipoLista;
import br.com.desafiotecnico.apilistasmateriais.repository.ListaMaterialRepository;
import br.com.desafiotecnico.apilistasmateriais.repository.ListaRepository;
import br.com.desafiotecnico.apilistasmateriais.repository.MaterialRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.logging.Logger;

/**
 * Camada de serviço responsável por conter toda a lógica de negócio
 * relacionada à entidade Lista.
 * <p>
 * Esta classe utiliza a anotação {@code @Transactional} para garantir que as operações
 * com o banco de dados sejam atômicas.
 */

@Slf4j
@Service
@RequiredArgsConstructor // Injeção de dependências via construtor (melhor prática)
public class ListaService {

    // Repositórios para acesso à camada de dados
    private final ListaRepository listaRepository;
    private final MaterialRepository materialRepository;
    private final ListaMaterialRepository listaMaterialRepository;

    /**
     * Cria uma nova lista no sistema, validando as regras de negócio.
     *
     * @param dto DTO contendo os dados para a criação da lista.
     * @return A entidade {@link Lista} recém-criada e persistida.
     * @throws IllegalArgumentException se o código da lista já existir, for inválido ou
     *                                  não corresponder ao tipo da lista.
     */
    @Transactional
    public Lista criarLista(ListaDTO dto) {
        // 1. Valida as regras de negócio do código (prefixo e sufixo "000")
        validarCodigoLista(dto.codigo(), dto.tipo());

        // 2. Garante a unicidade do código antes de salvar, usando um método otimizado do repositório.
        if (listaRepository.existsByCodigoInAllLists(dto.codigo())) {
            throw new IllegalArgumentException("Já existe uma lista com o código: " + dto.codigo());
        }

        // 3. Mapeia o DTO para a entidade e a salva
        Lista novaLista = new Lista();
        novaLista.setCodigo(dto.codigo());
        novaLista.setTitulo(dto.titulo());
        novaLista.setTipo(dto.tipo());

        return listaRepository.save(novaLista);
    }

    /**
     * Atualiza o título de uma lista existente.
     *
     * @param codigo O código da lista a ser atualizada.
     * @param dto    DTO contendo o novo título.
     * @return A entidade {@link Lista} atualizada e persistida.
     * @throws EntityNotFoundException se a lista com o código fornecido não for encontrada.
     */
    @Transactional
    public Lista atualizarLista(String codigo, ListaUpdateDTO dto) {
        Lista lista = findListaByCodigo(codigo);
        lista.setTitulo(dto.titulo());
        return listaRepository.save(lista);
    }

    /**
     * Exclui uma lista do sistema com base no seu código.
     * <p>
     * Graças à configuração {@code CascadeType.ALL} e {@code orphanRemoval=true} na entidade Lista,
     * todas as entradas associadas na tabela "lista_material" são removidas automaticamente.
     *
     * @param codigo O código da lista a ser excluída.
     * @throws EntityNotFoundException se a lista com o código fornecido não for encontrada.
     */
    @Transactional
    public void deletarLista(String codigo) {
        Lista lista = findListaByCodigo(codigo);
        listaRepository.delete(lista);
    }

    /**
     * Adiciona um material a uma lista, com uma quantidade específica.
     *
     * @param codigoLista O código da lista onde o material será adicionado.
     * @param request     DTO com o código do material e a quantidade.
     * @return A entidade {@link Lista} atualizada com o novo material.
     * @throws EntityNotFoundException  se a lista ou o material não forem encontrados.
     * @throws IllegalArgumentException se o material já existir na lista.
     */
    @Transactional
    public Lista adicionarMaterial(String codigoLista, AddMaterialRequest request) {
        Lista lista = findListaByCodigo(codigoLista);
        Material material = materialRepository.findByCodigo(request.codigoMaterial())
                .orElseThrow(() -> new EntityNotFoundException("Material não encontrado com o código: " + request.codigoMaterial()));

        // Regra de negócio: Impede que o mesmo material seja adicionado duas vezes na mesma lista.
        // Esta verificação foi otimizada para usar o repositório, evitando carregar toda a coleção de materiais em memória.
        if (listaMaterialRepository.existsById_ListaIdAndId_MaterialId(lista.getId(), material.getId())) {
            throw new IllegalArgumentException("O material " + request.codigoMaterial() + " já foi adicionado à lista " + codigoLista);
        }

        // Cria a entidade de associação e a adiciona à lista
        ListaMaterial listaMaterial = new ListaMaterial(lista, material, request.quantidade());
        lista.getMateriais().add(listaMaterial);

        // Salva a lista, o que, por cascata, também salvará a nova entidade ListaMaterial.
        return listaRepository.save(lista);
    }

    /**
     * Gera uma representação textual da lista e a exibe no console do servidor.
     * O método foi refatorado para reduzir a duplicação de código.
     *
     * @param codigoLista O código da lista a ser impressa.
     * @throws EntityNotFoundException se a lista com o código fornecido não for encontrada.
     */
    public void imprimirLista(String codigoLista) {
        Lista lista = findListaByCodigo(codigoLista);

        StringBuilder sb = new StringBuilder();
        sb.append("\n============================================\n");

        // Define o título com base no tipo da lista
        String tituloImpressao = lista.getTipo() == TipoLista.LML
                ? "Lista de Material por Linha:"
                : "Lista de Material para Compra:";

        sb.append(tituloImpressao).append("\n");
        String codigoFormatado = formatarCodigoListaParaImpressao(lista.getCodigo());
        sb.append("Identificação: ").append(codigoFormatado).append("\n\n");
        sb.append("Materiais:\n");

        // Itera e formata os materiais (código comum para ambos os tipos)
        lista.getMateriais().forEach(item ->
                sb.append("\tCódigo: ")
                        .append(item.getMaterial().getCodigo())
                        .append("; Quantidade: ")
                        .append(item.getQuantidade())
                        .append("\n")
        );

        // Adiciona o total de materiais apenas para listas do tipo LMC
        if (lista.getTipo() == TipoLista.LMC) {
            int total = lista.getMateriais().stream().mapToInt(ListaMaterial::getQuantidade).sum();
            sb.append("\nTotal de materiais: ").append(total);
        }

        sb.append("\n============================================\n");

        // Imprime o resultado final no console
        log.info("{}", sb);
    }

    /**
     * Método auxiliar privado para buscar uma lista pelo seu código único.
     * Centraliza a lógica de busca e o lançamento de exceção para não ser repetida.
     *
     * @param codigo O código da lista.
     * @return A entidade {@link Lista} encontrada.
     * @throws EntityNotFoundException se nenhuma lista for encontrada com o código fornecido.
     */
    public Lista findListaByCodigo(String codigo) {
        return listaRepository.findByCodigo(codigo)
                .orElseThrow(() -> new EntityNotFoundException("Lista não encontrada com o código: " + codigo));
    }

    /**
     * Método auxiliar privado para centralizar a validação das regras de negócio do código da lista.
     *
     * @param codigo O código a ser validado.
     * @param tipo   O tipo da lista para validar o prefixo.
     * @throws IllegalArgumentException se o código for inválido.
     */
    private void validarCodigoLista(String codigo, TipoLista tipo) {
        if (codigo.endsWith("000")) {
            throw new IllegalArgumentException("Código da lista não pode terminar em 000.");
        }
        if (!codigo.startsWith(tipo.name())) {
            throw new IllegalArgumentException("O prefixo do código (" + codigo.substring(0, 3) + ") não corresponde ao tipo da lista (" + tipo.name() + ").");
        }
    }

    /**
     * Formata o código da lista de "LML123" para "LML-123" apenas para exibição.
     * @param codigo O código original com 6 caracteres.
     * @return O código formatado com um hífen.
     */
    private String formatarCodigoListaParaImpressao(String codigo) {
        return codigo.substring(0, 3) + "-" + codigo.substring(3);
    }

    /**
     * Remove a associação de um material específico de uma lista.
     * <p>
     * A remoção é feita localizando a entidade de junção {@link ListaMaterial} e removendo-a da
     * coleção da lista. Graças à configuração {@code orphanRemoval = true} na entidade {@link Lista},
     * o JPA se encarrega de excluir o registro correspondente da tabela "lista_material"
     * quando a transação for concluída. A operação é transacional para garantir a consistência dos dados.
     *
     * @param codigoLista    O código da lista da qual o material será removido.
     * @param codigoMaterial O código do material a ser removido da lista.
     * @throws EntityNotFoundException se a lista com o {@code codigoLista} não for encontrada,
     * ou se o material com o {@code codigoMaterial} não estiver associado a essa lista.
     */
    @Transactional
    public void removerMaterial(String codigoLista, String codigoMaterial) {
        Lista lista = findListaByCodigo(codigoLista);

        // Encontra a associação específica (o item na lista) que queremos remover.
        ListaMaterial itemParaRemover = lista.getMateriais().stream()
                .filter(lm -> lm.getMaterial().getCodigo().equals(codigoMaterial))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Material " + codigoMaterial + " não encontrado na lista " + codigoLista));

        // Ao remover da coleção, o 'orphanRemoval=true' garante que ele será deletado do banco.
        lista.getMateriais().remove(itemParaRemover);

        // Não é estritamente necessário salvar a lista aqui se a transação estiver ativa,
        // mas é uma boa prática para garantir que o estado seja persistido.
        listaRepository.save(lista);
    }

    /**
     * Atualiza a quantidade de um material específico que já está associado a uma lista.
     * <p>
     * O método localiza a entidade de associação {@link ListaMaterial} que conecta a lista
     * e o material, e então atualiza seu campo de quantidade com o novo valor fornecido.
     * A operação é transacional, e a mudança é persistida ao salvar a entidade {@link Lista} pai.
     *
     * @param codigoLista     O código da lista que contém o material.
     * @param codigoMaterial  O código do material cuja quantidade será atualizada.
     * @param novaQuantidade  O novo valor para a quantidade do material.
     * @return A entidade {@link Lista} atualizada, refletindo a nova quantidade do material.
     * @throws EntityNotFoundException se a lista com o {@code codigoLista} não for encontrada,
     * ou se o material com o {@code codigoMaterial} não estiver associado a essa lista.
     */
    @Transactional
    public Lista atualizarQuantidadeMaterial(String codigoLista, String codigoMaterial, int novaQuantidade) {
        Lista lista = findListaByCodigo(codigoLista);

        // Encontra a associação específica (o item na lista) que queremos atualizar.
        ListaMaterial itemParaAtualizar = lista.getMateriais().stream()
                .filter(lm -> lm.getMaterial().getCodigo().equals(codigoMaterial))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Material " + codigoMaterial + " não encontrado na lista " + codigoLista));

        // Atualiza a quantidade
        itemParaAtualizar.setQuantidade(novaQuantidade);

        // Salva a entidade pai para persistir a mudança na entidade filha.
        return listaRepository.save(lista);
    }
}
