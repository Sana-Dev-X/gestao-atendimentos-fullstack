package com.sanadev.atendimentos.web.dto;

import com.sanadev.atendimentos.domain.StatusAtendimento;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AtendimentoResponse(
    Long id, String clienteNome, String profissionalNome, LocalDateTime dataHora,
    String motivo, BigDecimal valor, StatusAtendimento status
) {}
