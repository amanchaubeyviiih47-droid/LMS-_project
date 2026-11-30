package lms;

/** Represents one book in the library. */
public class Book {
    private final String id;
    private final String title;
    private final String author;
    private boolean available;
    private String borrowedBy;

    public Book(String id, String title, String author) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.available = true;
        this.borrowedBy = "";
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public boolean isAvailable() {
        return available;
    }

    public String getBorrowedBy() {
        return borrowedBy;
    }

    public void borrow(String studentId) {
        available = false;
        borrowedBy = studentId;
    }

    public void giveBack() {
        available = true;
        borrowedBy = "";
    }

}
