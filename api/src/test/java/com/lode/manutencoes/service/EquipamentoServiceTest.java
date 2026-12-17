package com.lode.manutencoes.service;

import com.lode.manutencoes.domain.Equipamento;
import com.lode.manutencoes.domain.StatusEquipamento;
import com.lode.manutencoes.domain.TipoEquipamento;
import com.lode.manutencoes.dto.EquipamentoRequest;
import com.lode.manutencoes.dto.EquipamentoResponse;
import com.lode.manutencoes.exception.EquipamentoNotFoundException;
import com.lode.manutencoes.repository.EquipamentoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EquipamentoServiceTest {

    @Mock
    private EquipamentoRepository repository;

    @InjectMocks
    private EquipamentoService service;

    @Test
    @DisplayName("Não deve cadastrar equipamento sem nome")
    void naoDeveCadastrarEquipamentoSemNome() {
        EquipamentoRequest request = new EquipamentoRequest(
                "   ",
                TipoEquipamento.BOMBA,
                LocalDate.of(2026, 5, 10),
                StatusEquipamento.OPERACIONAL
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.criar(request)
        );

        assertEquals("O nome do equipamento é obrigatório", exception.getMessage());
        verify(repository, never()).save(any(Equipamento.class));
    }

    @Test
    @DisplayName("Deve alterar o status do equipamento com sucesso")
    void deveAlterarStatusComSucesso() {
        Long id = 1L;
        Equipamento equipamentoExistente = new Equipamento(
                "Bomba Submersa Poço 01",
                TipoEquipamento.BOMBA,
                LocalDate.of(2026, 5, 10),
                StatusEquipamento.OPERACIONAL
        );

        when(repository.findById(id)).thenReturn(Optional.of(equipamentoExistente));
        when(repository.save(equipamentoExistente)).thenReturn(equipamentoExistente);

        EquipamentoResponse response = service.alterarStatus(id, StatusEquipamento.CRITICO);

        assertEquals(StatusEquipamento.CRITICO, response.status());
        assertEquals(StatusEquipamento.CRITICO, equipamentoExistente.getStatus());
        verify(repository).findById(id);
        verify(repository).save(equipamentoExistente);
    }

    @Test
    @DisplayName("Deve lançar exceção ao tentar alterar status de equipamento inexistente")
    void deveLancarExcecaoAoAlterarStatusDeEquipamentoInexistente() {
        Long idInexistente = 999L;
        when(repository.findById(idInexistente)).thenReturn(Optional.empty());

        assertThrows(
                EquipamentoNotFoundException.class,
                () -> service.alterarStatus(idInexistente, StatusEquipamento.MANUTENCAO_NECESSARIA)
        );

        verify(repository, never()).save(any(Equipamento.class));
    }
}