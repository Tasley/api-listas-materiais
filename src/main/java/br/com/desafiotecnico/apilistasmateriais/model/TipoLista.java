package br.com.desafiotecnico.apilistasmateriais.model;

/**
 * Enum que define os tipos de listas de materiais disponíveis na aplicação.
 * <p>
 * Os valores correspondem aos prefixos utilizados no código da lista para manter a consistência
 * com a regra de negócio de formatação de códigos.
 */
public enum TipoLista {

    /**
     * Lista de Material por Linha.
     * <p>
     * Associado a listas cujo código começa com "LML".
     */
    LML,

    /**
     * Lista de Material para Compra.
     * <p>
     * Associado a listas cujo código começa com "LMC".
     */
    LMC
}
