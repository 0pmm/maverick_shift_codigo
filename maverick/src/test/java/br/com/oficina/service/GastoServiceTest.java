package br.com.oficina.service;

import br.com.oficina.dao.GastoDAO;
import br.com.oficina.modelo.Gasto;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GastoServiceTest {

    @Mock
    private GastoDAO gastoDAO;

    @InjectMocks
    private GastoService service;

    private Gasto gasto(String categoria, double valor, LocalDate data) {
        Gasto gasto = new Gasto();
        gasto.setCategoria(categoria);
        gasto.setValor(valor);
        gasto.setData(data);
        return gasto;
    }

    @Test
    void criarSemDataUsaODiaAtual() {
        when(gastoDAO.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Gasto salvo = service.criar(gasto("Luz", 150.0, null));

        assertThat(salvo.getData()).isEqualTo(LocalDate.now());
        assertThat(salvo.getCategoria()).isEqualTo("Luz");
    }

    @Test
    void criarIgnoraOIdQueVierNoCorpo() {
        when(gastoDAO.save(any())).thenAnswer(inv -> inv.getArgument(0));
        Gasto novo = gasto("Aluguel", 1200.0, LocalDate.now());
        novo.setId(UUID.randomUUID());

        assertThat(service.criar(novo).getId()).isNull();
    }

    @Test
    void gastoComDataNoFuturoNaoESalvo() {
        Gasto futuro = gasto("Luz", 150.0, LocalDate.now().plusDays(1));

        assertThatThrownBy(() -> service.criar(futuro))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A data do gasto não pode ser no futuro");
        verify(gastoDAO, never()).save(any());
    }

    @Test
    void atualizarSemDataMantemADataAnterior() {
        UUID id = UUID.randomUUID();
        LocalDate dataAntiga = LocalDate.now().minusDays(10);
        Gasto existente = gasto("Luz", 150.0, dataAntiga);
        existente.setId(id);
        when(gastoDAO.findById(id)).thenReturn(Optional.of(existente));
        when(gastoDAO.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Gasto atualizado = service.atualizar(id, gasto("Água", 90.0, null));

        assertThat(atualizado.getData()).isEqualTo(dataAntiga);
        assertThat(atualizado.getCategoria()).isEqualTo("Água");
        assertThat(atualizado.getValor()).isEqualTo(90.0);
    }

    @Test
    void buscarInexistenteLancaNaoEncontrado() {
        UUID id = UUID.randomUUID();
        when(gastoDAO.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId(id)).isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void periodoComFimAntesDoInicioEhRecusado() {
        LocalDate hoje = LocalDate.now();

        assertThatThrownBy(() -> service.listarPorPeriodo(hoje, hoje.minusDays(1), Pageable.unpaged()))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
