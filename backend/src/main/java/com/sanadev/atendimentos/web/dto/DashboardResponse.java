package com.sanadev.atendimentos.web.dto;

import java.math.BigDecimal;

public record DashboardResponse(
    long totalClientes, long profissionaisAtivos, long atendimentosAgendados,
    long atendimentosConcluidos, BigDecimal receitaConcluida
) {}
