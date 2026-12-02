package com.sanadev.atendimentos.config;

import com.sanadev.atendimentos.domain.*;
import com.sanadev.atendimentos.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Configuration
public class DataInitializer {
    @Bean @Transactional CommandLineRunner seed(ClienteRepository clientes, ProfissionalRepository profissionais, AtendimentoRepository atendimentos) {
        return args -> {
            if (clientes.count() > 0) return;
            clientes.save(novoCliente("Marina Costa", "marina@exemplo.test", "(11) 98888-1001"));
            clientes.save(novoCliente("Rafael Lima", "rafael@exemplo.test", "(11) 98888-1002"));
            clientes.save(novoCliente("Camila Rocha", "camila@exemplo.test", "(11) 98888-1003"));
            profissionais.save(novoProfissional("Dra. Helena Souza", "Psicologia"));
            profissionais.save(novoProfissional("Dr. Bruno Alves", "Fisioterapia"));
            Atendimento realizado = new Atendimento();
            realizado.setClienteId(1L); realizado.setProfissionalId(1L);
            realizado.setDataHora(LocalDateTime.now().minusDays(3).withHour(14).withMinute(0));
            realizado.setMotivo("Sessão de acompanhamento"); realizado.setValor(new BigDecimal("220.00"));
            realizado.setStatus(StatusAtendimento.CONCLUIDO); atendimentos.save(realizado);
            Atendimento futuro = new Atendimento();
            futuro.setClienteId(2L); futuro.setProfissionalId(2L);
            futuro.setDataHora(LocalDateTime.now().plusDays(2).withHour(10).withMinute(0));
            futuro.setMotivo("Avaliação inicial"); futuro.setValor(new BigDecimal("180.00")); atendimentos.save(futuro);
        };
    }
    private Cliente novoCliente(String nome, String email, String telefone) {
        Cliente c = new Cliente(); c.setNome(nome); c.setEmail(email); c.setTelefone(telefone); return c;
    }
    private Profissional novoProfissional(String nome, String especialidade) {
        Profissional p = new Profissional(); p.setNome(nome); p.setEspecialidade(especialidade); return p;
    }
}
