package lms;

/** Student account; its ID links borrowed books to the borrower. */
public class Student extends User {
    private final String id;

    public Student(String id, String name, String username, String password) {
        super(name, username, password);
        this.id = id;
    }

    public String getId() {
        return id;
    }
}
