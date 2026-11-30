package br.com.oficina.controller;

import br.com.oficina.modelo.Gasto;
import br.com.oficina.service.GastoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

// acesso exclusivo do Gestor: regra "/api/gastos/**" no SecurityConfig
@RestController
@RequestMapping("/api/gastos")
@Tag(name = "Gastos", description = "UC06 - Gerenciar Gastos e Pagamentos (somente Gestor)")
public class GastoController {

    private final GastoService gastoService;

    public GastoController(GastoService gastoService) {
        this.gastoService = gastoService;
    }

    @Operation(summary = "Lista paginada, mais recentes primeiro (?page=0&size=10&sort=data,desc)")
    @GetMapping
    public Page<Gasto> listar(
            @PageableDefault(size = 10, sort = "data", direction = Sort.Direction.DESC) Pageable pageable) {
        return gastoService.listar(pageable);
    }

    @Operation(summary = "Lista os gastos de um periodo (?inicio=2026-11-01&fim=2026-11-30)")
    @GetMapping("/periodo")
    public Page<Gasto> listarPorPeriodo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @PageableDefault(size = 10, sort = "data", direction = Sort.Direction.DESC) Pageable pageable) {
        return gastoService.listarPorPeriodo(inicio, fim, pageable);
    }

    @Operation(summary = "Busca por ID")
    @GetMapping("/{id}")
    public Gasto buscar(@PathVariable UUID id) {
        return gastoService.buscarPorId(id);
    }

    @Operation(summary = "Registra um gasto (despesa)")
    @PostMapping
    public ResponseEntity<Gasto> criar(@Valid @RequestBody Gasto gasto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(gastoService.criar(gasto));
    }

    @Operation(summary = "Atualiza um gasto")
    @PutMapping("/{id}")
    public Gasto atualizar(@PathVariable UUID id, @Valid @RequestBody Gasto gasto) {
        return gastoService.atualizar(id, gasto);
    }

    @Operation(summary = "Remove um gasto")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable UUID id) {
        gastoService.deletar(id);
    }
}
