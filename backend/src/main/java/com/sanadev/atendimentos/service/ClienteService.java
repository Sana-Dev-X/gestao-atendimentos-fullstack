package com.sanadev.atendimentos.service;

import com.sanadev.atendimentos.domain.Cliente;
import com.sanadev.atendimentos.repository.AtendimentoRepository;
import com.sanadev.atendimentos.repository.ClienteRepository;
import com.sanadev.atendimentos.web.dto.ClienteRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ClienteService {
    private final ClienteRepository repository;
    private final AtendimentoRepository atendimentos;

    public ClienteService(ClienteRepository repository, AtendimentoRepository atendimentos) {
        this.repository = repository;
        this.atendimentos = atendimentos;
    }

    public List<Cliente> listar() { return repository.findAll(Sort.by("nome")); }

    public Cliente buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado"));
    }

    @Transactional
    public Cliente criar(ClienteRequest request) {
        if (repository.existsByEmail(request.email().toLowerCase())) throw new RegraNegocioException("E-mail já cadastrado");
        Cliente cliente = new Cliente();
        aplicar(cliente, request);
        return repository.save(cliente);
    }

    @Transactional
    public Cliente atualizar(Long id, ClienteRequest request) {
        Cliente cliente = buscar(id);
        if (repository.existsByEmailAndIdNot(request.email().toLowerCase(), id)) throw new RegraNegocioException("E-mail já cadastrado");
        aplicar(cliente, request);
        return repository.save(cliente);
    }

    @Transactional
    public void excluir(Long id) {
        Cliente cliente = buscar(id);
        if (atendimentos.existsByClienteId(id)) throw new RegraNegocioException("Cliente com atendimentos não pode ser excluído");
        repository.delete(cliente);
    }

    private void aplicar(Cliente cliente, ClienteRequest request) {
        cliente.setNome(request.nome().trim());
        cliente.setEmail(request.email().trim().toLowerCase());
        cliente.setTelefone(request.telefone().trim());
    }
}
