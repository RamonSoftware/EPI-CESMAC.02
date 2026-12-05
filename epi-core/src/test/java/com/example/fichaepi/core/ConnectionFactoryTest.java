package com.example.fichaepi.core;

import com.example.fichaepi.core.exception.EpiException;
import com.example.fichaepi.core.util.ConnectionFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConnectionFactoryTest {

    @Test
    void deveManterUrlJdbcSemAlteracao() {
        String url = "jdbc:h2:mem:teste;MODE=PostgreSQL";
        assertEquals(url, ConnectionFactory.converterUrl(url));
    }

    @Test
    void deveConverterUrlPostgresDoProvedorParaJdbc() {
        assertEquals("jdbc:postgresql://db.exemplo.com:5432/epi_db",
                ConnectionFactory.converterUrl("postgres://usuario:segredo@db.exemplo.com:5432/epi_db"));
        assertEquals("jdbc:postgresql://db.exemplo.com/epi_db?sslmode=require",
                ConnectionFactory.converterUrl("postgresql://usuario:segredo@db.exemplo.com/epi_db?sslmode=require"));
    }

    @Test
    void deveRejeitarUrlNaoSuportada() {
        assertThrows(EpiException.class, () -> ConnectionFactory.converterUrl("mysql://localhost/epi"));
    }
}
