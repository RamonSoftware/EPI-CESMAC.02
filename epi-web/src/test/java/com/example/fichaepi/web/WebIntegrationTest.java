package com.example.fichaepi.web;

import com.example.fichaepi.core.model.Cargo;
import com.example.fichaepi.core.model.Colaborador;
import com.example.fichaepi.core.model.Equipamento;
import com.example.fichaepi.core.model.FichaEpi;
import com.example.fichaepi.core.service.EpiFacade;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin@cesmac.com", roles = "USER")
class WebIntegrationTest {

    static {
        System.setProperty("epi.db.url",
                "jdbc:h2:mem:epi_web_test_" + UUID.randomUUID().toString().replace("-", "")
                        + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1");
        System.setProperty("epi.db.user", "sa");
        System.setProperty("epi.db.password", "");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EpiFacade epiFacade;

    @Test
    void deveCarregarDashboardEListarEBuscarFichas() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Gestão Integrada de Segurança e EPIs")))
                .andExpect(content().string(containsString("João Silva")));

        mockMvc.perform(get("/fichas").param("busca", "João"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("João Silva")));
    }

    @Test
    void deveExecutarCrudCompletoDeFichaEValidarErros() throws Exception {
        mockMvc.perform(get("/fichas/novo"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Cadastrar Nova Ficha")));

        // Erro: data inválida
        mockMvc.perform(post("/fichas").with(csrf())
                        .param("colaboradorId", "1")
                        .param("equipamentoId", "1")
                        .param("dataEntrega", "31/02/2026")
                        .param("validade", "01/03/2027"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Data de entrega inválida")));

        // Erro: validade anterior à entrega
        mockMvc.perform(post("/fichas").with(csrf())
                        .param("colaboradorId", "1")
                        .param("equipamentoId", "1")
                        .param("dataEntrega", "15/06/2026")
                        .param("validade", "10/06/2026"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("anterior à data de entrega")));

        // Criar ficha válida
        int totalAntes = epiFacade.fichas().contarTotal();
        mockMvc.perform(post("/fichas").with(csrf())
                        .param("colaboradorId", "1")
                        .param("equipamentoId", "2")
                        .param("dataEntrega", "01/12/2026")
                        .param("validade", "01/06/2027"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/fichas"));

        assertEquals(totalAntes + 1, epiFacade.fichas().contarTotal());
        FichaEpi criada = epiFacade.fichas().listarTodas().get(0);

        // Detalhes e edição
        mockMvc.perform(get("/fichas/detalhes/" + criada.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ficha de EPI Individual")));

        mockMvc.perform(get("/fichas/editar/" + criada.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Editar Ficha de EPI")));

        mockMvc.perform(post("/fichas/atualizar/" + criada.getId()).with(csrf())
                        .param("colaboradorId", "1")
                        .param("equipamentoId", "2")
                        .param("dataEntrega", "01/12/2026")
                        .param("validade", "01/12/2027"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/fichas"));

        // GET não deve excluir ficha
        mockMvc.perform(get("/fichas/excluir/" + criada.getId()))
                .andExpect(status().isMethodNotAllowed());

        // POST exclui corretamente
        mockMvc.perform(post("/fichas/excluir/" + criada.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/fichas"));

        assertEquals(totalAntes, epiFacade.fichas().contarTotal());

        // Registro inexistente retorna 404 amigável
        mockMvc.perform(get("/fichas/detalhes/99999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("não encontrada")));
    }

    @Test
    void deveExecutarCrudDeCargoColaboradorEEquipamentoComProtecaoDeFk() throws Exception {
        // Tentar excluir cargo em uso (ID 1) -> redireciona com mensagemErro amigável
        mockMvc.perform(post("/cargos/excluir/1").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cargos"))
                .andExpect(flash().attributeExists("mensagemErro"));

        // CRUD Cargo
        mockMvc.perform(post("/cargos").with(csrf())
                        .param("nome", "Supervisor SESMT")
                        .param("departamento", "Segurança"))
                .andExpect(status().is3xxRedirection());

        Cargo cargoCriado = epiFacade.cargos().listarTodos().stream()
                .filter(c -> "Supervisor SESMT".equals(c.getNome()))
                .findFirst().orElseThrow();

        mockMvc.perform(get("/cargos/detalhes/" + cargoCriado.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Supervisor SESMT")));

        mockMvc.perform(post("/cargos/atualizar/" + cargoCriado.getId()).with(csrf())
                        .param("nome", "Supervisor SESMT")
                        .param("departamento", "Segurança Industrial"))
                .andExpect(status().is3xxRedirection());

        // CRUD Colaborador vinculado ao novo cargo
        mockMvc.perform(post("/colaboradores").with(csrf())
                        .param("nome", "Marcos Oliveira")
                        .param("matricula", "MAT-7777")
                        .param("cargoId", String.valueOf(cargoCriado.getId())))
                .andExpect(status().is3xxRedirection());

        Colaborador colabCriado = epiFacade.colaboradores().listarTodos().stream()
                .filter(c -> "MAT-7777".equals(c.getMatricula()))
                .findFirst().orElseThrow();

        mockMvc.perform(get("/colaboradores/detalhes/" + colabCriado.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Marcos Oliveira")));

        mockMvc.perform(post("/colaboradores/atualizar/" + colabCriado.getId()).with(csrf())
                        .param("nome", "Marcos Oliveira Júnior")
                        .param("matricula", "MAT-7777")
                        .param("cargoId", String.valueOf(cargoCriado.getId())))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(post("/colaboradores/excluir/" + colabCriado.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection());

        // Agora o cargo sem colaboradores pode ser excluído
        mockMvc.perform(post("/cargos/excluir/" + cargoCriado.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection());

        // CRUD Equipamento
        mockMvc.perform(post("/equipamentos").with(csrf())
                        .param("nome", "Bota Térmica")
                        .param("categoria", "Membros Inferiores")
                        .param("norma", "NR-6")
                        .param("validadePadraoMeses", "12")
                        .param("descricao", "Proteção térmica"))
                .andExpect(status().is3xxRedirection());

        Equipamento equipCriado = epiFacade.equipamentos().listarTodos().stream()
                .filter(e -> "Bota Térmica".equals(e.getNome()))
                .findFirst().orElseThrow();

        mockMvc.perform(get("/equipamentos/detalhes/" + equipCriado.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Bota Térmica")));

        mockMvc.perform(post("/equipamentos/atualizar/" + equipCriado.getId()).with(csrf())
                        .param("nome", "Bota Térmica Reforçada")
                        .param("categoria", "Membros Inferiores")
                        .param("norma", "NR-6")
                        .param("validadePadraoMeses", "18")
                        .param("descricao", "Proteção térmica avançada"))
                .andExpect(status().is3xxRedirection());

        assertTrue(epiFacade.equipamentos().buscarPorId(equipCriado.getId()).getValidadePadraoMeses() == 18);

        mockMvc.perform(post("/equipamentos/excluir/" + equipCriado.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void deveRetornarPaginaAmigavel404ParaEnderecoInexistente() throws Exception {
        mockMvc.perform(get("/endereco-que-nao-existe"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("Página não encontrada")));
    }
}
