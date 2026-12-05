package com.example.fichaepi.core;

import com.example.fichaepi.core.util.ConnectionFactory;
import com.example.fichaepi.core.util.DatabaseInitializer;

import java.util.UUID;

/**
 * Fábrica auxiliar para criar bancos H2 em memória isolados (modo PostgreSQL) em cada teste.
 */
public final class TestDatabaseSupport {

    private TestDatabaseSupport() {
    }

    public static ConnectionFactory criarBancoEmMemoria() {
        String url = "jdbc:h2:mem:epi_test_" + UUID.randomUUID().toString().replace("-", "")
                + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1";
        ConnectionFactory cf = new ConnectionFactory("org.h2.Driver", url, "sa", "");
        new DatabaseInitializer(cf).inicializar();
        return cf;
    }
}
