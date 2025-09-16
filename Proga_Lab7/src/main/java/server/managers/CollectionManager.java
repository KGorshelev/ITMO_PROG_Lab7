package server.managers;

import common.data.LabWork;
import server.database.DatabaseManager;
import server.database.LabWorkDAO;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class CollectionManager {
    private static final Logger logger = Logger.getLogger(CollectionManager.class.getName());

    private HashMap<String, LabWork> collection;
    private final DatabaseManager databaseManager;
    private final LocalDateTime initializationDate;
    private final ReentrantLock lock = new ReentrantLock();

    public CollectionManager(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
        this.initializationDate = LocalDateTime.now();
        loadCollectionFromDB();
    }

    private void loadCollectionFromDB() {
        lock.lock();
        try (Connection conn = databaseManager.getConnection()) {
            LabWorkDAO labWorkDAO = new LabWorkDAO(conn);
            this.collection = labWorkDAO.getAll();
            logger.info("Коллекция успешно загружена из БД. Количество элементов: " + collection.size());
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Ошибка загрузки коллекции из БД!", e);
            this.collection = new HashMap<>();
        } finally {
            lock.unlock();
        }
    }

    public String info() {
        lock.lock();
        try {
            return String.format("Тип коллекции: %s\nДата инициализации: %s\nКоличество элементов: %d",
                    collection.getClass().getName(), initializationDate, collection.size());
        } finally {
            lock.unlock();
        }
    }

    public String show() {
        lock.lock();
        try {
            if (collection.isEmpty()) return "Коллекция пуста.";
            return collection.values().stream()
                    .sorted(Comparator.comparing(LabWork::getName))
                    .map(LabWork::toString)
                    .collect(Collectors.joining("\n"));
        } finally {
            lock.unlock();
        }
    }

    public String insert(String key, LabWork labWork, int userId) {
        lock.lock();
        try {
            if (collection.containsKey(key)) return "Элемент с таким ключом уже существует.";
            try (Connection conn = databaseManager.getConnection()) {
                LabWorkDAO labWorkDAO = new LabWorkDAO(conn);
                long newId = labWorkDAO.add(labWork, userId, key);
                labWork.setId(newId);
                labWork.setUserId(userId);
                labWork.setCreationDate(LocalDateTime.now()); // Устанавливаем время, т.к. в БД оно уже есть
                collection.put(key, labWork);
                return "Элемент успешно добавлен.";
            } catch (SQLException e) {
                logger.log(Level.WARNING, "Ошибка добавления элемента в БД", e);
                return "Ошибка БД при добавлении элемента.";
            }
        } finally {
            lock.unlock();
        }
    }

    public String update(long id, LabWork newLabWork, int userId) {
        lock.lock();
        try {
            String keyToUpdate = null;
            LabWork oldLabWork = null;
            for (Map.Entry<String, LabWork> entry : collection.entrySet()) {
                if (entry.getValue().getId() == id) {
                    keyToUpdate = entry.getKey();
                    oldLabWork = entry.getValue();
                    break;
                }
            }

            if (oldLabWork == null) return "Элемент с id=" + id + " не найден.";
            if (oldLabWork.getUserId() != userId) return "Ошибка: вы не можете изменять чужие объекты.";

            try (Connection conn = databaseManager.getConnection()) {
                LabWorkDAO labWorkDAO = new LabWorkDAO(conn);
                newLabWork.setId(id);
                if (labWorkDAO.update(newLabWork)) {
                    newLabWork.setUserId(userId);
                    newLabWork.setCreationDate(oldLabWork.getCreationDate());
                    collection.put(keyToUpdate, newLabWork);
                    return "Элемент с id=" + id + " успешно обновлен.";
                } else {
                    return "Не удалось обновить элемент в БД.";
                }
            } catch (SQLException e) {
                logger.log(Level.WARNING, "Ошибка обновления элемента в БД", e);
                return "Ошибка БД при обновлении элемента.";
            }
        } finally {
            lock.unlock();
        }
    }

    public String removeKey(String key, int userId) {
        lock.lock();
        try {
            LabWork labWorkToRemove = collection.get(key);
            if (labWorkToRemove == null) return "Элемент с ключом '" + key + "' не найден.";
            if (labWorkToRemove.getUserId() != userId) return "Ошибка: вы не можете удалять чужие объекты.";

            try (Connection conn = databaseManager.getConnection()) {
                LabWorkDAO labWorkDAO = new LabWorkDAO(conn);
                if (labWorkDAO.delete(key)) {
                    collection.remove(key);
                    return "Элемент с ключом '" + key + "' успешно удален.";
                } else {
                    return "Не удалось удалить элемент из БД.";
                }
            } catch (SQLException e) {
                logger.log(Level.WARNING, "Ошибка удаления элемента из БД", e);
                return "Ошибка БД при удалении элемента.";
            }
        } finally {
            lock.unlock();
        }
    }

    public String clear(int userId) {
        lock.lock();
        try {
            try (Connection conn = databaseManager.getConnection()) {
                LabWorkDAO labWorkDAO = new LabWorkDAO(conn);
                labWorkDAO.clear(userId); // Удаляем из БД
                collection.entrySet().removeIf(entry -> entry.getValue().getUserId() == userId); // Удаляем из памяти
                return "Все принадлежащие вам элементы были удалены.";
            } catch (SQLException e) {
                logger.log(Level.WARNING, "Ошибка очистки элементов в БД", e);
                return "Ошибка БД при очистке элементов.";
            }
        } finally {
            lock.unlock();
        }
    }

    public String maxByDifficulty() {
        lock.lock();
        try {
            return collection.values().stream()
                    .filter(lw -> lw.getDifficulty() != null)
                    .max(Comparator.comparing(LabWork::getDifficulty))
                    .map(lw -> "Элемент с максимальной сложностью:\n" + lw.toString())
                    .orElse("Элементы с указанной сложностью отсутствуют.");
        } finally {
            lock.unlock();
        }
    }
}