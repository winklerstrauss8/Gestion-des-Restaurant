package projet.utils;

public class DatabaseConfig {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/restaurant_db";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    private DatabaseConfig(){}

    static String getUrl() {
        return getEnvOrProperty("DB_URL", DEFAULT_URL);
    }

    static String getUser() {
        return getEnvOrProperty("DB_USER", DEFAULT_USER);
    }

    static String getPassword() {
        return getEnvOrProperty("DB_PASSWORD", DEFAULT_PASSWORD);
    }

    static void warnIfInsecureDefaults() {
        String user = getUser();
        String pwd = getPassword();
        if ("root".equalsIgnoreCase(user) || pwd == null || pwd.isEmpty()) {
            System.err.println("[SECURITY] DB_USER=root ou DB_PASSWORD vide. "
                    + "Pour renforcer la sécurité, définissez DB_USER / DB_PASSWORD (variables d'environnement ou -D...).");
        }
    }

    private static String getEnvOrProperty(String key, String defaultValue) {
        String v = System.getenv(key);
        if (v != null && !v.trim().isEmpty()) {
            return v.trim();
        }
        v = System.getProperty(key);
        if (v != null && !v.trim().isEmpty()) {
            return v.trim();
        }
        return defaultValue;
    }
}
