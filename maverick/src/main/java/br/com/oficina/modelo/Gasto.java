package br.com.oficina.modelo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.util.UUID;

/**
 * UC06 - despesa da estética (luz, aluguel, produtos...). Só o Gestor registra.
 * Entra no relatório financeiro (UC08) subtraindo do total recebido.
 */
@Getter
@Setter
@NoArgsConstructor
@ToString
@Entity
@Table(name = "gastos")
public class Gasto {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private UUID id;

    @NotBlank(message = "A categoria é obrigatória")
    @Size(max = 50, message = "A categoria deve ter no máximo 50 caracteres")
    @Column(nullable = false, length = 50)
    @Schema(example = "Luz")
    private String categoria;

    @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres")
    @Column(length = 255)
    @Schema(example = "Conta de luz de novembro")
    private String descricao;

    @NotNull(message = "O valor é obrigatório")
    @Positive(message = "O valor deve ser maior que zero")
    @Column(nullable = false)
    @Schema(example = "150.0")
    private Double valor;

    // data em que a despesa foi paga; se não vier no cadastro o service usa a data atual
    @Column(nullable = false)
    @Schema(example = "2026-11-30")
    private LocalDate data;

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Gasto other))
            return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
