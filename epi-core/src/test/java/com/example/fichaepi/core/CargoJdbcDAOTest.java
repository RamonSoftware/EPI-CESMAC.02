package com.example.fichaepi.core;

import com.example.fichaepi.core.dao.jdbc.CargoJdbcDAO;
import com.example.fichaepi.core.model.Cargo;
import com.example.fichaepi.core.util.ConnectionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CargoJdbcDAOTest {

    private CargoJdbcDAO cargoDAO;

    @BeforeEach
    void setup() {
        ConnectionFactory cf = TestDatabaseSupport.criarBancoEmMemoria();
        cargoDAO = new CargoJdbcDAO(cf);
    }

    @Test
    void deveRealizarCrudCompletoDeCargo() {
        int totalInicial = cargoDAO.contarTotal();
        assertTrue(totalInicial >= 8);

        Cargo novo = new Cargo(0, "Engenheiro de Segurança", "SESMT");
        Cargo salvo = cargoDAO.salvar(novo);
        assertTrue(salvo.getId() > 0);
        assertEquals(totalInicial + 1, cargoDAO.contarTotal());

        Cargo encontrado = cargoDAO.buscarPorId(salvo.getId());
        assertNotNull(encontrado);
        assertEquals("Engenheiro de Segurança", encontrado.getNome());
        assertEquals("SESMT", encontrado.getDepartamento());

        encontrado.setDepartamento("Segurança do Trabalho");
        assertTrue(cargoDAO.atualizar(encontrado));
        assertEquals("Segurança do Trabalho", cargoDAO.buscarPorId(salvo.getId()).getDepartamento());

        List<Cargo> todos = cargoDAO.listarTodos();
        assertTrue(todos.stream().anyMatch(c -> c.getId() == salvo.getId()));

        assertFalse(cargoDAO.possuiColaboradores(salvo.getId()));
        assertTrue(cargoDAO.excluir(salvo.getId()));
        assertNull(cargoDAO.buscarPorId(salvo.getId()));
    }
}
