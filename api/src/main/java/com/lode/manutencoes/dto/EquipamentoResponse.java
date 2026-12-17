package com.lode.manutencoes.dto;

import com.lode.manutencoes.domain.Equipamento;
import com.lode.manutencoes.domain.StatusEquipamento;
import com.lode.manutencoes.domain.TipoEquipamento;

import java.time.LocalDate;

public record EquipamentoResponse(
        Long id,
        String nome,
        TipoEquipamento tipo,
        LocalDate dataInstalacao,
        StatusEquipamento status
) {
    public static EquipamentoResponse fromEntity(Equipamento equipamento) {
        return new EquipamentoResponse(
                equipamento.getId(),
                equipamento.getNome(),
                equipamento.getTipo(),
                equipamento.getDataInstalacao(),
                equipamento.getStatus()
        );
    }
}