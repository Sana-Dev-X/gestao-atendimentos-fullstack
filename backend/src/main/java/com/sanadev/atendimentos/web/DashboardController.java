package com.sanadev.atendimentos.web;

import com.sanadev.atendimentos.service.AtendimentoService;
import com.sanadev.atendimentos.web.dto.DashboardResponse;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final AtendimentoService service;
    public DashboardController(AtendimentoService service) { this.service = service; }
    @GetMapping public DashboardResponse resumo() { return service.dashboard(); }
}
