package com.warehouse.dao;

import com.warehouse.entity.User;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Stores users in a text file, one user per line: {@code name;email;phone;passwordHash}.
 * The file is created when the first user signs up.
 */
public class CsvUserDao implements UserDao {

    private static final Logger LOG = Logger.getLogger(CsvUserDao.class.getName());
    private static final String DELIMITER = ";";
    private static final int FIELDS = 4;

    private final Path file;

    /**
     * @param file the file with the users; it does not have to exist yet
     */
    public CsvUserDao(Path file) {
        if (file == null) {
            throw new IllegalArgumentException("Users file is required");
        }
        this.file = file;
    }

    @Override
    public Optional<User> findByEmail(String email) throws DaoException {
        if (!Files.exists(file)) {
            return Optional.empty();
        }
        try {
            int number = 0;
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                number++;
                String[] fields = line.split(DELIMITER, -1);
                if (fields.length != FIELDS) {
                    LOG.log(Level.WARNING, "Skipped damaged line {0} of the users file", number);
                } else if (fields[1].equalsIgnoreCase(email)) {
                    return Optional.of(new User(fields[0], fields[1], fields[2], fields[3]));
                }
            }
            return Optional.empty();
        } catch (IOException | IllegalArgumentException e) {
            throw new DaoException("Cannot read users file " + file + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void save(User user) throws DaoException {
        String line = String.join(DELIMITER, user.name(), user.email(), user.phone(), user.passwordHash())
                + System.lineSeparator();
        try {
            Files.writeString(file, line, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new DaoException("Cannot write users file " + file + ": " + e.getMessage(), e);
        }
    }
}
