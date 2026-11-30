# Simple Library Management System (LMS)

This project provides a JavaFX desktop interface for managing library books.

## Requirements
- JDK 25 or newer
- Maven

## Run

On Windows, run `run.bat`. You can also start the application from the project directory with:

```bash
mvn javafx:run
```

Book records and borrowing status are loaded from and saved to the project-root `books.txt` file. Student accounts are loaded from the project-root `students.txt` file; students sign in with their ID, username, and password. The sample accounts are `S001` / `student` / `Aman1000@` and `S002` / `alex` / `Student2000@`. Librarian credentials are `admin` / `Librarian1000`.

`students.txt` uses tab-separated student ID, name, username, and password fields. Passwords are plain text for this learning demo; do not use real credentials.

## OOP concepts

- **Encapsulation:** private fields in `Book` and `User`, accessed through methods.
- **Inheritance:** `Student` and `Librarian` extend `User`.
- **Constructors:** initialize books and users.

## Important limitations

- This is a learning/demo project; authentication is not secure.
- The catalog file uses tab-separated fields: book ID, title, author, availability, and borrower ID. Escape sequences preserve tabs and newlines in text.
- A book can only be returned by the student ID recorded as its borrower.
