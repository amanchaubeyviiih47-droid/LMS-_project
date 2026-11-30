package lms;

import java.util.ArrayList;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Locale;

/** Manages the book collection and borrowing operations. */
public class Library {
    private final List<Book> books = new ArrayList<Book>();
    private final Path dataFile;
    private int generatedId = 100;

    public Library() throws IOException {
        this(Paths.get("books.txt"));
    }

    Library(Path dataFile) throws IOException {
        this.dataFile = dataFile;
        loadBooks();
    }

    /**
     * Matches a case-insensitive query against each book's title, author, or ID.
     */
    public List<Book> searchBooks(String keyword) {
        String query = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        List<Book> matches = new ArrayList<Book>();
        for (Book book : books) {
            if (query.isEmpty()
                    || book.getTitle().toLowerCase(Locale.ROOT).contains(query)
                    || book.getAuthor().toLowerCase(Locale.ROOT).contains(query)
                    || book.getId().toLowerCase(Locale.ROOT).contains(query)) {
                matches.add(book);
            }
        }
        return matches;
    }

    /** Generates an ID for a newly added book. */
    public String nextBookId() {
        do {
            generatedId++;
        } while (findBook("B" + generatedId) != null);
        return "B" + generatedId;
    }

    public void addBook(Book book) throws IOException {
        if (book == null)
            return;
        books.add(book);
        try {
            saveBooks();
        } catch (IOException e) {
            books.remove(books.size() - 1);
            throw e;
        }
    }

    /** Returns false if the book is missing or already borrowed. */
    public boolean borrowBook(String bookId, Student student) throws IOException {
        Book book = findBook(bookId);
        if (book == null)
            return false;
        if (!book.isAvailable())
            return false;
        book.borrow(student.getId());
        try {
            saveBooks();
        } catch (IOException e) {
            book.giveBack();
            throw e;
        }
        return true;
    }

    /** Returns a book only when it is currently borrowed by this student. */
    public boolean returnBook(String bookId, Student student) throws IOException {
        Book book = findBook(bookId);
        if (book == null || book.isAvailable() || !book.getBorrowedBy().equals(student.getId()))
            return false;
        book.giveBack();
        try {
            saveBooks();
        } catch (IOException e) {
            book.borrow(student.getId());
            throw e;
        }
        return true;
    }

    private Book findBook(String id) {
        for (Book book : books) {
            if (book.getId().equalsIgnoreCase(id))
                return book;
        }
        return null;
    }

    private void loadBooks() throws IOException {
        if (!Files.exists(dataFile))
            return;

        List<Book> loadedBooks = new ArrayList<Book>();
        List<String> lines = Files.readAllLines(dataFile, StandardCharsets.UTF_8);
        for (int i = 0; i < lines.size(); i++) {
            String[] fields = lines.get(i).split("\t", -1);
            if (fields.length != 5) {
                throw new IOException("Invalid book data on line " + (i + 1) + " of " + dataFile);
            }

            String id = unescape(fields[0], i);
            String title = unescape(fields[1], i);
            String author = unescape(fields[2], i);
            String availableValue = fields[3];
            String borrowedBy = unescape(fields[4], i);
            if (!"true".equals(availableValue) && !"false".equals(availableValue)) {
                throw new IOException("Invalid availability on line " + (i + 1) + " of " + dataFile);
            }

            boolean available = Boolean.parseBoolean(availableValue);
            if (available && !borrowedBy.isEmpty() || !available && borrowedBy.isEmpty()) {
                throw new IOException("Invalid borrowing data on line " + (i + 1) + " of " + dataFile);
            }

            Book book = new Book(id, title, author);
            if (!available)
                book.borrow(borrowedBy);
            loadedBooks.add(book);
        }
        books.addAll(loadedBooks);
    }

    private void saveBooks() throws IOException {
        List<String> lines = new ArrayList<String>();
        for (Book book : books) {
            lines.add(escape(book.getId()) + "\t"
                    + escape(book.getTitle()) + "\t"
                    + escape(book.getAuthor()) + "\t"
                    + book.isAvailable() + "\t"
                    + escape(book.getBorrowedBy()));
        }
        Files.write(dataFile, lines, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    private String escape(String value) {
        return value.replace("\\", "\\\\")
                .replace("\t", "\\t")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    private String unescape(String value, int lineIndex) throws IOException {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char current = value.charAt(i);
            if (current != '\\') {
                result.append(current);
                continue;
            }
            if (++i == value.length()) {
                throw new IOException("Invalid escape on line " + (lineIndex + 1) + " of " + dataFile);
            }
            switch (value.charAt(i)) {
                case '\\':
                    result.append('\\');
                    break;
                case 't':
                    result.append('\t');
                    break;
                case 'n':
                    result.append('\n');
                    break;
                case 'r':
                    result.append('\r');
                    break;
                default:
                    throw new IOException("Invalid escape on line " + (lineIndex + 1) + " of " + dataFile);
            }
        }
        return result.toString();
    }

}
