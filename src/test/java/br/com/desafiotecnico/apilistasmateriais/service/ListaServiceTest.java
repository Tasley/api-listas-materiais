package br.com.desafiotecnico.apilistasmateriais.service;

import br.com.desafiotecnico.apilistasmateriais.dto.*;
import br.com.desafiotecnico.apilistasmateriais.model.*;
import br.com.desafiotecnico.apilistasmateriais.repository.*;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Testes unitários para a classe {@link ListaService}.
 * Utiliza Mockito para simular o comportamento dos repositórios.
 */
@ExtendWith(MockitoExtension.class)
class ListaServiceTest {

    @Mock
    private ListaRepository listaRepository;

    @Mock
    private MaterialRepository materialRepository;

    @Mock
    private ListaMaterialRepository listaMaterialRepository;

    @InjectMocks
    private ListaService listaService;

    // Utilitários para capturar a saída do console (System.out)
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;

    @BeforeEach
    void setUpStreams() {
        // Captura a saída do console antes de cada teste para que possamos verificar o que é impresso.
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
     void restoreStreams() {
        // Restaura a saída padrão do console após cada teste para não afetar outros testes.
        System.setOut(originalOut);
    }

    @Test
    void criarLista_ComDadosValidos_DeveRetornarListaSalva() {
        // Arrange
        var dto = new ListaDTO("LML123", "Minha Lista", TipoLista.LML);
        var listaSalva = new Lista();
        listaSalva.setId(1L);
        listaSalva.setCodigo(dto.codigo());
        listaSalva.setTipo(dto.tipo());
        listaSalva.setTitulo(dto.titulo());

        when(listaRepository.existsByCodigoInAllLists(dto.codigo())).thenReturn(false);
        when(listaRepository.save(any(Lista.class))).thenReturn(listaSalva);

        // Act
        Lista resultado = listaService.criarLista(dto);

        // Assert
        assertThat(resultado).isNotNull();
        assertThat(resultado.getCodigo()).isEqualTo(dto.codigo());
        verify(listaRepository, times(1)).save(any(Lista.class));
    }

    @Test
    void criarLista_ComPrefixoIncorreto_DeveLancarExcecao() {
        // Arrange
        var dto = new ListaDTO("LMC123", "Título", TipoLista.LML); // Prefixo LMC com tipo LML

        // Act & Assert
        var exception = assertThrows(IllegalArgumentException.class, () -> {
            listaService.criarLista(dto);
        });

        assertThat(exception.getMessage()).contains("não corresponde ao tipo da lista");
        verify(listaRepository, never()).save(any(Lista.class));
    }

    @Test
    void adicionarMaterial_QuandoMaterialNaoExisteNaLista_DeveAdicionarComSucesso() {
        // Arrange
        var request = new AddMaterialRequest("MAT-001-001", 10);
        var lista = new Lista();
        lista.setId(1L);
        lista.setCodigo("LML123");
        var material = new Material();
        material.setId(100L);
        material.setCodigo("MAT-001-001");

        when(listaRepository.findByCodigo("LML123")).thenReturn(Optional.of(lista));
        when(materialRepository.findByCodigo("MAT-001-001")).thenReturn(Optional.of(material));
        // Simula a verificação otimizada, confirmando que o material ainda não existe na lista.
        when(listaMaterialRepository.existsById_ListaIdAndId_MaterialId(1L, 100L)).thenReturn(false);

        ArgumentCaptor<Lista> listaCaptor = ArgumentCaptor.forClass(Lista.class);

        // Act
        listaService.adicionarMaterial("LML123", request);

        // Assert
        // Verifica se o método save foi chamado e captura a lista que foi passada para ele.
        verify(listaRepository, times(1)).save(listaCaptor.capture());
        Lista listaSalva = listaCaptor.getValue();

        // Confirma que a lista agora contém o novo material com a quantidade correta.
        assertThat(listaSalva.getMateriais()).hasSize(1);
        var materialAdicionado = listaSalva.getMateriais().iterator().next();
        assertThat(materialAdicionado.getMaterial().getCodigo()).isEqualTo("MAT-001-001");
        assertThat(materialAdicionado.getQuantidade()).isEqualTo(10);
    }

    @Test
    void adicionarMaterial_QuandoMaterialJaExisteNaLista_DeveLancarExcecao() {
        // Arrange
        var request = new AddMaterialRequest("MAT-001-001", 10);
        var lista = new Lista();
        lista.setId(1L);
        var material = new Material();
        material.setId(100L);

        when(listaRepository.findByCodigo("LML123")).thenReturn(Optional.of(lista));
        when(materialRepository.findByCodigo("MAT-001-001")).thenReturn(Optional.of(material));
        // Simula a verificação otimizada, confirmando que o material JÁ EXISTE na lista.
        when(listaMaterialRepository.existsById_ListaIdAndId_MaterialId(1L, 100L)).thenReturn(true);

        // Act & Assert
        var exception = assertThrows(IllegalArgumentException.class, () -> {
            listaService.adicionarMaterial("LML123", request);
        });

        assertThat(exception.getMessage()).contains("já foi adicionado à lista");
        verify(listaRepository, never()).save(any(Lista.class));
    }

    @Test
    void deletarLista_ComCodigoValido_DeveChamarDeleteDoRepositorio() {
        // Arrange
        var lista = new Lista();
        lista.setId(1L);
        lista.setCodigo("LML123");
        when(listaRepository.findByCodigo("LML123")).thenReturn(Optional.of(lista));

        // Act
        listaService.deletarLista("LML123");

        // Assert
        verify(listaRepository, times(1)).delete(lista);
    }

    @Test
    void imprimirLista_ParaTipoLML_DeveImprimirNoFormatoCorreto() {
        // Arrange
        var listaComMaterial = TestUtils.criarListaComMaterial("LML123", "MAT-001-001");
        when(listaRepository.findByCodigo("LML123")).thenReturn(Optional.of(listaComMaterial));

        // Act
        listaService.imprimirLista("LML123");

        // Assert
        String saidaConsole = outContent.toString();
        assertThat(saidaConsole)
                .contains(
                        "Lista de Material por Linha:",
                        "Identificação: LML-123",
                        "Código: MAT-001-001; Quantidade: 5"
                )
                .doesNotContain("Total de materiais:");
    }

    @Test
    void imprimirLista_ParaTipoLMC_DeveImprimirComTotal() {
        // Arrange
        var listaComMaterial = TestUtils.criarListaComMaterial("LMC456", "MAT-002-002");
        when(listaRepository.findByCodigo("LMC456")).thenReturn(Optional.of(listaComMaterial));

        // Act
        listaService.imprimirLista("LMC456");

        // Assert
        String saidaConsole = outContent.toString();
        assertThat(saidaConsole)
                .contains(
                        "Lista de Material para Compra:",
                        "Identificação: LMC-456",
                        "Total de materiais: 5"
                );
    }

    @Test
    void atualizarLista_ComDadosValidos_DeveRetornarListaAtualizada() {
        // Arrange
        var listaExistente = new Lista();
        listaExistente.setId(1L);
        listaExistente.setCodigo("LML123");
        listaExistente.setTitulo("Título Antigo");

        var dtoUpdate = new ListaUpdateDTO("Título Novo");

        when(listaRepository.findByCodigo("LML123")).thenReturn(Optional.of(listaExistente));
        when(listaRepository.save(any(Lista.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Lista resultado = listaService.atualizarLista("LML123", dtoUpdate);

        // Assert
        assertThat(resultado).isNotNull();
        assertThat(resultado.getTitulo()).isEqualTo("Título Novo");
        verify(listaRepository, times(1)).save(listaExistente);
    }

    @Test
    void criarLista_ComCodigoTerminandoEm000_DeveLancarExcecao() {
        // Arrange
        var dto = new ListaDTO("LML000", "Lista Inválida", TipoLista.LML);

        // Act & Assert
        var exception = assertThrows(IllegalArgumentException.class, () -> {
            listaService.criarLista(dto);
        });

        assertThat(exception.getMessage()).isEqualTo("Código da lista não pode terminar em 000.");
        verify(listaRepository, never()).save(any(Lista.class));
    }

    @Test
    void adicionarMaterial_QuandoMaterialNaoExisteNoBanco_DeveLancarExcecao() {
        // Arrange
        var request = new AddMaterialRequest("MAT-INEXISTENTE", 10);
        var lista = new Lista();
        lista.setId(1L);
        lista.setCodigo("LML123");

        when(listaRepository.findByCodigo("LML123")).thenReturn(Optional.of(lista));
        // Simula que o material não foi encontrado no banco de dados.
        when(materialRepository.findByCodigo("MAT-INEXISTENTE")).thenReturn(Optional.empty());

        // Act & Assert
        var exception = assertThrows(EntityNotFoundException.class, () -> {
            listaService.adicionarMaterial("LML123", request);
        });

        assertThat(exception.getMessage()).contains("Material não encontrado com o código: MAT-INEXISTENTE");
        verify(listaRepository, never()).save(any(Lista.class));
    }

    @Test
    void criarLista_QuandoCodigoJaExiste_DeveLancarExcecao() {
        // Arrange
        var dto = new ListaDTO("LML123", "Lista com Código Duplicado", TipoLista.LML);
        // Configura o mock para simular que o código já existe no banco.
        when(listaRepository.existsByCodigoInAllLists("LML123")).thenReturn(true);

        // Act & Assert
        // Executa o método e verifica se a exceção correta é lançada.
        var exception = assertThrows(IllegalArgumentException.class, () -> {
            listaService.criarLista(dto);
        });

        // Valida a mensagem da exceção.
        assertThat(exception.getMessage()).isEqualTo("Já existe uma lista com o código: LML123");
        // Garante que o método de salvar nunca foi chamado no fluxo de erro.
        verify(listaRepository, never()).save(any(Lista.class));
    }

    @Test
    void removerMaterial_QuandoMaterialExisteNaLista_DeveRemoverComSucesso() {
        // Arrange
        var listaComMaterial = TestUtils.criarListaComMaterial("LML123", "MAT-001-001");
        when(listaRepository.findByCodigo("LML123")).thenReturn(Optional.of(listaComMaterial));

        // Act
        listaService.removerMaterial("LML123", "MAT-001-001");

        // Assert
        assertThat(listaComMaterial.getMateriais()).isEmpty();
        verify(listaRepository, times(1)).save(listaComMaterial);
    }

    @Test
    void removerMaterial_QuandoMaterialNaoExisteNaLista_DeveLancarExcecao() {
        // Arrange
        var listaVazia = new Lista(); // Lista sem nenhum material
        listaVazia.setCodigo("LML123");
        when(listaRepository.findByCodigo("LML123")).thenReturn(Optional.of(listaVazia));

        // Act & Assert
        var exception = assertThrows(EntityNotFoundException.class, () -> {
            listaService.removerMaterial("LML123", "MAT-QUE-NAO-ESTA-LA");
        });

        assertThat(exception.getMessage()).contains("não encontrado na lista");
    }

    @Test
    void atualizarQuantidadeMaterial_QuandoMaterialExiste_DeveAtualizarQuantidade() {
        // Arrange
        var listaComMaterial = TestUtils.criarListaComMaterial("LML123", "MAT-001-001");
        when(listaRepository.findByCodigo("LML123")).thenReturn(Optional.of(listaComMaterial));
        when(listaRepository.save(any(Lista.class))).thenReturn(listaComMaterial);

        int novaQuantidade = 50;

        // Act
        listaService.atualizarQuantidadeMaterial("LML123", "MAT-001-001", novaQuantidade);

        // Assert
        var materialAtualizado = listaComMaterial.getMateriais().iterator().next();
        assertThat(materialAtualizado.getQuantidade()).isEqualTo(novaQuantidade);
        verify(listaRepository, times(1)).save(listaComMaterial);
    }

    @Test
    void atualizarQuantidadeMaterial_QuandoMaterialNaoExisteNaLista_DeveLancarExcecao() {
        // Arrange
        var listaVazia = new Lista();
        listaVazia.setCodigo("LML123");
        when(listaRepository.findByCodigo("LML123")).thenReturn(Optional.of(listaVazia));

        // Act & Assert
        var exception = assertThrows(EntityNotFoundException.class, () -> {
            listaService.atualizarQuantidadeMaterial("LML123", "MAT-QUE-NAO-ESTA-LA", 20);
        });

        assertThat(exception.getMessage()).contains("não encontrado na lista");
    }

}