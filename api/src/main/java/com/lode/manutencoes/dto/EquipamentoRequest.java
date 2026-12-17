package com.lode.manutencoes.dto;

import com.lode.manutencoes.domain.StatusEquipamento;
import com.lode.manutencoes.domain.TipoEquipamento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record EquipamentoRequest(
        @NotBlank(message = "O nome do equipamento é obrigatório")
        @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres")
        String nome,

        @NotNull(message = "O tipo do equipamento é obrigatório")
        TipoEquipamento tipo,

        @NotNull(message = "A data de instalação é obrigatória")
        LocalDate dataInstalacao,

        @NotNull(message = "O status do equipamento é obrigatório")
        StatusEquipamento status
) {
}