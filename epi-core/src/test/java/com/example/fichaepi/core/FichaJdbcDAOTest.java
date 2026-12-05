package com.example.fichaepi.core;

import com.example.fichaepi.core.dao.jdbc.ColaboradorJdbcDAO;
import com.example.fichaepi.core.dao.jdbc.EquipamentoJdbcDAO;
import com.example.fichaepi.core.dao.jdbc.FichaJdbcDAO;
import com.example.fichaepi.core.model.Colaborador;
import com.example.fichaepi.core.model.Equipamento;
import com.example.fichaepi.core.model.FichaEpi;
import com.example.fichaepi.core.util.ConnectionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FichaJdbcDAOTest {

    private FichaJdbcDAO fichaDAO;
    private ColaboradorJdbcDAO colaboradorDAO;
    private EquipamentoJdbcDAO equipamentoDAO;

    @BeforeEach
    void setup() {
        ConnectionFactory cf = TestDatabaseSupport.criarBancoEmMemoria();
        fichaDAO = new FichaJdbcDAO(cf);
        colaboradorDAO = new ColaboradorJdbcDAO(cf);
        equipamentoDAO = new EquipamentoJdbcDAO(cf);
    }

    @Test
    void deveRealizarCrudEBuscaComJoinDeFichaEpi() {
        Colaborador colab = colaboradorDAO.listarTodos().get(0);
        Equipamento equip = equipamentoDAO.listarTodos().get(0);

        LocalDate entrega = LocalDate.now();
        LocalDate validade = entrega.plusMonths(12);

        FichaEpi nova = new FichaEpi(0, colab.getId(), equip.getId(), entrega, validade);
        FichaEpi salva = fichaDAO.salvar(nova);
        assertTrue(salva.getId() > 0);

        FichaEpi buscada = fichaDAO.buscarPorId(salva.getId());
        assertNotNull(buscada);
        assertEquals(colab.getNome(), buscada.getColaboradorNome());
        assertEquals(colab.getCargoNome(), buscada.getCargoNome());
        assertEquals(equip.getNome(), buscada.getEquipamentoNome());
        assertEquals(entrega, buscada.getDataEntrega());
        assertEquals(validade, buscada.getValidade());

        LocalDate novaValidade = entrega.plusMonths(6);
        buscada.setValidade(novaValidade);
        assertTrue(fichaDAO.atualizar(buscada));
        assertEquals(novaValidade, fichaDAO.buscarPorId(salva.getId()).getValidade());

        List<FichaEpi> encontradas = fichaDAO.buscar(colab.getNome());
        assertFalse(encontradas.isEmpty());

        List<FichaEpi> recentes = fichaDAO.listarRecentes(3);
        assertTrue(recentes.size() <= 3);

        assertTrue(fichaDAO.excluir(salva.getId()));
        assertNull(fichaDAO.buscarPorId(salva.getId()));
    }
}
