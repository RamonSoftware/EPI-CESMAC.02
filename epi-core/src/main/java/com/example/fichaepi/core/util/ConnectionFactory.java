package com.example.fichaepi.core.util;

import com.example.fichaepi.core.exception.EpiException;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Fábrica de conexões JDBC pura, sem dependência de Spring.
 * Lê URL, driver, usuário e senha de propriedades de sistema, variáveis de ambiente ou do
 * arquivo {@code db.properties} no classpath. Suporta H2 (padrão) e PostgreSQL.
 */
public class ConnectionFactory {

    private static final String ARQUIVO_PROPRIEDADES = "db.properties";

    private final String driver;
    private final String url;
    private final String usuario;
    private final String senha;

    /**
     * Construtor padrão. Cada parâmetro é resolvido nesta ordem de prioridade:
     * <ol>
     *   <li>propriedade de sistema ({@code -Depi.db.url=...});</li>
     *   <li>variável de ambiente ({@code EPI_DB_URL}; ou {@code DATABASE_URL} para a URL);</li>
     *   <li>arquivo {@code db.properties} do classpath.</li>
     * </ol>
     */
    public ConnectionFactory() {
        Properties props = carregarPropriedades();

        String urlBruta = primeiroValor(System.getProperty("epi.db.url"),
                System.getenv("EPI_DB_URL"),
                System.getenv("DATABASE_URL"),
                props.getProperty("db.url"));
        if (urlBruta == null) {
            throw new EpiException("Propriedade 'db.url' é obrigatória em " + ARQUIVO_PROPRIEDADES);
        }
        this.url = converterUrl(urlBruta);

        String driverConfigurado = primeiroValor(System.getProperty("epi.db.driver"),
                System.getenv("EPI_DB_DRIVER"),
                props.getProperty("db.driver"));
        this.driver = driverConfigurado != null ? driverConfigurado : driverPadraoPara(this.url);

        // Usuário e senha podem ser vazios de propósito, por isso só ignoramos valores nulos
        this.usuario = primeiroDefinido(System.getProperty("epi.db.user"),
                System.getenv("EPI_DB_USER"),
                credencialDaUrl(urlBruta, true),
                props.getProperty("db.user"));
        this.senha = primeiroDefinido(System.getProperty("epi.db.password"),
                System.getenv("EPI_DB_PASSWORD"),
                credencialDaUrl(urlBruta, false),
                props.getProperty("db.password"));
        registrarDriver();
    }

    /**
     * Construtor parametrizado, útil para testes automatizados em memória ou troca dinâmica de banco.
     *
     * @param driver  nome da classe do driver JDBC
     * @param url     URL de conexão JDBC
     * @param usuario usuário do banco
     * @param senha   senha do banco
     */
    public ConnectionFactory(String driver, String url, String usuario, String senha) {
        this.driver = driver;
        this.url = converterUrl(url);
        this.usuario = usuario != null ? usuario : "";
        this.senha = senha != null ? senha : "";
        registrarDriver();
    }

    private Properties carregarPropriedades() {
        Properties props = new Properties();
        // Estrutura try-with-resources garante o fechamento automático do stream
        try (InputStream input = Thread.currentThread().getContextClassLoader()
                .getResourceAsStream(ARQUIVO_PROPRIEDADES)) {
            if (input == null) {
                throw new EpiException("Arquivo de configuração '" + ARQUIVO_PROPRIEDADES + "' não encontrado no classpath.");
            }
            props.load(input);
        } catch (IOException e) {
            throw new EpiException("Falha ao ler arquivo '" + ARQUIVO_PROPRIEDADES + "'.", e);
        }

        return props;
    }

    /**
     * Converte URLs no formato entregue por provedores de nuvem ({@code postgres://usuario:senha@host:5432/banco})
     * para o formato JDBC ({@code jdbc:postgresql://host:5432/banco}). URLs que já são JDBC não são alteradas.
     *
     * @param url URL original
     * @return URL JDBC equivalente
     */
    public static String converterUrl(String url) {
        String valor = url.trim();
        if (valor.startsWith("jdbc:")) {
            return valor;
        }
        if (valor.startsWith("postgres://") || valor.startsWith("postgresql://")) {
            URI uri = URI.create(valor);
            StringBuilder jdbc = new StringBuilder("jdbc:postgresql://").append(uri.getHost());
            if (uri.getPort() > 0) {
                jdbc.append(':').append(uri.getPort());
            }
            jdbc.append(uri.getRawPath() != null ? uri.getRawPath() : "");
            if (uri.getRawQuery() != null) {
                jdbc.append('?').append(uri.getRawQuery());
            }
            return jdbc.toString();
        }
        throw new EpiException("URL de banco de dados não suportada: use o formato 'jdbc:...' ou 'postgres://...'.");
    }

    private static String credencialDaUrl(String url, boolean usuario) {
        String valor = url.trim();
        if (!(valor.startsWith("postgres://") || valor.startsWith("postgresql://"))) {
            return null;
        }
        String info = URI.create(valor).getUserInfo();
        if (info == null || info.isEmpty()) {
            return null;
        }
        int separador = info.indexOf(':');
        if (separador < 0) {
            return usuario ? decodificar(info) : null;
        }
        return decodificar(usuario ? info.substring(0, separador) : info.substring(separador + 1));
    }

    private static String decodificar(String texto) {
        return URLDecoder.decode(texto, StandardCharsets.UTF_8);
    }

    private static String driverPadraoPara(String url) {
        return url.startsWith("jdbc:postgresql:") ? "org.postgresql.Driver" : "org.h2.Driver";
    }

    private static String primeiroDefinido(String... candidatos) {
        for (String candidato : candidatos) {
            if (candidato != null) {
                return candidato.trim();
            }
        }
        return "";
    }

    private static String primeiroValor(String... candidatos) {
        for (String candidato : candidatos) {
            if (candidato != null && !candidato.isBlank()) {
                return candidato.trim();
            }
        }
        return null;
    }

    private void registrarDriver() {
        try {
            Class.forName(this.driver);
        } catch (ClassNotFoundException e) {
            throw new EpiException("Driver JDBC não encontrado: " + this.driver, e);
        }
    }

    /**
     * Abre e retorna uma nova conexão JDBC com o banco configurado.
     *
     * @return conexão ativa
     * @throws SQLException em caso de falha na conexão
     */
    public Connection obterConexao() throws SQLException {
        return DriverManager.getConnection(url, usuario, senha);
    }

    public String getUrl() {
        return url;
    }
}
