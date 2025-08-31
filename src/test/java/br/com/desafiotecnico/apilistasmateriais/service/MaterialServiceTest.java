package br.com.desafiotecnico.apilistasmateriais.service;

import br.com.desafiotecnico.apilistasmateriais.dto.*;
import br.com.desafiotecnico.apilistasmateriais.model.*;
import br.com.desafiotecnico.apilistasmateriais.repository.*;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MaterialServiceTest {

    @Mock // Mockito criará uma simulação desta dependência
    private MaterialRepository materialRepository;

    @Mock // Também precisamos mockar este para o teste de exclusão
    private ListaMaterialRepository listaMaterialRepository;

    @InjectMocks // Cria uma instância real de MaterialService e injeta os mocks acima
    private MaterialService materialService;

    @Test
    void criarMaterial_ComDadosValidos_DeveSalvarERetornarMaterial() {
        // Arrange (Organizar)
        var dto = new MaterialDTO("ABC-123-456", "Material de Teste");
        var materialSalvo = new Material();
        materialSalvo.setId(1L);
        materialSalvo.setCodigo(dto.codigo());
        materialSalvo.setDescricao(dto.descricao());

        when(materialRepository.existsByCodigoInAllMaterials(dto.codigo())).thenReturn(false);
        when(materialRepository.save(any(Material.class))).thenReturn(materialSalvo);

        // Act (Agir)
        Material resultado = materialService.criarMaterial(dto);

        // Assert (Verificar)
        assertThat(resultado).isNotNull();
        assertThat(resultado.getCodigo()).isEqualTo(dto.codigo());
        verify(materialRepository, times(1)).save(any(Material.class));
    }

    @Test
    void criarMaterial_ComCodigoJaExistente_DeveLancarExcecao() {
        // Arrange
        var dto = new MaterialDTO("ABC-123-456", "Material Duplicado");
        when(materialRepository.existsByCodigoInAllMaterials(dto.codigo())).thenReturn(true);

        // Act & Assert
        var exception = assertThrows(IllegalArgumentException.class, () -> {
            materialService.criarMaterial(dto);
        });

        assertThat(exception.getMessage()).contains("Já existe um material com o código");
        verify(materialRepository, never()).save(any(Material.class));
    }

    @Test
    void deletarMaterial_QuandoNaoEstaEmUso_DeveDeletarComSucesso() {
        // Arrange
        var materialExistente = new Material();
        materialExistente.setId(1L);
        materialExistente.setCodigo("ABC-123-456");

        when(materialRepository.findByCodigo("ABC-123-456")).thenReturn(Optional.of(materialExistente));
        when(listaMaterialRepository.existsByMaterialId(anyLong())).thenReturn(false);

        // Act
        materialService.deletarMaterial("ABC-123-456");

        // Assert
        verify(materialRepository, times(1)).delete(materialExistente);
    }

    @Test
    void deletarMaterial_QuandoEmUso_DeveLancarExcecao() {
        // Arrange
        var materialExistente = new Material();
        materialExistente.setId(1L);
        materialExistente.setCodigo("ABC-123-456");

        when(materialRepository.findByCodigo("ABC-123-456")).thenReturn(Optional.of(materialExistente));
        when(listaMaterialRepository.existsByMaterialId(1L)).thenReturn(true);

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> {
            materialService.deletarMaterial("ABC-123-456");
        });

        verify(materialRepository, never()).delete(any(Material.class));
    }

    @Test
    void buscarPorCodigo_QuandoEncontra_DeveRetornarMaterial() {
        // Arrange
        var material = new Material();
        material.setId(1L);
        material.setCodigo("XYZ-987-654");
        when(materialRepository.findByCodigo("XYZ-987-654")).thenReturn(Optional.of(material));

        // Act
        Material resultado = materialService.buscarPorCodigo("XYZ-987-654");

        // Assert
        assertThat(resultado).isNotNull();
        assertThat(resultado.getCodigo()).isEqualTo("XYZ-987-654");
    }

    @Test
    void buscarPorCodigo_QuandoNaoEncontra_DeveLancarExcecao() {
        // Arrange
        when(materialRepository.findByCodigo(anyString())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(EntityNotFoundException.class, () -> {
            materialService.buscarPorCodigo("COD-INEXISTENTE");
        });
    }

    @Test
    void atualizarMaterial_ComDadosValidos_DeveRetornarMaterialAtualizado() {
        // Arrange
        var materialExistente = new Material();
        materialExistente.setId(1L);
        materialExistente.setCodigo("ABC-111-222");
        materialExistente.setDescricao("Descrição Antiga");

        var dtoUpdate = new MaterialUpdateDTO("Descrição Nova");

        when(materialRepository.findByCodigo("ABC-111-222")).thenReturn(Optional.of(materialExistente));
        when(materialRepository.save(any(Material.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Material resultado = materialService.atualizarMaterial("ABC-111-222", dtoUpdate);

        // Assert
        assertThat(resultado).isNotNull();
        assertThat(resultado.getDescricao()).isEqualTo("Descrição Nova");
        verify(materialRepository, times(1)).save(materialExistente);
    }

    @Test
    void criarMaterial_ComCodigoTerminandoEm000_DeveLancarExcecao() {
        // Arrange
        var dto = new MaterialDTO("ABC-123-000", "Material Inválido");

        // Act & Assert
        var exception = assertThrows(IllegalArgumentException.class, () -> {
            materialService.criarMaterial(dto);
        });

        assertThat(exception.getMessage()).isEqualTo("Código do material não pode terminar em 000.");
        verify(materialRepository, never()).save(any(Material.class));
    }

}