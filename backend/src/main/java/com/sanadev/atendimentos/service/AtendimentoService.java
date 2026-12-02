package com.sanadev.atendimentos.service;

import com.sanadev.atendimentos.domain.*;
import com.sanadev.atendimentos.repository.*;
import com.sanadev.atendimentos.web.dto.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AtendimentoService {
    private final AtendimentoRepository repository;
    private final ClienteRepository clientes;
    private final ProfissionalRepository profissionais;

    public AtendimentoService(AtendimentoRepository repository, ClienteRepository clientes, ProfissionalRepository profissionais) {
        this.repository = repository;
        this.clientes = clientes;
        this.profissionais = profissionais;
    }

    public List<AtendimentoResponse> listar() { return repository.findAllByOrderByDataHoraDesc().stream().map(this::toResponse).toList(); }

    @Transactional
    public AtendimentoResponse criar(AtendimentoRequest request) {
        Cliente cliente = clientes.findById(request.clienteId()).orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado"));
        Profissional profissional = profissionais.findById(request.profissionalId()).orElseThrow(() -> new RecursoNaoEncontradoException("Profissional não encontrado"));
        if (!profissional.isAtivo()) throw new RegraNegocioException("Profissional está inativo");
        if (request.dataHora().isBefore(LocalDateTime.now().minusMinutes(1))) throw new RegraNegocioException("Não é possível agendar no passado");
        if (repository.existsByProfissionalIdAndDataHoraAndStatusNot(request.profissionalId(), request.dataHora(), StatusAtendimento.CANCELADO)) {
            throw new RegraNegocioException("Profissional já possui atendimento nesse horário");
        }
        Atendimento atendimento = new Atendimento();
        atendimento.setClienteId(cliente.getId());
        atendimento.setProfissionalId(profissional.getId());
        atendimento.setDataHora(request.dataHora());
        atendimento.setMotivo(request.motivo().trim());
        atendimento.setValor(request.valor());
        return toResponse(repository.save(atendimento));
    }

    @Transactional
    public AtendimentoResponse alterarStatus(Long id, StatusAtendimento status) {
        Atendimento atendimento = repository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Atendimento não encontrado"));
        if (atendimento.getStatus() != StatusAtendimento.AGENDADO) throw new RegraNegocioException("Somente atendimentos agendados podem ser alterados");
        atendimento.setStatus(status);
        return toResponse(repository.save(atendimento));
    }

    public DashboardResponse dashboard() {
        BigDecimal receita = repository.findByStatusAndDataHoraBetween(StatusAtendimento.CONCLUIDO, LocalDateTime.now().minusYears(20), LocalDateTime.now().plusYears(20))
            .stream().map(Atendimento::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new DashboardResponse(clientes.count(), profissionais.findByAtivoTrueOrderByNomeAsc().size(),
            repository.countByStatus(StatusAtendimento.AGENDADO), repository.countByStatus(StatusAtendimento.CONCLUIDO), receita);
    }

    private AtendimentoResponse toResponse(Atendimento item) {
        String cliente = clientes.findById(item.getClienteId()).map(Cliente::getNome).orElse("Cliente removido");
        String profissional = profissionais.findById(item.getProfissionalId()).map(Profissional::getNome).orElse("Profissional removido");
        return new AtendimentoResponse(item.getId(), cliente, profissional, item.getDataHora(), item.getMotivo(), item.getValor(), item.getStatus());
    }
}
