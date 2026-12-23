package com.warehouse.dao;

import com.warehouse.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvUserDaoTest {

    private static final User ALI = new User("Ali", "ali@mail.uz", "+998901234567", "salt:hash1");
    private static final User OLIM = new User("Olim G'aniyev", "olim@mail.uz", "+998907654321", "salt:hash2");

    @TempDir
    Path dir;

    private Path file;
    private UserDao dao;

    @BeforeEach
    void setUp() {
        file = dir.resolve("users.csv");
        dao = new CsvUserDao(file);
    }

    @Test
    void nobodyIsFoundBeforeTheFirstUserSignsUp() throws DaoException {
        assertTrue(dao.findByEmail("ali@mail.uz").isEmpty());
    }

    @Test
    void savedUsersAreFoundByEmailIgnoringCase() throws DaoException {
        dao.save(ALI);
        dao.save(OLIM);
        assertEquals(Optional.of(ALI), dao.findByEmail("ALI@mail.uz"));
        assertEquals(Optional.of(OLIM), new CsvUserDao(file).findByEmail("olim@mail.uz"));
        assertTrue(dao.findByEmail("nobody@mail.uz").isEmpty());
    }

    @Test
    void damagedLinesAreSkipped() throws DaoException, IOException {
        Files.writeString(file, "damaged line\n\n");
        dao.save(ALI);
        assertEquals(Optional.of(ALI), dao.findByEmail("ali@mail.uz"));
    }

    @Test
    void unusableFileThrowsDaoException() {
        UserDao broken = new CsvUserDao(dir); // a folder instead of a file
        assertThrows(DaoException.class, () -> broken.findByEmail("ali@mail.uz"));
        assertThrows(DaoException.class, () -> broken.save(ALI));
    }

    @Test
    void userTextDoesNotShowThePasswordHash() {
        assertFalse(ALI.toString().contains("hash1"));
    }
}
