package com.sanadev.atendimentos.repository;

import com.sanadev.atendimentos.domain.Profissional;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProfissionalRepository extends JpaRepository<Profissional, Long> {
    List<Profissional> findByAtivoTrueOrderByNomeAsc();
}
