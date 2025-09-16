package client;

import common.network.CommandRequest;
import common.network.CommandResponse;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Client {
    private static final Logger logger = Logger.getLogger(Client.class.getName());
    private static final String HOST = "helios.cs.ifmo.ru";
    private static final int PORT = 21584;
    private static final int CONNECTION_TIMEOUT = 5000;

    private Socket socket;
    private ObjectOutputStream oos;
    private ObjectInputStream ois;

    public void start() {
        try {
            connect();
            new ConsoleUI(this).startInteractiveMode();
        } catch (SocketTimeoutException e) {
            logger.severe("Не удалось подключиться к серверу за " + CONNECTION_TIMEOUT / 1000 + " секунд. Сервер недоступен или блокируется фаерволом.");
        } catch (IOException e) {
            logger.severe("Произошла ошибка ввода-вывода при подключении к серверу: " + e.getMessage());
        } finally {
            stop();
        }
    }

    /**
     * Устанавливает соединение с сервером с использованием таймаута.
     * @throws IOException если произошла ошибка ввода-вывода
     * @throws SocketTimeoutException если сервер не ответил за указанное время
     */
    private void connect() throws IOException {
        this.socket = new Socket();

        logger.info("Попытка подключения к " + HOST + ":" + PORT + "...");
        this.socket.connect(new InetSocketAddress(HOST, PORT), CONNECTION_TIMEOUT);

        this.oos = new ObjectOutputStream(socket.getOutputStream());
        this.oos.flush();
        this.ois = new ObjectInputStream(socket.getInputStream());

        logger.info("Подключение к серверу успешно установлено.");
    }

    public CommandResponse sendCommand(CommandRequest request) throws IOException, ClassNotFoundException {
        if (socket == null || !socket.isConnected() || socket.isClosed()) {
            throw new IOException("Соединение с сервером не установлено или было разорвано.");
        }
        oos.writeObject(request);
        oos.flush();
        return (CommandResponse) ois.readObject();
    }

    public void stop() {
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
                logger.info("Соединение с сервером разорвано.");
            }
        } catch (IOException e) {
            logger.log(Level.WARNING, "Ошибка при закрытии сокета.", e);
        }
    }

    public static void main(String[] args) {
        System.out.println("--- Client application is starting... ---");
        new Client().start();
    }
}