package server.database;

import common.data.User;
import server.auth.PasswordHasher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Logger;

/**
 * DAO для операций с пользователями в базе данных.
 */
public class UserDAO {
    private static final Logger logger = Logger.getLogger(UserDAO.class.getName());
    private final Connection connection;

    private static final String INSERT_USER_SQL = "INSERT INTO users (username, password_hash) VALUES (?, ?)";
    private static final String SELECT_USER_BY_USERNAME_SQL = "SELECT * FROM users WHERE username = ?";

    public UserDAO(Connection connection) {
        this.connection = connection;
    }

    /**
     * Добавляет нового пользователя в базу данных.
     * @param user Объект пользователя с логином и паролем.
     * @return true, если пользователь успешно добавлен, иначе false.
     */
    public boolean addUser(User user) {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_USER_SQL)) {
            statement.setString(1, user.getUsername());
            statement.setString(2, PasswordHasher.hashPassword(user.getPassword()));
            int affectedRows = statement.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            logger.warning("Ошибка при добавлении пользователя " + user.getUsername() + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Проверяет учетные данные пользователя.
     * @param user Объект пользователя с логином и паролем для проверки.
     * @return true, если логин и пароль верны, иначе false.
     */
    public boolean isValidUser(User user) {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_USER_BY_USERNAME_SQL)) {
            statement.setString(1, user.getUsername());
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                String storedHash = rs.getString("password_hash");
                String providedHash = PasswordHasher.hashPassword(user.getPassword());
                return storedHash.equals(providedHash);
            }
            return false;
        } catch (SQLException e) {
            logger.warning("Ошибка при проверке пользователя " + user.getUsername() + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Получает ID пользователя по его имени.
     * @param username Имя пользователя.
     * @return ID пользователя или -1, если пользователь не найден.
     */
    public int getUserIdByUsername(String username) {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_USER_BY_USERNAME_SQL)) {
            statement.setString(1, username);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
        } catch (SQLException e) {
            logger.warning("Ошибка при получении ID пользователя " + username + ": " + e.getMessage());
        }
        return -1;
    }
}