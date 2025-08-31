package br.com.desafiotecnico.apilistasmateriais.service;

import br.com.desafiotecnico.apilistasmateriais.model.*;

public class TestUtils {
    public static Lista criarListaComMaterial(String codigoLista, String codigoMaterial) {
        Lista lista = new Lista();
        lista.setId(1L);
        lista.setCodigo(codigoLista);

        if (codigoLista.startsWith("LML")) {
            lista.setTipo(TipoLista.LML);
        } else if (codigoLista.startsWith("LMC")) {
            lista.setTipo(TipoLista.LMC);
        }

        Material material = new Material();
        material.setId(100L);
        material.setCodigo(codigoMaterial);

        ListaMaterial listaMaterial = new ListaMaterial(lista, material, 5); // Quantidade inicial de 5
        lista.getMateriais().add(listaMaterial);

        return lista;
    }
}