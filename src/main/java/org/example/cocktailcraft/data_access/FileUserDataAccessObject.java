package org.example.cocktailcraft.data_access;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import org.example.cocktailcraft.entity.User;

/**
 * Stores accounts, password hashes, and favourites in a JSON file so that
 * users can log in again after restarting the application.
 */
public class FileUserDataAccessObject extends InMemoryUserDataAccessObject {

    private final Path filePath;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    /**
     * Creates a file-backed user store and loads any saved accounts.
     * @param filePath the JSON file that holds the accounts
     * @param cocktailReader the catalog used to validate favourite IDs
     */
    public FileUserDataAccessObject(Path filePath, CocktailJsonReader cocktailReader) {
        super(cocktailReader);
        this.filePath = filePath.toAbsolutePath();
        load();
    }

    @Override
    public void createUser(String username, String password) {
        super.createUser(username, password);
        persist();
    }

    @Override
    public void save(User user) {
        super.save(user);
        persist();
    }

    private void load() {
        if (Files.notExists(filePath)) {
            return;
        }

        try (Reader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            final StoredUser[] storedUsers = gson.fromJson(reader, StoredUser[].class);

            if (storedUsers == null) {
                return;
            }

            for (StoredUser stored : storedUsers) {
                if (stored == null || stored.id == null || stored.username == null
                        || stored.passwordHash == null) {
                    throw new IOException("Invalid user data.");
                }

                final User user = new User(stored.id, stored.username);

                if (stored.favourites != null) {
                    for (String cocktailId : stored.favourites) {
                        user.favourite(cocktailId);
                    }
                }

                restoreUser(user, stored.passwordHash);
            }
        } catch (IOException | JsonParseException exception) {
            throw new UncheckedIOException(
                    "Unable to read user data from " + filePath,
                    exception instanceof IOException
                            ? (IOException) exception
                            : new IOException(exception));
        }
    }

    private void persist() {
        final List<StoredUser> storedUsers = new ArrayList<>();

        for (User user : allUsers()) {
            final StoredUser stored = new StoredUser();
            stored.id = user.getId();
            stored.username = user.getName();
            stored.passwordHash = passwordHashFor(user.getName());
            stored.favourites = user.getFavourite();
            storedUsers.add(stored);
        }

        try {
            final Path directory = filePath.getParent();
            Files.createDirectories(directory);
            final Path temporaryFile = Files.createTempFile(directory, "users-", ".tmp");

            try {
                Files.writeString(temporaryFile, gson.toJson(storedUsers), StandardCharsets.UTF_8);
                moveIntoPlace(temporaryFile);
            } finally {
                Files.deleteIfExists(temporaryFile);
            }
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to save user data.", exception);
        }
    }

    private void moveIntoPlace(Path temporaryFile) throws IOException {
        try {
            Files.move(temporaryFile, filePath,
                    StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException exception) {
            Files.move(temporaryFile, filePath, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /** JSON shape of one stored account. */
    private static final class StoredUser {
        private String id;
        private String username;
        private String passwordHash;
        private List<String> favourites;
    }
}
