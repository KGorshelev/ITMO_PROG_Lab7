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
    private static final int PORT = 21584;

    private final CommandExecutor commandExecutor;

    private final ExecutorService clientHandlerPool = Executors.newCachedThreadPool();

    public Server() {
        DatabaseManager databaseManager = new DatabaseManager();
        CollectionManager collectionManager = new CollectionManager(databaseManager);
        this.commandExecutor = new CommandExecutor(collectionManager, databaseManager);
    }

    /**
     * Запускает сервер, устанавливает обработчик завершения работы и слушает порт.
     */
    public void start() {
        Runtime.getRuntime().addShutdownHook(new Thread(this::shutdown));
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            logger.info("Сервер запущен. Ожидание подключений на порту " + PORT);

            while (!serverSocket.isClosed()) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    logger.info("Новое подключение от клиента: " + clientSocket.getRemoteSocketAddress());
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
            ObjectOutputStream oos = new ObjectOutputStream(clientSocket.getOutputStream());
            oos.flush();
            ObjectInputStream ois = new ObjectInputStream(clientSocket.getInputStream());
            while (clientSocket.isConnected() && !clientSocket.isClosed()) {
                CommandRequest request = (CommandRequest) ois.readObject();
                logger.info("Получен запрос от " + clientSocket.getRemoteSocketAddress() + ": " + request.getCommand());

                CommandResponse response = commandExecutor.execute(request);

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
        clientHandlerPool.shutdown();
        logger.info("Пул потоков остановлен. Сервер выключен.");
    }

    public static void main(String[] args) {
        new Server().start();
    }
}