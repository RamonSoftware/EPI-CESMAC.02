package com.example.fichaepi.core;

import com.example.fichaepi.core.dao.jdbc.EquipamentoJdbcDAO;
import com.example.fichaepi.core.model.Equipamento;
import com.example.fichaepi.core.util.ConnectionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EquipamentoJdbcDAOTest {

    private EquipamentoJdbcDAO equipamentoDAO;

    @BeforeEach
    void setup() {
        ConnectionFactory cf = TestDatabaseSupport.criarBancoEmMemoria();
        equipamentoDAO = new EquipamentoJdbcDAO(cf);
    }

    @Test
    void deveRealizarCrudCompletoDeEquipamento() {
        int totalInicial = equipamentoDAO.contarTotal();
        Equipamento novo = new Equipamento(0, "Óculos Ampla Visão", "Cabeça e Olhos", "NR-6", "Vedação contra respingos", 18);

        Equipamento salvo = equipamentoDAO.salvar(novo);
        assertTrue(salvo.getId() > 0);
        assertEquals(totalInicial + 1, equipamentoDAO.contarTotal());

        Equipamento buscado = equipamentoDAO.buscarPorId(salvo.getId());
        assertNotNull(buscado);
        assertEquals("Óculos Ampla Visão", buscado.getNome());
        assertEquals(18, buscado.getValidadePadraoMeses());

        buscado.setValidadePadraoMeses(24);
        assertTrue(equipamentoDAO.atualizar(buscado));
        assertEquals(24, equipamentoDAO.buscarPorId(salvo.getId()).getValidadePadraoMeses());

        assertFalse(equipamentoDAO.possuiFichas(salvo.getId()));
        assertTrue(equipamentoDAO.excluir(salvo.getId()));
        assertNull(equipamentoDAO.buscarPorId(salvo.getId()));
    }
}
