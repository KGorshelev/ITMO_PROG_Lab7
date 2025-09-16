package server.database;

import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Logger;

public class DatabaseManager {
    private static final Logger logger = Logger.getLogger(DatabaseManager.class.getName());
    private static final String CONFIG_FILE = "db.cfg"; // Имя файла конфигурации

    private String dbUrl;
    private String username;
    private String password;
    private Connection connection;

    public DatabaseManager() {
        loadConfig();
        loadDriver();
    }

    /**
     * Загружает конфигурацию для подключения к базе данных из файла.
     */
    private void loadConfig() {
        Properties properties = new Properties();
        try (FileReader reader = new FileReader(CONFIG_FILE)) {
            properties.load(reader);
            this.dbUrl = properties.getProperty("db_url");
            this.username = properties.getProperty("db_user");
            this.password = properties.getProperty("db_password");
            logger.info("Конфигурация базы данных успешно загружена.");
        } catch (IOException e) {
            logger.severe("Критическая ошибка: не удалось загрузить файл конфигурации '" + CONFIG_FILE + "'. Убедитесь, что он существует и доступен.");
            // Завершаем работу, так как без конфигурации приложение бесполезно
            System.exit(1);
        }
    }

    /**
     * Загружает JDBC-драйвер для PostgreSQL.
     */
    private void loadDriver() {
        try {
            Class.forName("org.postgresql.Driver");
            logger.info("JDBC-драйвер PostgreSQL успешно загружен.");
        } catch (ClassNotFoundException e) {
            logger.severe("Критическая ошибка: JDBC-драйвер для PostgreSQL не найден. Убедитесь, что он добавлен в зависимости проекта.");
            System.exit(1);
        }
    }

    /**
     * Устанавливает соединение с базой данных.
     * @return Объект Connection для работы с БД.
     * @throws SQLException если произошла ошибка подключения.
     */
    public Connection getConnection() throws SQLException {
        // Переподключаемся, если соединение было закрыто или еще не установлено
        if (connection == null || connection.isClosed()) {
            try {
                connection = DriverManager.getConnection(dbUrl, username, password);
                logger.info("Соединение с базой данных установлено.");
            } catch (SQLException e) {
                logger.severe("Ошибка при установке соединения с базой данных: " + e.getMessage());
                // Пробрасываем исключение дальше, чтобы его можно было обработать
                throw e;
            }
        }
        return connection;
    }
}