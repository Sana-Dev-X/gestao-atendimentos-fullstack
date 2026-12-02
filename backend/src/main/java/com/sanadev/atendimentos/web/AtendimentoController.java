package com.sanadev.atendimentos.web;

import com.sanadev.atendimentos.domain.StatusAtendimento;
import com.sanadev.atendimentos.service.AtendimentoService;
import com.sanadev.atendimentos.web.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/atendimentos")
public class AtendimentoController {
    private final AtendimentoService service;
    public AtendimentoController(AtendimentoService service) { this.service = service; }
    @GetMapping public List<AtendimentoResponse> listar() { return service.listar(); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public AtendimentoResponse criar(@Valid @RequestBody AtendimentoRequest request) { return service.criar(request); }
    @PatchMapping("/{id}/status") public AtendimentoResponse status(@PathVariable Long id, @RequestBody Map<String, String> body) {
        StatusAtendimento status;
        try { status = StatusAtendimento.valueOf(body.getOrDefault("status", "")); }
        catch (IllegalArgumentException ex) { throw new com.sanadev.atendimentos.service.RegraNegocioException("Status inválido"); }
        return service.alterarStatus(id, status);
    }
}
