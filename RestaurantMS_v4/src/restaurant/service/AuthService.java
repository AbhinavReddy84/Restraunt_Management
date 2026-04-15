package restaurant.service;

import restaurant.model.UserAccount;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class AuthService {

    private static final String FILE = "users.ser";
    private final Map<String, UserAccount> users = new HashMap<>();

    public AuthService() {
        loadUsers();
        if (users.isEmpty()) {
            register("admin", "admin123", "Admin", "Administrator");
        }
    }

    public synchronized boolean register(String username, String password, String role, String displayName) {
        if (username == null || username.trim().isEmpty())   throw new IllegalArgumentException("Username cannot be empty.");
        if (password == null || password.length() < 6)      throw new IllegalArgumentException("Password must be at least 6 characters.");
        if (users.containsKey(username.toLowerCase()))       throw new IllegalArgumentException("Username '" + username + "' is already taken.");

        UserAccount account = new UserAccount(username.toLowerCase(),
                UserAccount.hash(password), role, displayName);
        users.put(username.toLowerCase(), account);
        saveUsers();
        return true;
    }

    public UserAccount login(String username, String password) {
        if (username == null || username.trim().isEmpty()) throw new IllegalArgumentException("Username cannot be empty.");
        if (password == null || password.isEmpty())        throw new IllegalArgumentException("Password cannot be empty.");

        UserAccount acc = users.get(username.trim().toLowerCase());
        if (acc == null || !acc.checkPassword(password))
            throw new IllegalArgumentException("Incorrect username or password.");
        return acc;
    }

    @SuppressWarnings("unchecked")
    private void loadUsers() {
        File f = new File(FILE);
        if (!f.exists()) return;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            Map<String, UserAccount> loaded = (Map<String, UserAccount>) ois.readObject();
            users.putAll(loaded);
        } catch (Exception ignored) {}
    }

    private void saveUsers() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE))) {
            oos.writeObject(users);
        } catch (IOException ignored) {}
    }
}
