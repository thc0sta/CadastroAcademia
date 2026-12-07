package academia;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.DriverPropertyInfo;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.logging.Logger;
 class ConexaoBD {

    private static final String USUARIO = "root";
    private static final String SENHA = "";

    private static final String PARAMETROS =
        "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String URL_SERVIDOR = "jdbc:mysql://localhost:3306/" + PARAMETROS;
    private static final String URL_BANCO = "jdbc:mysql://localhost:3306/academia" + PARAMETROS;

    private static boolean driverCarregado = false;
    private static boolean preparado = false;

    public static Connection getConexao() throws SQLException {
        carregarDriver();
        prepararBanco();
        return DriverManager.getConnection(URL_BANCO, USUARIO, SENHA);
    }


    private static synchronized void carregarDriver() throws SQLException {
        if (driverCarregado) {
            return;
        }


        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            driverCarregado = true;
            return;
        } catch (ClassNotFoundException e) {

        }


        File jar = procurarJar();
        if (jar == null) {
            throw new SQLException(
                "Não achei o driver do MySQL (mysql-connector-j.jar).\n"
                + "Procurei a partir de: " + System.getProperty("user.dir") + "\n"
                + "Coloque o arquivo dentro da pasta lib do projeto.");
        }
        try {
            URLClassLoader carregador = new URLClassLoader(
                new URL[] { jar.toURI().toURL() }, ConexaoBD.class.getClassLoader());
            Driver driver = (Driver) Class.forName("com.mysql.cj.jdbc.Driver", true, carregador)
                .getDeclaredConstructor().newInstance();
            DriverManager.registerDriver(new DriverEnvelope(driver));
            driverCarregado = true;
        } catch (Exception e) {
            throw new SQLException("Não consegui carregar o driver do arquivo " + jar + ": " + e, e);
        }
    }

    private static File procurarJar() {
        List<File> bases = new ArrayList<>();
        bases.add(new File(System.getProperty("user.dir")));
        try {
            File dir = new File(ConexaoBD.class.getProtectionDomain()
                .getCodeSource().getLocation().toURI());
            for (int i = 0; i < 4 && dir != null; i++) {
                bases.add(dir);
                dir = dir.getParentFile();
            }
        } catch (Exception e) {

        }

        for (File base : bases) {
            File achado = buscarJar(base, 0);
            if (achado != null) {
                return achado;
            }
        }
        return null;
    }

    private static File buscarJar(File pasta, int nivel) {
        File[] itens = pasta.listFiles();
        if (itens == null) {
            return null;
        }
        for (File f : itens) {
            if (f.isFile() && f.getName().startsWith("mysql-connector")
                    && f.getName().endsWith(".jar")) {
                return f;
            }
        }
        if (nivel >= 3) {
            return null;
        }
        for (File f : itens) {
            String nome = f.getName();
            if (f.isDirectory() && !nome.startsWith(".") && !nome.equalsIgnoreCase("AppData")) {
                File achado = buscarJar(f, nivel + 1);
                if (achado != null) {
                    return achado;
                }
            }
        }
        return null;
    }


    private static class DriverEnvelope implements Driver {
        private final Driver driver;

        DriverEnvelope(Driver driver) { this.driver = driver; }

        public Connection connect(String url, Properties info) throws SQLException {
            return driver.connect(url, info);
        }
        public boolean acceptsURL(String url) throws SQLException {
            return driver.acceptsURL(url);
        }
        public DriverPropertyInfo[] getPropertyInfo(String url, Properties info) throws SQLException {
            return driver.getPropertyInfo(url, info);
        }
        public int getMajorVersion() { return driver.getMajorVersion(); }
        public int getMinorVersion() { return driver.getMinorVersion(); }
        public boolean jdbcCompliant() { return driver.jdbcCompliant(); }
        public Logger getParentLogger() throws SQLFeatureNotSupportedException {
            return driver.getParentLogger();
        }
    }


    private static synchronized void prepararBanco() throws SQLException {
        if (preparado) {
            return;
        }
        try (Connection con = DriverManager.getConnection(URL_SERVIDOR, USUARIO, SENHA);
             Statement st = con.createStatement()) {

            st.executeUpdate("CREATE DATABASE IF NOT EXISTS academia");
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS academia.aluno ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "nome VARCHAR(100), "
                + "idade INT, "
                + "peso FLOAT, "
                + "altura FLOAT, "
                + "objetivo VARCHAR(200))");
            preparado = true;

        } catch (SQLException e) {
            throw new SQLException(
                "Não foi possível conectar ao MySQL.\n"
                + "Verifique se ele está ligado (XAMPP: botão Start no MySQL) "
                + "e se o usuário e a senha em ConexaoBD.java estão corretos.\n"
                + "Detalhe: " + e.getMessage(), e);
        }
    }
}
