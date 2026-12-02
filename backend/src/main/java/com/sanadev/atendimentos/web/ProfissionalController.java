package com.sanadev.atendimentos.web;

import com.sanadev.atendimentos.domain.Profissional;
import com.sanadev.atendimentos.service.ProfissionalService;
import com.sanadev.atendimentos.web.dto.ProfissionalRequest;
import com.sanadev.atendimentos.web.dto.ProfissionalUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/profissionais")
public class ProfissionalController {
    private final ProfissionalService service;
    public ProfissionalController(ProfissionalService service) { this.service = service; }
    @GetMapping public List<Profissional> listar() { return service.listar(); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Profissional criar(@Valid @RequestBody ProfissionalRequest request) { return service.criar(request); }
    @PutMapping("/{id}") public Profissional atualizar(@PathVariable Long id, @Valid @RequestBody ProfissionalUpdateRequest request) { return service.atualizar(id, request); }
    @PatchMapping("/{id}/status") public Profissional status(@PathVariable Long id, @RequestBody Map<String, Boolean> body) { return service.alterarStatus(id, body.getOrDefault("ativo", true)); }
}
