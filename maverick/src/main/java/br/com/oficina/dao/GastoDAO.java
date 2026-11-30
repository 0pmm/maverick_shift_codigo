package br.com.oficina.dao;

import br.com.oficina.modelo.Gasto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.UUID;

public interface GastoDAO extends JpaRepository<Gasto, UUID> {

    Page<Gasto> findByDataBetween(LocalDate inicio, LocalDate fim, Pageable pageable);
}
