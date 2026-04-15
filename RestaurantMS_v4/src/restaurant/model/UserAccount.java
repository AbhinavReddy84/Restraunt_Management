package restaurant.model;

import java.io.Serializable;

public class UserAccount implements Serializable {

    private static final long serialVersionUID = 10L;

    private String username;
    private String passwordHash;
    private String role;
    private String displayName;

    public UserAccount(String username, String passwordHash, String role, String displayName) {
        this.username     = username;
        this.passwordHash = passwordHash;
        this.role         = role;
        this.displayName  = displayName;
    }

    public static String hash(String password) {
        int h = 31;
        for (char c : password.toCharArray()) h = h * 31 + c;
        return Integer.toHexString(h);
    }

    public boolean checkPassword(String raw) {
        return passwordHash.equals(hash(raw));
    }

    public String getUsername()    { return username; }
    public String getRole()        { return role; }
    public String getDisplayName() { return displayName; }
}
