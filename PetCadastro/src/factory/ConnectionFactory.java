package factory;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.SQLException;
import java.util.Properties;


public class ConnectionFactory {

    public static final String BANCO = "petshop";
    private static final File ARQUIVO = new File("config.properties");

    private static String host = "localhost";
    private static String porta = "3306";
    private static String usuario = "root";
    private static String senha = "";

    private static Driver driver;
    private static String esquema; // "mysql" ou "mariadb", conforme o driver encontrado em lib/

    static {
        carregar();
    }

    private ConnectionFactory() {
    }

    private static void carregar() {
        if (ARQUIVO.isFile()) {
            try (Reader r = new InputStreamReader(new FileInputStream(ARQUIVO), StandardCharsets.UTF_8)) {
                Properties p = new Properties();
                p.load(r);
                host = p.getProperty("host", host);
                porta = p.getProperty("porta", porta);
                usuario = p.getProperty("usuario", usuario);
                senha = p.getProperty("senha", senha);
            } catch (IOException ignored) {
                // usa os valores padrão
            }
        }
        if (System.getenv("PET_DB_USER") != null) {
            usuario = System.getenv("PET_DB_USER");
        }
        if (System.getenv("PET_DB_PASS") != null) {
            senha = System.getenv("PET_DB_PASS");
        }
    }

    public static void configurar(String h, String p, String u, String s) {
        host = h.isBlank() ? "localhost" : h.trim();
        porta = p.isBlank() ? "3306" : p.trim();
        usuario = u.trim();
        senha = s;
    }

    public static void salvar() throws IOException {
        Properties p = new Properties();
        p.setProperty("host", host);
        p.setProperty("porta", porta);
        p.setProperty("usuario", usuario);
        p.setProperty("senha", senha);
        try (Writer w = new OutputStreamWriter(new FileOutputStream(ARQUIVO), StandardCharsets.UTF_8)) {
            p.store(w, "Configuracao de conexao com o MySQL");
        }
    }

    public static String getHost() { return host; }
    public static String getPorta() { return porta; }
    public static String getUsuario() { return usuario; }
    public static String getSenha() { return senha; }

    /** Procura o driver em lib/: prefere o oficial (MySQL Connector/J) e usa o do MariaDB como alternativa. */
    private static synchronized Driver driver() throws SQLException {
        if (driver == null) {
            for (String nome : new String[]{"com.mysql.cj.jdbc.Driver", "org.mariadb.jdbc.Driver"}) {
                try {
                    driver = (Driver) Class.forName(nome).getDeclaredConstructor().newInstance();
                    esquema = nome.contains("mariadb") ? "mariadb" : "mysql";
                    break;
                } catch (ReflectiveOperationException | LinkageError e) {
                    // tenta o próximo
                }
            }
            if (driver == null) {
                throw new SQLException("Driver JDBC do MySQL não encontrado. "
                        + "Coloque o arquivo mysql-connector-j-8.x.jar na pasta lib.");
            }
        }
        return driver;
    }

    private static Connection abrir(String banco) throws SQLException {
        Driver d = driver();
        String params = "mysql".equals(esquema)
                ? "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Sao_Paulo&characterEncoding=UTF-8"
                : "?useSsl=false&allowPublicKeyRetrieval=true";
        String url = "jdbc:" + esquema + "://" + host + ":" + porta + "/" + banco + params;
        Properties props = new Properties();
        props.setProperty("user", usuario);
        props.setProperty("password", senha);
        Connection c = d.connect(url, props);
        if (c == null) {
            throw new SQLException("URL de conexão não aceita pelo driver: " + url);
        }
        return c;
    }

    public static Connection getConnection() throws SQLException {
        return abrir(BANCO);
    }

    /** Conexão sem banco selecionado (usada para criar o banco na primeira execução). */
    public static Connection getServerConnection() throws SQLException {
        return abrir("");
    }
}
