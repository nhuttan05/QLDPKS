package Util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utility for password security using BCrypt hashing.
 * 10/10 Standard: Never store plain-text passwords.
 */
public class PasswordUtil {

    /**
     * Hash a plain-text password.
     * @param plainPassword The password to hash.
     * @return The hashed password.
     */
    public static String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
    }

    /**
     * Verify a plain-text password against a hash.
     * @param plainPassword The plain password.
     * @param hashedPassword The hash from database.
     * @return true if matches, false otherwise.
     */
    public static boolean checkPassword(String plainPassword, String hashedPassword) {
        if (hashedPassword == null || !hashedPassword.startsWith("$2a$")) {
            // Fallback for non-hashed passwords (useful during migration)
            return plainPassword.equals(hashedPassword);
        }
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (Exception e) {
            return false;
        }
    }
}
