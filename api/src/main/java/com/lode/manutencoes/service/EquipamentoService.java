package com.lode.manutencoes.service;

import com.lode.manutencoes.domain.Equipamento;
import com.lode.manutencoes.domain.StatusEquipamento;
import com.lode.manutencoes.dto.EquipamentoRequest;
import com.lode.manutencoes.dto.EquipamentoResponse;
import com.lode.manutencoes.exception.EquipamentoNotFoundException;
import com.lode.manutencoes.repository.EquipamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EquipamentoService {

    private final EquipamentoRepository repository;

    public EquipamentoService(EquipamentoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<EquipamentoResponse> listar(String nome) {
        List<Equipamento> equipamentos = (nome != null && !nome.isBlank())
                ? repository.findByNomeContainingIgnoreCase(nome.trim())
                : repository.findAll();

        return equipamentos.stream()
                .map(EquipamentoResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public EquipamentoResponse buscarPorId(Long id) {
        Equipamento equipamento = buscarEntidadePorId(id);
        return EquipamentoResponse.fromEntity(equipamento);
    }

    @Transactional
    public EquipamentoResponse criar(EquipamentoRequest request) {
        validarNome(request.nome());

        Equipamento equipamento = new Equipamento(
                request.nome().trim(),
                request.tipo(),
                request.dataInstalacao(),
                request.status()
        );

        Equipamento salvo = repository.save(equipamento);
        return EquipamentoResponse.fromEntity(salvo);
    }

    @Transactional
    public EquipamentoResponse atualizar(Long id, EquipamentoRequest request) {
        validarNome(request.nome());

        Equipamento equipamento = buscarEntidadePorId(id);
        equipamento.setNome(request.nome().trim());
        equipamento.setTipo(request.tipo());
        equipamento.setDataInstalacao(request.dataInstalacao());
        equipamento.setStatus(request.status());

        Equipamento atualizado = repository.save(equipamento);
        return EquipamentoResponse.fromEntity(atualizado);
    }

    @Transactional
    public EquipamentoResponse alterarStatus(Long id, StatusEquipamento novoStatus) {
        if (novoStatus == null) {
            throw new IllegalArgumentException("O novo status do equipamento é obrigatório");
        }

        Equipamento equipamento = buscarEntidadePorId(id);
        equipamento.setStatus(novoStatus);

        Equipamento atualizado = repository.save(equipamento);
        return EquipamentoResponse.fromEntity(atualizado);
    }

    @Transactional
    public void deletar(Long id) {
        Equipamento equipamento = buscarEntidadePorId(id);
        repository.delete(equipamento);
    }

    private Equipamento buscarEntidadePorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EquipamentoNotFoundException(id));
    }

    private void validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do equipamento é obrigatório");
        }
    }
}