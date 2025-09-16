package server.auth;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.logging.Logger;

/**
 * Утилитарный класс для хэширования паролей с использованием алгоритма SHA-224.
 */
public class PasswordHasher {
    private static final Logger logger = Logger.getLogger(PasswordHasher.class.getName());
    private static final String ALGORITHM = "SHA-224";

    /**
     * Хэширует переданную строку (пароль).
     *
     * @param password Пароль для хэширования.
     * @return Хэш пароля в виде шестнадцатеричной строки или null в случае ошибки.
     */
    public static String hashPassword(String password) {
        if (password == null || password.isEmpty()) {
            return null;
        }
        try {
            MessageDigest md = MessageDigest.getInstance(ALGORITHM);
            byte[] messageDigest = md.digest(password.getBytes(StandardCharsets.UTF_8));

            BigInteger no = new BigInteger(1, messageDigest);
            StringBuilder hashText = new StringBuilder(no.toString(16));

            while (hashText.length() < 56) {
                hashText.insert(0, "0");
            }

            return hashText.toString();
        } catch (NoSuchAlgorithmException e) {
            logger.severe("Критическая ошибка: алгоритм хэширования " + ALGORITHM + " не найден.");
            throw new RuntimeException("Не удалось найти алгоритм хэширования", e);
        }
    }
}
