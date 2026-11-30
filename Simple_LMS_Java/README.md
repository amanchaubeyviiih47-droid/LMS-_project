# Simple LMS — JavaFX

- `src/lms/`: JavaFX desktop application and LMS domain classes.

On Windows, run `run.bat` to open the JavaFX desktop application.

## JavaFX desktop application
Requires JDK 25+ and Maven:
```bash
mvn clean javafx:run
```
JavaFX supports login, searching books by title, author, or ID, librarian add-book, and student borrow/return. It uses the existing LMS domain classes.

Book records and borrowing status are stored in the project-root `books.txt` file and persist between runs. Student accounts are loaded from `students.txt`; students sign in with their ID, username, and password. Librarian credentials remain configured in the source code.

Sample student logins:
- ID `S001`, username `student`, password `Aman1000@`
- ID `S002`, username `alex`, password `Student2000@`

`students.txt` uses tab-separated student ID, name, username, and password fields. This demo stores passwords in plain text; do not use real credentials.
