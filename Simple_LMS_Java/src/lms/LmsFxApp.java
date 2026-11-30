package lms;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Insets;
import javafx.stage.Stage;
import java.io.IOException;

/** JavaFX desktop UI for login, book search, and role-based library actions. */
public class LmsFxApp extends Application {
    // Load and persist the catalog through books.txt.
    private Library library;
    private StudentRegistry studentRegistry;
    // The TableView observes this list and updates when rows change.
    private final javafx.collections.ObservableList<Book> rows = FXCollections.observableArrayList();
    // Used to identify the selected book for borrow and return actions.
    private TableView<Book> table;
    // Retain the signed-in student so borrowing is associated with their ID.
    private Student student;
    // Controls which dashboard actions are enabled for the current role.
    private boolean librarian;

    @Override
    public void start(Stage stage) {
        try {
            library = new Library();
            studentRegistry = new StudentRegistry();
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, "Could not load library or student data: " + e.getMessage())
                    .showAndWait();
            return;
        }
        stage.setTitle("Library Management System - LMS");
        stage.setScene(new Scene(login(stage), 700, 450));
        stage.show();
    }

    private Pane login(Stage stage) {
        Label heading = new Label("LIBRARY MANAGEMENT SYSTEM");
        heading.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        ComboBox<String> role = new ComboBox<>(FXCollections.observableArrayList("Student", "Librarian"));
        role.setValue("Student");
        TextField studentId = new TextField();
        studentId.setPromptText("Student ID");
        TextField username = new TextField();
        username.setPromptText("Username");
        PasswordField password = new PasswordField();
        password.setPromptText("Password");
        role.valueProperty().addListener((observable, oldValue, newValue) -> {
            boolean studentRole = "Student".equals(newValue);
            studentId.setVisible(studentRole);
            studentId.setManaged(studentRole);
        });
        Label message = new Label();
        Button signIn = new Button("Login");
        signIn.setOnAction(e -> {
            // Select the account type from the role chosen in the login form.
            librarian = "Librarian".equals(role.getValue());
            User user;
            if (librarian) {
                student = null;
                user = new Librarian("Library Admin", "admin", "Librarian1000");
            } else {
                student = studentRegistry.authenticate(studentId.getText().trim(),
                        username.getText().trim(), password.getText());
                if (student == null) {
                    message.setText("Incorrect student ID, username, or password.");
                    return;
                }
                user = student;
            }
            if (librarian && !user.login(username.getText().trim(), password.getText())) {
                message.setText("Incorrect username or password.");
                return;
            }
            stage.setScene(new Scene(dashboard(user.getName(), stage), 900, 600));
        });
        VBox box = new VBox(14, heading, role, studentId, username, password, signIn, message);
        box.setPadding(new Insets(35));
        box.setMaxWidth(430);
        StackPane root = new StackPane(box);
        root.setPadding(new Insets(25));
        return root;
    }

    private Pane dashboard(String name, Stage stage) {
        Label heading = new Label("Welcome, " + name);
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        table = new TableView<>();
        // Each table column reads its displayed value from a Book.
        TableColumn<Book, String> id = new TableColumn<>("Book ID");
        id.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));
        TableColumn<Book, String> title = new TableColumn<>("Title");
        title.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));
        TableColumn<Book, String> author = new TableColumn<>("Author");
        author.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAuthor()));
        TableColumn<Book, String> status = new TableColumn<>("Status");
        status.setCellValueFactory(
                c -> new SimpleStringProperty(c.getValue().isAvailable() ? "Available" : "Borrowed"));
        table.getColumns().addAll(id, title, author, status);
        table.setItems(rows);
        TextField search = new TextField();
        search.setPromptText("Search by title, author, or book ID");
        // Update the visible rows immediately as the search query changes.
        search.textProperty().addListener((observable, oldValue, newValue) -> refresh(newValue));
        TextField bookTitle = new TextField();
        bookTitle.setPromptText("Book title");
        TextField bookAuthor = new TextField();
        bookAuthor.setPromptText("Author");
        TextField bookId = new TextField();
        bookId.setPromptText("Book ID if no row selected");
        Label message = new Label();
        Button add = new Button("Add book");
        // Only a librarian can add books.
        add.setDisable(!librarian);
        add.setOnAction(e -> {
            if (bookTitle.getText().trim().isEmpty() || bookAuthor.getText().trim().isEmpty()) {
                message.setText("Enter title and author.");
                return;
            }
            try {
                library.addBook(new Book(library.nextBookId(), bookTitle.getText().trim(), bookAuthor.getText().trim()));
            } catch (IOException ioException) {
                message.setText("Could not save library data: " + ioException.getMessage());
                return;
            }
            bookTitle.clear();
            bookAuthor.clear();
            refresh(search.getText());
            message.setText("Book added.");
        });
        Button borrow = new Button("Borrow");
        borrow.setDisable(librarian);
        borrow.setOnAction(e -> {
            // Prefer the selected table row; otherwise use the manually entered ID.
            Book b = table.getSelectionModel().getSelectedItem();
            String key = b == null ? bookId.getText().trim() : b.getId();
            if (key.isEmpty()) {
                message.setText("Select a book or enter its ID.");
                return;
            }
            try {
                boolean ok = library.borrowBook(key, student);
                refresh(search.getText());
                message.setText(ok ? "Book borrowed." : "Could not borrow this book.");
            } catch (IOException ioException) {
                refresh(search.getText());
                message.setText("Could not save library data: " + ioException.getMessage());
            }
        });
        Button giveBack = new Button("Return");
        giveBack.setDisable(librarian);
        giveBack.setOnAction(e -> {
            Book b = table.getSelectionModel().getSelectedItem();
            String key = b == null ? bookId.getText().trim() : b.getId();
            if (key.isEmpty()) {
                message.setText("Select a book or enter its ID.");
                return;
            }
            try {
                boolean ok = library.returnBook(key, student);
                refresh(search.getText());
                message.setText(ok ? "Book returned." : "Could not return this book.");
            } catch (IOException ioException) {
                refresh(search.getText());
                message.setText("Could not save library data: " + ioException.getMessage());
            }
        });
        Button logout = new Button("Logout");
        // Return to the login form so another session can authenticate.
        logout.setOnAction(e -> stage.setScene(new Scene(login(stage), 700, 450)));
        VBox root = new VBox(12, heading, search, table, new HBox(8, bookTitle, bookAuthor, add),
                new HBox(8, bookId, borrow, giveBack, logout), message);
        root.setPadding(new Insets(18));
        refresh(search.getText());
        return root;
    }

    private void refresh(String query) {
        rows.setAll(library.searchBooks(query));
    }

}
