package com.lode.manutencoes.dto;

import com.lode.manutencoes.domain.StatusEquipamento;
import jakarta.validation.constraints.NotNull;

public record AtualizarStatusRequest(
        @NotNull(message = "O status do equipamento é obrigatório")
        StatusEquipamento status
) {
}