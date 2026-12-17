package com.lode.manutencoes.repository;

import com.lode.manutencoes.domain.Equipamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EquipamentoRepository extends JpaRepository<Equipamento, Long> {

    List<Equipamento> findByNomeContainingIgnoreCase(String nome);
}