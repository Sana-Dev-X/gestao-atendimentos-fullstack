package com.sanadev.atendimentos.web.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AtendimentoRequest(
    @NotNull Long clienteId,
    @NotNull Long profissionalId,
    @NotNull LocalDateTime dataHora,
    @NotBlank @Size(max = 500) String motivo,
    @NotNull @DecimalMin("0.01") BigDecimal valor
) {}
