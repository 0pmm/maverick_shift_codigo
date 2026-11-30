package br.com.oficina.service;

import br.com.oficina.dao.GastoDAO;
import br.com.oficina.modelo.Gasto;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
@Transactional
public class GastoService {

    private final GastoDAO gastoDAO;

    public GastoService(GastoDAO gastoDAO) {
        this.gastoDAO = gastoDAO;
    }

    @Transactional(readOnly = true)
    public Page<Gasto> listar(Pageable pageable) {
        return gastoDAO.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<Gasto> listarPorPeriodo(LocalDate inicio, LocalDate fim, Pageable pageable) {
        if (fim.isBefore(inicio)) {
            throw new IllegalArgumentException("A data final não pode ser antes da data inicial");
        }
        return gastoDAO.findByDataBetween(inicio, fim, pageable);
    }

    @Transactional(readOnly = true)
    public Gasto buscarPorId(UUID id) {
        return gastoDAO.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Gasto não encontrado: id=" + id));
    }

    public Gasto criar(Gasto gasto) {
        gasto.setId(null);
        if (gasto.getData() == null) {
            gasto.setData(LocalDate.now());
        }
        validar(gasto);
        return gastoDAO.save(gasto);
    }

    public Gasto atualizar(UUID id, Gasto dados) {
        Gasto existente = buscarPorId(id);
        // se não mandar a data mantém a que já estava
        if (dados.getData() != null) {
            existente.setData(dados.getData());
        }
        existente.setCategoria(dados.getCategoria());
        existente.setDescricao(dados.getDescricao());
        existente.setValor(dados.getValor());
        validar(existente);
        return gastoDAO.save(existente);
    }

    public void deletar(UUID id) {
        gastoDAO.delete(buscarPorId(id));
    }

    private void validar(Gasto gasto) {
        if (gasto.getData().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("A data do gasto não pode ser no futuro");
        }
    }
}
