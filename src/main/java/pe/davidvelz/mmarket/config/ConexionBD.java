package pe.davidvelz.mmarket.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.DriverPropertyInfo;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.logging.Logger;

public final class ConexionBD {

    private static final Properties PROPS = new Properties();
    private static final String ARCHIVO_CONFIG = "db.properties";
    private static final String ARCHIVO_DRIVER = "mysql-connector-j-9.3.0.jar";
    private static final String CLASE_DRIVER = "com.mysql.cj.jdbc.Driver";

    static {
        PROPS.putAll(cargarPropiedades());
        registrarDriver();
    }

    private ConexionBD() {
    }

    public static Connection getConexion() throws SQLException {
        try {
            return DriverManager.getConnection(
                    PROPS.getProperty("db.url"),
                    PROPS.getProperty("db.usuario"),
                    PROPS.getProperty("db.clave"));
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("No suitable driver")) {
                throw new SQLException("No se encontró el driver JDBC de MySQL. "
                        + "Comprueba pom.xml o que exista lib/" + ARCHIVO_DRIVER, e);
            }
            throw e;
        }
    }

    public static boolean probarConexion() {
        try (Connection cn = getConexion()) {
            return cn.isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }


    private static Properties cargarPropiedades() {
        Properties props = new Properties();
        try (InputStream in = ConexionBD.class.getClassLoader()
                                              .getResourceAsStream(ARCHIVO_CONFIG)) {
            if (in != null) {
                props.load(in);
                return props;
            }
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Error leyendo db.properties: " + e.getMessage());
        }

        File archivo = buscarArchivo(ARCHIVO_CONFIG, "src/main/resources/" + ARCHIVO_CONFIG);
        if (archivo != null) {
            try (InputStream in = new FileInputStream(archivo)) {
                props.load(in);
                return props;
            } catch (IOException e) {
                throw new ExceptionInInitializerError("Error leyendo " + archivo + ": " + e.getMessage());
            }
        }
        throw new IllegalStateException("No se encontró db.properties. Coloque el archivo en "
                + "src/main/resources/ o marque esa carpeta como Resources Root en IntelliJ.");
    }

    private static File buscarArchivo(String... rutas) {
        List<File> candidatos = new ArrayList<>();
        for (String ruta : rutas) {
            candidatos.add(new File(ruta));
        }
        try {
            File origen = new File(ConexionBD.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            File directorio = origen.isFile() ? origen.getParentFile() : origen;
            for (int nivel = 0; nivel < 6 && directorio != null; nivel++) {
                for (String ruta : rutas) {
                    candidatos.add(new File(directorio, ruta));
                }
                directorio = directorio.getParentFile();
            }
        } catch (Exception ignorado) {
        }
        for (File candidato : candidatos) {
            if (candidato.isFile()) {
                return candidato;
            }
        }
        return null;
    }


    private static void registrarDriver() {
        try {
            Class.forName(CLASE_DRIVER);
            return;
        } catch (ClassNotFoundException ignorado) {
        }
        File jar = buscarArchivo("lib/" + ARCHIVO_DRIVER);
        if (jar == null) {
            return;
        }
        try {
            URLClassLoader cargador = new URLClassLoader(
                    new URL[]{jar.toURI().toURL()}, ConexionBD.class.getClassLoader());
            Driver driver = (Driver) Class.forName(CLASE_DRIVER, true, cargador)
                    .getDeclaredConstructor().newInstance();
            DriverManager.registerDriver(new DriverDelegado(driver));
        } catch (Exception ignorado) {
        }
    }

    private static final class DriverDelegado implements Driver {

        private final Driver real;

        DriverDelegado(Driver real) {
            this.real = real;
        }

        @Override
        public Connection connect(String url, Properties info) throws SQLException {
            return real.connect(url, info);
        }

        @Override
        public boolean acceptsURL(String url) throws SQLException {
            return real.acceptsURL(url);
        }

        @Override
        public DriverPropertyInfo[] getPropertyInfo(String url, Properties info) throws SQLException {
            return real.getPropertyInfo(url, info);
        }

        @Override
        public int getMajorVersion() {
            return real.getMajorVersion();
        }

        @Override
        public int getMinorVersion() {
            return real.getMinorVersion();
        }

        @Override
        public boolean jdbcCompliant() {
            return real.jdbcCompliant();
        }

        @Override
        public Logger getParentLogger() throws SQLFeatureNotSupportedException {
            return real.getParentLogger();
        }
    }
}
