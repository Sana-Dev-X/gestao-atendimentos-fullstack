package com.sanadev.atendimentos.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProfissionalUpdateRequest(
    @NotBlank @Size(max = 120) String nome,
    @NotBlank @Size(max = 100) String especialidade,
    @NotNull Boolean ativo
) {}
