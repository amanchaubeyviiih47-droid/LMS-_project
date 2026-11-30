package lms;

/** Parent class demonstrating inheritance and encapsulation. */
public abstract class User {
    private final String name;
    private final String username;
    private final String password;

    protected User(String name, String username, String password) {
        this.name = name;
        this.username = username;
        this.password = password;
    }

    public String getName() {
        return name;
    }

    /**
     * Checks the entered credentials against this user's configured credentials.
     */
    public boolean login(String enteredUsername, String enteredPassword) {
        return username.equals(enteredUsername) && password.equals(enteredPassword);
    }
}
