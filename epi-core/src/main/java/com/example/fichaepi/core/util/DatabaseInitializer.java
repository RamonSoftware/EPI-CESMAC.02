package com.example.fichaepi.core.util;

import com.example.fichaepi.core.exception.EpiException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Responsável por inicializar o esquema do banco de dados ({@code db/schema.sql})
 * e realizar a carga inicial ({@code db/data.sql}) de forma idempotente.
 */
public class DatabaseInitializer {

    private static final String SCHEMA_PATH = "db/schema.sql";
    private static final String DATA_PATH = "db/data.sql";

    private final ConnectionFactory connectionFactory;

    public DatabaseInitializer(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    /**
     * Cria as tabelas (se não existirem) e popula os dados iniciais apenas se o banco estiver vazio.
     */
    public void inicializar() {
        List<String> comandosSchema = lerComandosSql(SCHEMA_PATH);
        List<String> comandosData = lerComandosSql(DATA_PATH);

        // try-with-resources fecha automaticamente Connection e Statement
        try (Connection conn = connectionFactory.obterConexao()) {
            // O esquema e a carga inicial rodam em uma única transação: ou tudo é aplicado, ou nada é.
            conn.setAutoCommit(false);
            try (Statement stmt = conn.createStatement()) {
                for (String sql : comandosSchema) {
                    stmt.execute(sql);
                }

                if (bancoVazio(stmt)) {
                    for (String sql : comandosData) {
                        stmt.execute(sql);
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new EpiException("Erro ao inicializar o esquema e dados do banco de dados.", e);
        }
    }

    /**
     * Verifica se todas as tabelas principais estão vazias antes de executar a carga inicial.
     */
    private boolean bancoVazio(Statement stmt) throws SQLException {
        String[] tabelas = {"cargo", "colaborador", "equipamento", "ficha_epi"};
        for (String tabela : tabelas) {
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + tabela)) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Lê um script SQL do classpath, removendo comentários de linha (--) e dividindo por ';'.
     */
    private List<String> lerComandosSql(String caminho) {
        List<String> comandos = new ArrayList<>();
        StringBuilder acumulado = new StringBuilder();

        try (InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream(caminho)) {
            if (is == null) {
                throw new EpiException("Script SQL não encontrado no classpath: " + caminho);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String linha;
                while ((linha = reader.readLine()) != null) {
                    String limpa = linha.trim();
                    if (limpa.isEmpty() || limpa.startsWith("--")) {
                        continue;
                    }
                    acumulado.append(linha).append('\n');
                    if (limpa.endsWith(";")) {
                        String sql = acumulado.toString().trim();
                        // Remove o ';' final antes de enviar ao JDBC Statement
                        comandos.add(sql.substring(0, sql.length() - 1).trim());
                        acumulado.setLength(0);
                    }
                }
            }
        } catch (IOException e) {
            throw new EpiException("Erro ao ler script SQL: " + caminho, e);
        }

        if (!acumulado.toString().trim().isEmpty()) {
            comandos.add(acumulado.toString().trim());
        }
        return comandos;
    }
}
