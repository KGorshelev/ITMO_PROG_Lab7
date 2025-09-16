package server.commands;

import common.data.LabWork;
import common.data.User;
import common.network.CommandRequest;
import common.network.CommandResponse;
import server.database.DatabaseManager;
import server.database.UserDAO;
import server.managers.CollectionManager;

import java.sql.Connection;
import java.sql.SQLException;

public class CommandExecutor {
    private final CollectionManager collectionManager;
    private final DatabaseManager databaseManager;

    public CommandExecutor(CollectionManager collectionManager, DatabaseManager databaseManager) {
        this.collectionManager = collectionManager;
        this.databaseManager = databaseManager;
    }

    public CommandResponse execute(CommandRequest request) {
        String command = request.getCommand();
        User user = request.getUser();
        Object[] args = request.getArgs();

        try (Connection connection = databaseManager.getConnection()) {
            UserDAO userDAO = new UserDAO(connection);

            if ("register".equals(command)) {
                return new CommandResponse(userDAO.addUser(user) ? "Пользователь успешно зарегистрирован." : "Пользователь с таким именем уже существует.", null);
            }
            if ("login".equals(command)) {
                return new CommandResponse(userDAO.isValidUser(user) ? "Вы успешно вошли в систему." : "Неверный логин или пароль.", null);
            }
            if ("help".equals(command)) {
                String helpText = "info, show, insert, update, remove_key, clear, exit, ..."; // Добавьте сюда полный текст справки
                return new CommandResponse(helpText, null);
            }

            if (user == null || !userDAO.isValidUser(user)) {
                return new CommandResponse("Ошибка: неверный логин/пароль или вы не авторизованы.", null);
            }
            int userId = userDAO.getUserIdByUsername(user.getUsername());
            if (userId == -1) return new CommandResponse("Критическая ошибка: не удалось получить ID пользователя.", null);

            switch (command) {
                case "info":
                    return new CommandResponse(collectionManager.info(), null);
                case "show":
                    return new CommandResponse(collectionManager.show(), null);
                case "insert":
                    if (args.length == 2 && args[0] instanceof String && args[1] instanceof LabWork) {
                        return new CommandResponse(collectionManager.insert((String) args[0], (LabWork) args[1], userId), null);
                    }
                    break;
                case "update":
                    if (args.length == 2 && args[0] instanceof Long && args[1] instanceof LabWork) {
                        return new CommandResponse(collectionManager.update((Long) args[0], (LabWork) args[1], userId), null);
                    }
                    break;
                case "remove_key":
                    if (args.length == 1 && args[0] instanceof String) {
                        return new CommandResponse(collectionManager.removeKey((String) args[0], userId), null);
                    }
                    break;
                case "clear":
                    return new CommandResponse(collectionManager.clear(userId), null);
                case "max_by_difficulty":
                    return new CommandResponse(collectionManager.maxByDifficulty(), null);
                default:
                    return new CommandResponse("Неизвестная команда.", null);
            }
            return new CommandResponse("Неверные аргументы для команды '" + command + "'.", null);
        } catch (SQLException e) {
            return new CommandResponse("Ошибка при работе с базой данных: " + e.getMessage(), null);
        }
    }
}