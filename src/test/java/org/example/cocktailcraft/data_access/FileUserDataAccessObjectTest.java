package org.example.cocktailcraft.data_access;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.example.cocktailcraft.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileUserDataAccessObjectTest {
    private static final String PASSWORD = "synthetic-local-password";

    @TempDir
    Path directory;

    @Test
    void reloadsIdentityCredentialsAndOrderedFavourites() throws IOException {
        final Path path = directory.resolve("users.json");
        final FileUserDataAccessObject first = open(path);
        first.createUser("Alice", PASSWORD);
        first.createUser("alice", PASSWORD);
        final User alice = first.getUserByName("Alice");
        UUID.fromString(alice.getId());
        alice.favourite("second");
        alice.favourite("first");
        first.save(alice);

        final FileUserDataAccessObject reopened = open(path);
        assertEquals(alice.getId(), reopened.getUserByName("Alice").getId());
        assertEquals(List.of("second", "first"), reopened.get(alice.getId()).getFavourite());
        assertTrue(reopened.validateCredentials("Alice", PASSWORD));
        assertFalse(reopened.validateCredentials("Alice", "wrong"));
        assertFalse(reopened.validateCredentials("ALICE", PASSWORD));
        assertTrue(reopened.getUserByName("alice").getFavourite().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> reopened.createUser("Alice", "replacement"));
        assertThrows(IllegalArgumentException.class, () -> reopened.save(new User(alice.getId(), "alice")));
        final String fileContents = Files.readString(path);
        assertFalse(fileContents.contains(PASSWORD));
        final JsonArray records = JsonParser.parseString(fileContents).getAsJsonArray();
        assertFalse(records.get(0).getAsJsonObject().get("passwordVerifier")
                .equals(records.get(1).getAsJsonObject().get("passwordVerifier")));
        assertTrue(open(path).validateCredentials("Alice", PASSWORD));
    }

    @Test
    void refusesMalformedAccountsAndPreservesTheFile() throws IOException {
        final Path path = directory.resolve("users.json");
        final FileUserDataAccessObject initial = open(path);
        initial.createUser("Alice", PASSWORD);
        final String valid = Files.readString(path);

        assertRejected(path, "{malformed");
        assertRejected(path, "null");
        assertRejected(path, "");
        for (String field : List.of("id", "username", "passwordVerifier", "favourites")) {
            assertRejected(path, altered(valid, record -> record.remove(field)));
        }
        assertRejected(path, altered(valid, record -> record.addProperty("id", "not-a-uuid")));
        assertRejected(path, altered(valid, record -> record.addProperty("username", 123)));
        assertRejected(path, altered(valid, record -> record.addProperty("passwordVerifier", "!!:!!")));
        assertRejected(path, altered(valid, record -> record.addProperty("passwordVerifier", "AQ==:AQ==")));
        assertRejected(path, altered(valid, record -> record.addProperty("favourites", "not-an-array")));

        final JsonArray records = JsonParser.parseString(valid).getAsJsonArray();
        final JsonObject duplicate = records.get(0).getAsJsonObject().deepCopy();
        duplicate.addProperty("id", UUID.randomUUID().toString());
        records.add(duplicate);
        assertRejected(path, records.toString());
        duplicate.addProperty("id", records.get(0).getAsJsonObject().get("id").getAsString());
        duplicate.addProperty("username", "Bob");
        assertRejected(path, records.toString());
    }

    @Test
    void rejectsUnreadableStorageInsteadOfStartingEmpty() throws IOException {
        final Path path = Files.createDirectory(directory.resolve("users.json"));
        assertThrows(UncheckedIOException.class, () -> open(path));
        assertTrue(Files.isDirectory(path));
    }

    @Test
    void failedReplacementLeavesTheCommittedSnapshotIntact() throws IOException {
        final Path path = directory.resolve("users.json");
        final FileUserDataAccessObject dao = open(path);
        dao.createUser("Alice", PASSWORD);
        final String originalFile = Files.readString(path);
        final Path saved = Files.move(path, directory.resolve("previous.json"));
        Files.createDirectory(path);
        Files.writeString(path.resolve("blocker"), "Keep this directory nonempty.");

        assertThrows(UncheckedIOException.class, () -> dao.createUser("Bob", PASSWORD));
        assertNull(dao.getUserByName("Bob"));
        final User candidate = dao.getUserByName("Alice");
        candidate.favourite("one");
        assertThrows(UncheckedIOException.class, () -> dao.save(candidate));
        assertTrue(dao.getUserByName("Alice").getFavourite().isEmpty());
        assertEquals(originalFile, Files.readString(saved));
        assertTrue(Files.exists(path.resolve("blocker")));
        try (var entries = Files.list(directory)) {
            assertFalse(entries.anyMatch(entry -> entry.getFileName().toString().endsWith(".tmp")));
        }
    }

    private static String altered(String json, Consumer<JsonObject> edit) {
        final JsonArray records = JsonParser.parseString(json).getAsJsonArray();
        edit.accept(records.get(0).getAsJsonObject());
        return records.toString();
    }

    private static void assertRejected(Path path, String invalid) throws IOException {
        Files.writeString(path, invalid);
        assertThrows(UncheckedIOException.class, () -> open(path));
        assertEquals(invalid, Files.readString(path));
    }

    private static FileUserDataAccessObject open(Path path) {
        return new FileUserDataAccessObject(path, new CocktailJsonReader());
    }
}
