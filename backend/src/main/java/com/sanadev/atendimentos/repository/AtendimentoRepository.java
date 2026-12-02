package com.sanadev.atendimentos.repository;

import com.sanadev.atendimentos.domain.Atendimento;
import com.sanadev.atendimentos.domain.StatusAtendimento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface AtendimentoRepository extends JpaRepository<Atendimento, Long> {
    List<Atendimento> findAllByOrderByDataHoraDesc();
    long countByStatus(StatusAtendimento status);
    boolean existsByProfissionalIdAndDataHoraAndStatusNot(Long profissionalId, LocalDateTime dataHora, StatusAtendimento status);
    List<Atendimento> findByStatusAndDataHoraBetween(StatusAtendimento status, LocalDateTime inicio, LocalDateTime fim);
    boolean existsByClienteId(Long clienteId);
    boolean existsByProfissionalId(Long profissionalId);
}
