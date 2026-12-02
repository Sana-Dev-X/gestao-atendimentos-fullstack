package com.sanadev.atendimentos.service;

import com.sanadev.atendimentos.domain.Profissional;
import com.sanadev.atendimentos.repository.ProfissionalRepository;
import com.sanadev.atendimentos.web.dto.ProfissionalRequest;
import com.sanadev.atendimentos.web.dto.ProfissionalUpdateRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ProfissionalService {
    private final ProfissionalRepository repository;
    public ProfissionalService(ProfissionalRepository repository) { this.repository = repository; }
    public List<Profissional> listar() { return repository.findAll(Sort.by("nome")); }
    public Profissional buscar(Long id) { return repository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Profissional não encontrado")); }

    @Transactional
    public Profissional criar(ProfissionalRequest request) {
        Profissional profissional = new Profissional();
        profissional.setNome(request.nome().trim());
        profissional.setEspecialidade(request.especialidade().trim());
        return repository.save(profissional);
    }

    @Transactional
    public Profissional atualizar(Long id, ProfissionalUpdateRequest request) {
        Profissional profissional = buscar(id);
        profissional.setNome(request.nome().trim());
        profissional.setEspecialidade(request.especialidade().trim());
        profissional.setAtivo(request.ativo());
        return repository.save(profissional);
    }

    @Transactional
    public Profissional alterarStatus(Long id, boolean ativo) {
        Profissional profissional = buscar(id);
        profissional.setAtivo(ativo);
        return repository.save(profissional);
    }
}
