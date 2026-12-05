package org.example.cocktailcraft.data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.example.cocktailcraft.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileUserDataAccessObjectTest {

    private static final CocktailJsonReader READER = new CocktailJsonReader();

    @TempDir
    Path tempDir;

    @Test
    void accountSurvivesRestart() {
        final Path file = tempDir.resolve("users.json");
        final FileUserDataAccessObject first = new FileUserDataAccessObject(file, READER);
        first.createUser("alice", "secret");
        final String id = first.getUserByName("alice").getId();

        final FileUserDataAccessObject restarted = new FileUserDataAccessObject(file, READER);

        assertTrue(restarted.existsByName("alice"));
        assertTrue(restarted.validateCredentials("alice", "secret"));
        assertFalse(restarted.validateCredentials("alice", "wrong"));
        assertEquals(id, restarted.getUserByName("alice").getId());
    }

    @Test
    void favouritesSurviveRestart() {
        final Path file = tempDir.resolve("users.json");
        final FileUserDataAccessObject first = new FileUserDataAccessObject(file, READER);
        first.createUser("bob", "pw");
        final User bob = first.getUserByName("bob");
        bob.favourite("daiquiri");
        first.save(bob);

        final User reloaded = new FileUserDataAccessObject(file, READER).getUserByName("bob");

        assertNotNull(reloaded);
        assertEquals(List.of("daiquiri"), reloaded.getFavourite());
    }

    @Test
    void passwordIsNotStoredInPlainText() throws Exception {
        final Path file = tempDir.resolve("users.json");
        new FileUserDataAccessObject(file, READER).createUser("carol", "plain-password");

        final String content = Files.readString(file, StandardCharsets.UTF_8);

        assertTrue(content.contains("carol"));
        assertFalse(content.contains("plain-password"));
    }

    @Test
    void missingFileStartsEmpty() {
        final FileUserDataAccessObject dao =
                new FileUserDataAccessObject(tempDir.resolve("nested/users.json"), READER);

        assertFalse(dao.existsByName("anyone"));
    }

    @Test
    void corruptFileIsReported() throws Exception {
        final Path file = tempDir.resolve("users.json");
        Files.writeString(file, "{not json", StandardCharsets.UTF_8);

        assertThrows(UncheckedIOException.class, () -> new FileUserDataAccessObject(file, READER));
    }
}
