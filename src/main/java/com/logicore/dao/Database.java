package com.logicore.dao;

import com.logicore.service.DataAccessException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Optional;
import java.util.Properties;

/**
 * Στοιχεία σύνδεσης στη βάση MySQL, από το αρχείο {@code db.properties}
 * (πρότυπο: {@code src/main/resources/db.properties.example}). Το αρχείο αναζητείται:
 * <ol>
 *   <li>στη διαδρομή της ιδιότητας {@code -Dlogicore.db=...}, αν δοθεί,</li>
 *   <li>στον φάκελο από όπου τρέχει η εφαρμογή ({@code ./db.properties}),</li>
 *   <li>στο classpath ({@code src/main/resources/db.properties}).</li>
 * </ol>
 * Το {@code db.properties} δεν ανεβαίνει στο Git (.gitignore), γιατί έχει τον κωδικό της βάσης.
 */
public final class Database {

    /** Όνομα του αρχείου ρυθμίσεων. */
    public static final String FILE_NAME = "db.properties";

    private final String url;
    private final String user;
    private final String password;

    public Database(String url, String user, String password) {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("Λείπει το db.url");
        }
        this.url = url.trim();
        this.user = user == null ? "" : user.trim();
        this.password = password == null ? "" : password;
    }

    /** Τα στοιχεία από το db.properties, ή κενό αν δεν υπάρχει αρχείο ρυθμίσεων. */
    public static Optional<Database> fromConfig() {
        Properties props = new Properties();
        try {
            String explicit = System.getProperty("logicore.db");
            Path local = Path.of(explicit != null ? explicit : FILE_NAME);
            if (Files.isRegularFile(local)) {
                try (InputStream in = Files.newInputStream(local)) {
                    props.load(in);
                }
            } else {
                try (InputStream in = Database.class.getClassLoader().getResourceAsStream(FILE_NAME)) {
                    if (in == null) {
                        return Optional.empty();
                    }
                    props.load(in);
                }
            }
        } catch (IOException e) {
            throw new DataAccessException("Δεν διαβάστηκε το " + FILE_NAME + ": " + e.getMessage(), e);
        }
        return Optional.of(new Database(props.getProperty("db.url"), props.getProperty("db.user"),
                props.getProperty("db.password")));
    }

    /** Νέα σύνδεση. Ο οδηγός mysql-connector-j φορτώνεται αυτόματα από το classpath. */
    public Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public String getUrl() {
        return url;
    }
}
