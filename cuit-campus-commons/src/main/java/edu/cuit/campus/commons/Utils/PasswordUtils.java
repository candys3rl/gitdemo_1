package edu.cuit.campus.commons.Utils;

import org.springframework.stereotype.Component;
import org.mindrot.jbcrypt.BCrypt;

@Component
public class PasswordUtils {
    public static String hashPassword(String plainTextPassword) {
        return BCrypt.hashpw(plainTextPassword, BCrypt.gensalt());
    }

    public static boolean checkPassword(String plainTextPassword, String hashedPassword) {
        return BCrypt.checkpw(plainTextPassword, hashedPassword);
    }
}
