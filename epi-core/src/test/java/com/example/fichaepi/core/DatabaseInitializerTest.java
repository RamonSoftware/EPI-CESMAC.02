package com.example.fichaepi.core;

import com.example.fichaepi.core.exception.ValidacaoException;
import com.example.fichaepi.core.model.Cargo;
import com.example.fichaepi.core.service.EpiFacade;
import com.example.fichaepi.core.util.ConnectionFactory;
import com.example.fichaepi.core.util.DatabaseInitializer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseInitializerTest {

    @Test
    void inicializacaoDeveSerIdempotente() {
        ConnectionFactory cf = TestDatabaseSupport.criarBancoEmMemoria();
        EpiFacade facade = EpiFacade.criarComConexao(cf);
        int cargos = facade.cargos().contarTotal();
        int fichas = facade.fichas().contarTotal();
        assertTrue(cargos > 0);

        // Executar novamente não pode duplicar a carga inicial
        new DatabaseInitializer(cf).inicializar();
        new DatabaseInitializer(cf).inicializar();
        assertEquals(cargos, facade.cargos().contarTotal());
        assertEquals(fichas, facade.fichas().contarTotal());
    }

    @Test
    void violacaoDeUnicidadeDeveVirarValidacaoException() {
        ConnectionFactory cf = TestDatabaseSupport.criarBancoEmMemoria();
        EpiFacade facade = EpiFacade.criarComConexao(cf);
        // Usa o DAO diretamente para ultrapassar a verificação prévia do serviço
        com.example.fichaepi.core.dao.jdbc.CargoJdbcDAO dao = new com.example.fichaepi.core.dao.jdbc.CargoJdbcDAO(cf);
        String nomeExistente = facade.cargos().listarTodos().get(0).getNome();
        assertThrows(ValidacaoException.class, () -> dao.salvar(new Cargo(0, nomeExistente, "Qualquer")));
    }
}
