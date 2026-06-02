package paoj.banking_app.database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection
{
    private static final String CONFIG_FILE = "application.properties";
    private static DatabaseConnection instance;
    private final String url;
    private final String user;
    private final String password;

    private DatabaseConnection()
    {
        Properties properties = loadProperties();
        this.url = normalizeUrl(properties.getProperty("db.url"));
        this.user = properties.getProperty("db.user");
        this.password = properties.getProperty("db.password");
        validate();
    }

    public static DatabaseConnection getInstance()
    {
        if (instance == null)
        {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException
    {
        return DriverManager.getConnection(url, user, password);
    }

    private Properties loadProperties()
    {
        Properties properties = new Properties();
        try (InputStream input = DatabaseConnection.class.getClassLoader().getResourceAsStream(CONFIG_FILE))
        {
            if (input == null)
            {
                Path configPath = Path.of("src/main/resources", CONFIG_FILE);
                if (!Files.exists(configPath))
                {
                    throw new IllegalStateException("Lipseste fisierul src/main/resources/application.properties.");
                }
                try (InputStream fileInput = Files.newInputStream(configPath))
                {
                    properties.load(fileInput);
                }
                return properties;
            }
            properties.load(input);
            return properties;
        }
        catch (IOException e)
        {
            throw new IllegalStateException("Nu pot citi configuratia bazei de date.", e);
        }
    }

    private String normalizeUrl(String rawUrl)
    {
        if (rawUrl == null || rawUrl.isBlank())
        {
            return rawUrl;
        }
        if (rawUrl.startsWith("postgresql://"))
        {
            return "jdbc:" + rawUrl;
        }
        return rawUrl;
    }

    private void validate()
    {
        if (url == null || url.isBlank() || user == null || user.isBlank() || password == null || password.isBlank())
        {
            throw new IllegalStateException("Configuratia bazei de date este incompleta.");
        }
    }
}
