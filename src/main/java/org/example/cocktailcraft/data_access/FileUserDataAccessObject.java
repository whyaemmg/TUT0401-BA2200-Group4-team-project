package org.example.cocktailcraft.data_access;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.Strictness;

import org.example.cocktailcraft.entity.User;

public final class FileUserDataAccessObject implements UserDataAccess {
    private final Path filePath;
    private final CocktailJsonReader catalog;
    private final Gson gson = new GsonBuilder().setStrictness(Strictness.STRICT).setPrettyPrinting().create();
    private Map<String, Account> accounts;

    public FileUserDataAccessObject(Path filePath, CocktailJsonReader catalog) {
        this.filePath = filePath.toAbsolutePath();
        this.catalog = catalog;
        accounts = load();
    }

    @Override
    public boolean existsByName(String username) {
        return accounts.containsKey(username);
    }

    @Override
    public void createUser(String username, String password) {
        if (existsByName(username)) {
            throw new IllegalArgumentException("Username already exists.");
        }
        final Map<String, Account> next = new LinkedHashMap<>(accounts);
        next.put(username, new Account(UUID.randomUUID().toString(), username, PasswordHasher.hash(password),
                List.of()));
        commit(next);
    }

    @Override
    public boolean validateCredentials(String username, String password) {
        final Account account = accounts.get(username);
        return account != null && PasswordHasher.verify(password, account.passwordVerifier);
    }

    @Override
    public User getUserByName(String username) {
        final Account account = accounts.get(username);
        return account == null ? null : account.toUser();
    }

    @Override
    public User get(String userId) {
        for (Account account : accounts.values()) {
            if (account.id.equals(userId)) {
                return account.toUser();
            }
        }
        return null;
    }

    @Override
    public boolean existsByID(String cocktailId) {
        return catalog.existsByID(cocktailId);
    }

    @Override
    public void save(User user) {
        final Account account = accounts.get(user.getName());
        if (account == null || !account.id.equals(user.getId())) {
            throw new IllegalArgumentException("Cannot save favourites for an unknown account.");
        }
        final Map<String, Account> next = new LinkedHashMap<>(accounts);
        next.put(account.username, new Account(account.id, account.username, account.passwordVerifier,
                user.getFavourite()));
        commit(next);
    }

    private Map<String, Account> load() {
        try (Reader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            final JsonArray records = gson.fromJson(reader, JsonArray.class);
            if (records == null) {
                throw invalidFile();
            }
            final Map<String, Account> loaded = new LinkedHashMap<>();
            final Set<String> ids = new HashSet<>();
            for (JsonElement record : records) {
                final Account account = readAccount(record);
                if (!ids.add(account.id) || loaded.putIfAbsent(account.username, account) != null) {
                    throw invalidFile();
                }
            }
            return loaded;
        } catch (NoSuchFileException exception) {
            if (Files.notExists(filePath, LinkOption.NOFOLLOW_LINKS)) {
                return new LinkedHashMap<>();
            }
            throw new UncheckedIOException("Unable to load account storage.", exception);
        } catch (JsonParseException | IllegalArgumentException exception) {
            throw new UncheckedIOException(invalidFile());
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to load account storage.", exception);
        }
    }

    private static Account readAccount(JsonElement record) throws IOException {
        if (!record.isJsonObject()) {
            throw invalidFile();
        }
        final JsonObject fields = record.getAsJsonObject();
        final String id = requiredString(fields.get("id"));
        final String username = requiredString(fields.get("username"));
        final String verifier = requiredString(fields.get("passwordVerifier"));
        final String[] parts = verifier.split(":", -1);
        final Base64.Decoder decoder = Base64.getDecoder();
        if (!UUID.fromString(id).toString().equals(id) || parts.length != 2
                || decoder.decode(parts[0]).length != 16 || decoder.decode(parts[1]).length != 32) {
            throw invalidFile();
        }

        final JsonElement storedFavourites = fields.get("favourites");
        if (storedFavourites == null || !storedFavourites.isJsonArray()) {
            throw invalidFile();
        }
        final List<String> favourites = new ArrayList<>();
        final Set<String> seen = new HashSet<>();
        for (JsonElement item : storedFavourites.getAsJsonArray()) {
            final String favourite = requiredString(item);
            if (!seen.add(favourite)) {
                throw invalidFile();
            }
            favourites.add(favourite);
        }
        return new Account(id, username, verifier, favourites);
    }

    private static String requiredString(JsonElement value) throws IOException {
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()
                || value.getAsString().isBlank()) {
            throw invalidFile();
        }
        return value.getAsString();
    }

    private static IOException invalidFile() {
        return new IOException("Invalid account file.");
    }

    private void commit(Map<String, Account> next) {
        try {
            final Path directory = filePath.getParent();
            Files.createDirectories(directory);
            final Path temporary = Files.createTempFile(directory, "accounts-", ".tmp");
            try {
                Files.writeString(temporary, gson.toJson(next.values()), StandardCharsets.UTF_8);
                Files.move(temporary, filePath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                accounts = next;
            } finally {
                Files.deleteIfExists(temporary);
            }
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to save account storage.", exception);
        }
    }

    private static final class Account {
        private final String id;
        private final String username;
        private final String passwordVerifier;
        private final List<String> favourites;

        private Account(String id, String username, String passwordVerifier, List<String> favourites) {
            this.id = id;
            this.username = username;
            this.passwordVerifier = passwordVerifier;
            this.favourites = List.copyOf(favourites);
        }

        private User toUser() {
            return new User(id, username, favourites);
        }
    }
}
