package server;

import common.network.CommandRequest;
import common.network.CommandResponse;
import server.commands.CommandExecutor;
import server.database.DatabaseManager;
import server.managers.CollectionManager;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Server {
    private static final Logger logger = Logger.getLogger(Server.class.getName());
    private static final int PORT = 8080;

    private final CommandExecutor commandExecutor;

    // Оставляем один пул потоков для обработки всех клиентских сессий.
    // Этого достаточно для эффективной работы, так как I/O операции в handleClient не блокируют друг друга.
    private final ExecutorService clientHandlerPool = Executors.newCachedThreadPool();

    public Server() {
        DatabaseManager databaseManager = new DatabaseManager();
        // CollectionManager и CommandExecutor инициализируются как и раньше.
        CollectionManager collectionManager = new CollectionManager(databaseManager);
        this.commandExecutor = new CommandExecutor(collectionManager, databaseManager);
    }

    /**
     * Запускает сервер, устанавливает обработчик завершения работы и слушает порт.
     */
    public void start() {
        // Добавляем "хук" для корректного завершения работы сервера при нажатии Ctrl+C
        Runtime.getRuntime().addShutdownHook(new Thread(this::shutdown));

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            logger.info("Сервер запущен. Ожидание подключений на порту " + PORT);

            while (!serverSocket.isClosed()) {
                try {
                    // Принимаем новое подключение
                    Socket clientSocket = serverSocket.accept();
                    logger.info("Новое подключение от клиента: " + clientSocket.getRemoteSocketAddress());
                    // Передаем обработку клиента в пул потоков, чтобы не блокировать прием новых подключений
                    clientHandlerPool.submit(() -> handleClient(clientSocket));
                } catch (IOException e) {
                    if (serverSocket.isClosed()) {
                        logger.info("Серверный сокет был закрыт.");
                    } else {
                        logger.log(Level.SEVERE, "Ошибка при принятии клиентского подключения", e);
                    }
                }
            }
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Критическая ошибка: не удалось запустить сервер на порту " + PORT, e);
        }
    }

    /**
     * Основной метод для обработки жизненного цикла одного клиентского подключения.
     * @param clientSocket Сокет подключенного клиента.
     */
    private void handleClient(Socket clientSocket) {
        try {
            // 1. Создаем ObjectOutputStream ПЕРВЫМ.
            ObjectOutputStream oos = new ObjectOutputStream(clientSocket.getOutputStream());

            // 2. Немедленно вызываем flush(), чтобы отправить заголовок клиенту.
            //    Это позволит клиенту успешно создать свой ObjectInputStream.
            oos.flush();

            // 3. Теперь, когда клиент "разблокирован", безопасно создаем ObjectInputStream.
            ObjectInputStream ois = new ObjectInputStream(clientSocket.getInputStream());

            // Цикл для непрерывного чтения команд от одного клиента
            while (clientSocket.isConnected() && !clientSocket.isClosed()) {
                // 1. Читаем запрос от клиента
                CommandRequest request = (CommandRequest) ois.readObject();
                logger.info("Получен запрос от " + clientSocket.getRemoteSocketAddress() + ": " + request.getCommand());

                // 2. Выполняем команду
                CommandResponse response = commandExecutor.execute(request);

                // 3. Отправляем ответ клиенту
                oos.writeObject(response);
                oos.flush();
                logger.info("Ответ отправлен клиенту " + clientSocket.getRemoteSocketAddress());
            }
        } catch (IOException | ClassNotFoundException e) {
            logger.warning("Клиент " + clientSocket.getRemoteSocketAddress() + " отключился. Причина: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                logger.warning("Ошибка при закрытии сокета клиента: " + e.getMessage());
            }
        }
    }

    /**
     * Метод для корректного завершения работы сервера.
     */
    private void shutdown() {
        logger.info("Завершение работы сервера...");
        // Останавливаем прием новых задач и пытаемся завершить уже запущенные
        clientHandlerPool.shutdown();
        logger.info("Пул потоков остановлен. Сервер выключен.");
    }

    public static void main(String[] args) {
        new Server().start();
    }
}