package com.lode.manutencoes.exception;

public class EquipamentoNotFoundException extends RuntimeException {

    public EquipamentoNotFoundException(Long id) {
        super("Equipamento não encontrado com o id: " + id);
    }
}