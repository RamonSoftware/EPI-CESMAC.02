package com.example.fichaepi.core;

import com.example.fichaepi.core.dao.jdbc.CargoJdbcDAO;
import com.example.fichaepi.core.dao.jdbc.ColaboradorJdbcDAO;
import com.example.fichaepi.core.model.Cargo;
import com.example.fichaepi.core.model.Colaborador;
import com.example.fichaepi.core.util.ConnectionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ColaboradorJdbcDAOTest {

    private ColaboradorJdbcDAO colaboradorDAO;
    private CargoJdbcDAO cargoDAO;

    @BeforeEach
    void setup() {
        ConnectionFactory cf = TestDatabaseSupport.criarBancoEmMemoria();
        colaboradorDAO = new ColaboradorJdbcDAO(cf);
        cargoDAO = new CargoJdbcDAO(cf);
    }

    @Test
    void deveRealizarCrudCompletoDeColaboradorComJoin() {
        Cargo cargo = cargoDAO.listarTodos().get(0);
        Colaborador novo = new Colaborador(0, "Fernanda Costa", "MAT-9001", cargo.getId());

        Colaborador salvo = colaboradorDAO.salvar(novo);
        assertTrue(salvo.getId() > 0);

        Colaborador buscado = colaboradorDAO.buscarPorId(salvo.getId());
        assertNotNull(buscado);
        assertEquals("Fernanda Costa", buscado.getNome());
        assertEquals("MAT-9001", buscado.getMatricula());
        assertEquals(cargo.getNome(), buscado.getCargoNome());

        assertNotNull(colaboradorDAO.buscarPorMatricula("MAT-9001"));

        buscado.setNome("Fernanda Costa Silva");
        assertTrue(colaboradorDAO.atualizar(buscado));
        assertEquals("Fernanda Costa Silva", colaboradorDAO.buscarPorId(salvo.getId()).getNome());

        assertFalse(colaboradorDAO.possuiFichas(salvo.getId()));
        assertTrue(colaboradorDAO.excluir(salvo.getId()));
        assertNull(colaboradorDAO.buscarPorId(salvo.getId()));
    }
}
