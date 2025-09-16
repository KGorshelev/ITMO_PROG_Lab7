package client;

import common.data.*;
import common.network.CommandRequest;
import common.network.CommandResponse;

import java.io.IOException;
import java.util.Scanner;
import java.util.function.Predicate;

public class ConsoleUI {
    private final Client client;
    private final Scanner scanner;
    private boolean isRunning;
    private User currentUser;

    public ConsoleUI(Client client) {
        this.client = client;
        this.scanner = new Scanner(System.in);
        this.isRunning = true;
        this.currentUser = null;
    }

    public void startInteractiveMode() {
        System.out.println("Программа запущена. Введите 'register' или 'login' для начала работы.");
        System.out.println("Введите 'help' для списка команд.");

        while (isRunning) {
            try {
                System.out.print("> ");
                String inputLine = scanner.nextLine().trim();

                if (inputLine.isEmpty()) continue;

                CommandRequest request = parseCommand(inputLine);
                if (request == null) {
                    continue;
                }

                if ("exit".equalsIgnoreCase(request.getCommand())) {
                    System.out.println("Завершение работы клиента.");
                    isRunning = false;
                    break;
                }

                CommandResponse response = client.sendCommand(request);
                System.out.println("Ответ от сервера:\n" + response.getMessage());

                if (("register".equals(request.getCommand()) || "login".equals(request.getCommand()))
                        && !response.getMessage().toLowerCase().contains("ошибка")) {
                    this.currentUser = request.getUser();
                    System.out.println("Вы вошли в систему как: " + currentUser.getUsername());
                }

            } catch (IOException | ClassNotFoundException e) {
                System.err.println("Ошибка связи с сервером: " + e.getMessage());
                break;
            } catch (Exception e) {
                System.err.println("Произошла непредвиденная ошибка: " + e.getClass().getName() + " " + e.getMessage());
            }
        }
    }

    private CommandRequest parseCommand(String inputLine) {
        String[] parts = inputLine.split(" ", 2);
        String command = parts[0].toLowerCase();
        String arg = parts.length > 1 ? parts[1] : "";

        try {
            switch (command) {
                case "help":
                    return new CommandRequest(command, null);
                case "register":
                case "login":
                    User credentials = readUserCredentials();
                    return new CommandRequest(command, credentials);
                case "exit":
                    return new CommandRequest(command, null);
            }

            if (currentUser == null) {
                System.err.println("Ошибка: эта команда требует авторизации. Пожалуйста, выполните 'login' или 'register'.");
                return null;
            }

            switch (command) {
                case "info":
                case "show":
                case "clear":
                case "max_by_difficulty":
                case "print_unique_difficulty":
                    return new CommandRequest(command, currentUser);
                case "insert":
                    return new CommandRequest(command, currentUser, arg, readLabWork());
                case "update":
                    if (arg.isEmpty()) {
                        System.err.println("Ошибка: для команды update необходимо указать id.");
                        return null;
                    }
                    return new CommandRequest(command, currentUser, Long.parseLong(arg), readLabWork());
                case "remove_key":
                case "remove_lower_key":
                case "remove_any_by_description":
                    return new CommandRequest(command, currentUser, arg);
                case "replace_if_greater":
                case "replace_if_lower":
                    if (arg.isEmpty()) {
                        System.err.println("Ошибка: для этой команды необходимо указать ключ.");
                        return null;
                    }
                    return new CommandRequest(command, currentUser, arg, readLabWork());
                default:
                    System.err.println("Неизвестная команда. Введите 'help' для справки.");
                    return null;
            }
        } catch (NumberFormatException e) {
            System.err.println("Ошибка: неверный формат аргумента. Ожидалось число.");
            return null;
        }
    }

    /**
     * Вспомогательный метод для чтения логина и пароля с консоли.
     */
    private User readUserCredentials() {
        System.out.print("Введите логин: ");
        String username = scanner.nextLine().trim();
        System.out.print("Введите пароль: ");
        String password = scanner.nextLine().trim();
        return new User(username, password);
    }

    private LabWork readLabWork() {
        System.out.println("Введите данные для элемента коллекции:");
        String name = readStringField("Название лабораторной работы (не пустое):", s -> !s.isEmpty(), "Название не может быть пустым");
        Coordinates coordinates = readCoordinates();
        Float minimalPoint = readFloatField("Минимальный балл (число > 0):", f -> f > 0, "Должно быть число > 0");
        String description = readStringField("Описание (не пустое):", s -> !s.isEmpty(), "Описание не может быть пустым");
        Difficulty difficulty = readDifficulty();
        Discipline discipline = readDiscipline();
        return new LabWork(name, coordinates, minimalPoint, description, difficulty, discipline);
    }
    private Coordinates readCoordinates() {
        System.out.println("Координаты:");
        float x = readFloatField("X (число):", f -> true, "");
        Integer y = readIntegerField("Y (целое число, не null):", i -> true, "");
        return new Coordinates(x, y);
    }
    private Discipline readDiscipline() {
        System.out.println("Данные дисциплины:");
        String name = readStringField("Название дисциплины (не пустое):", s -> !s.isEmpty(), "Название не может быть пустым");
        Integer practicHours = readIntegerField("Часы практики (целое число > 0):", i -> i > 0, "Должно быть целое число > 0");
        int selfStudyHours = readIntegerField("Часы самостоятельной работы (целое число):", i -> true, "");
        return new Discipline(name, practicHours, selfStudyHours);
    }
    private Difficulty readDifficulty() {
        System.out.println("Доступные уровни сложности:");
        for (Difficulty d : Difficulty.values()) {
            System.out.println("- " + d.name());
        }
        return readEnumField("Уровень сложности (может быть пустым):", Difficulty.class);
    }
    private String readStringField(String prompt, Predicate<String> validator, String errorMessage) {
        while (true) {
            System.out.print(prompt + " ");
            String input = scanner.nextLine().trim();
            if (validator.test(input)) {
                return input;
            }
            System.err.println("Ошибка: " + errorMessage);
        }
    }
    private Float readFloatField(String prompt, Predicate<Float> validator, String errorMessage) {
        while (true) {
            System.out.print(prompt + " ");
            String input = scanner.nextLine().trim();
            try {
                Float value = Float.parseFloat(input);
                if (validator.test(value)) {
                    return value;
                }
                System.err.println("Ошибка: " + errorMessage);
            } catch (NumberFormatException e) {
                System.err.println("Ошибка: Должно быть число");
            }
        }
    }
    private Integer readIntegerField(String prompt, Predicate<Integer> validator, String errorMessage) {
        while (true) {
            System.out.print(prompt + " ");
            String input = scanner.nextLine().trim();
            try {
                Integer value = Integer.parseInt(input);
                if (validator.test(value)) {
                    return value;
                }
                System.err.println("Ошибка: " + errorMessage);
            } catch (NumberFormatException e) {
                System.err.println("Ошибка: Должно быть целое число");
            }
        }
    }
    private <T extends Enum<T>> T readEnumField(String prompt, Class<T> enumType) {
        while (true) {
            System.out.print(prompt + " ");
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.isEmpty()) {
                return null;
            }
            try {
                return Enum.valueOf(enumType, input);
            } catch (IllegalArgumentException e) {
                System.err.println("Ошибка: Такого значения не существует. Попробуйте еще раз.");
            }
        }
    }
}
