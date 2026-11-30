package br.com.oficina.controller;

import br.com.oficina.config.SecurityConfig;
import br.com.oficina.dao.UsuarioDAO;
import br.com.oficina.modelo.Gasto;
import br.com.oficina.modelo.Usuario;
import br.com.oficina.modelo.enuns.Cargo;
import br.com.oficina.service.AutenticacaoService;
import br.com.oficina.service.GastoService;
import br.com.oficina.service.TokenService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = GastoController.class)
@Import({ SecurityConfig.class, AutenticacaoService.class, TokenService.class })
class GastoControllerTest {

    private static final String GASTO_VALIDO = "{\"categoria\":\"Luz\",\"valor\":150.0}";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TokenService tokenService;

    @MockitoBean
    private UsuarioDAO usuarioDAO;

    @MockitoBean
    private GastoService gastoService;

    private String token(Cargo cargo) {
        Usuario usuario = new Usuario();
        usuario.setNome("Teste");
        usuario.setLogin(cargo.name().toLowerCase());
        usuario.setCargo(cargo);
        return "Bearer " + tokenService.gerar(usuario).valor();
    }

    private Gasto gasto() {
        Gasto gasto = new Gasto();
        gasto.setId(UUID.randomUUID());
        gasto.setCategoria("Luz");
        gasto.setValor(150.0);
        return gasto;
    }

    @Test
    void semTokenDevolve401() throws Exception {
        mockMvc.perform(get("/api/gastos"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void funcionarioNaoAcessaGastos() throws Exception {
        mockMvc.perform(get("/api/gastos").header("Authorization", token(Cargo.FUNCIONARIO)))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/gastos").header("Authorization", token(Cargo.FUNCIONARIO))
                .contentType(MediaType.APPLICATION_JSON).content(GASTO_VALIDO))
                .andExpect(status().isForbidden());

        verify(gastoService, never()).criar(any());
    }

    @Test
    void gestorRegistraGastoE201() throws Exception {
        when(gastoService.criar(any())).thenReturn(gasto());

        mockMvc.perform(post("/api/gastos").header("Authorization", token(Cargo.GESTOR))
                .contentType(MediaType.APPLICATION_JSON).content(GASTO_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.categoria").value("Luz"))
                .andExpect(jsonPath("$.valor").value(150.0));
    }

    @Test
    void gastoSemCategoriaOuComValorNegativoDevolve400() throws Exception {
        mockMvc.perform(post("/api/gastos").header("Authorization", token(Cargo.GESTOR))
                .contentType(MediaType.APPLICATION_JSON).content("{\"categoria\":\"\",\"valor\":-10}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.categoria").exists())
                .andExpect(jsonPath("$.valor").exists());

        verify(gastoService, never()).criar(any());
    }

    @Test
    void regraDeNegocioDoServiceVira400() throws Exception {
        when(gastoService.criar(any()))
                .thenThrow(new IllegalArgumentException("A data do gasto não pode ser no futuro"));

        mockMvc.perform(post("/api/gastos").header("Authorization", token(Cargo.GESTOR))
                .contentType(MediaType.APPLICATION_JSON).content(GASTO_VALIDO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("A data do gasto não pode ser no futuro"));
    }

    @Test
    void gestorListaEExclui() throws Exception {
        when(gastoService.listar(any())).thenReturn(Page.empty());
        UUID id = UUID.randomUUID();

        mockMvc.perform(get("/api/gastos").header("Authorization", token(Cargo.GESTOR)))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/gastos/" + id).header("Authorization", token(Cargo.GESTOR)))
                .andExpect(status().isNoContent());

        verify(gastoService).deletar(id);
    }
}
