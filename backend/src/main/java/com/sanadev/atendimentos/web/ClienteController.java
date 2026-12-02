package com.sanadev.atendimentos.web;

import com.sanadev.atendimentos.domain.Cliente;
import com.sanadev.atendimentos.service.ClienteService;
import com.sanadev.atendimentos.web.dto.ClienteRequest;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {
    private final ClienteService service;
    public ClienteController(ClienteService service) { this.service = service; }
    @GetMapping public List<Cliente> listar() { return service.listar(); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Cliente criar(@Valid @RequestBody ClienteRequest request) { return service.criar(request); }
    @PutMapping("/{id}") public Cliente atualizar(@PathVariable Long id, @Valid @RequestBody ClienteRequest request) { return service.atualizar(id, request); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void excluir(@PathVariable Long id) { service.excluir(id); }
}
