package client;

import common.network.CommandRequest;
import common.network.CommandResponse;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Client {
    private static final Logger logger = Logger.getLogger(Client.class.getName());
    private static final String HOST = "localhost";
    private static final int PORT = 8080;

    private Socket socket;
    private ObjectOutputStream oos;
    private ObjectInputStream ois;

    public void start() {
        try {
            connect();
            new ConsoleUI(this).startInteractiveMode();
        } catch (IOException e) {
            logger.severe("Не удалось подключиться к серверу: " + e.getMessage());
            e.printStackTrace();
        } finally {
            stop();
        }
    }

    private void connect() throws IOException {
        this.socket = new Socket(HOST, PORT);
        this.oos = new ObjectOutputStream(socket.getOutputStream());
        this.oos.flush();
        this.ois = new ObjectInputStream(socket.getInputStream());
        logger.info("Подключение к серверу установлено.");
    }

    public CommandResponse sendCommand(CommandRequest request) throws IOException, ClassNotFoundException {
        if (socket == null || !socket.isConnected() || socket.isClosed()) {
            throw new IOException("Соединение с сервером не установлено.");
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
