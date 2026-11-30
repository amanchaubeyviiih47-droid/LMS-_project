package lms;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Loads preconfigured student accounts and authenticates them by ID and credentials. */
public class StudentRegistry {
    private final List<Student> students = new ArrayList<Student>();

    public StudentRegistry() throws IOException {
        this(Paths.get("students.txt"));
    }

    StudentRegistry(Path dataFile) throws IOException {
        loadStudents(dataFile);
    }

    public Student authenticate(String id, String username, String password) {
        for (Student student : students) {
            if (student.getId().equalsIgnoreCase(id) && student.login(username, password))
                return student;
        }
        return null;
    }

    private void loadStudents(Path dataFile) throws IOException {
        if (!Files.exists(dataFile))
            throw new IOException("Student account file not found: " + dataFile);

        Set<String> ids = new HashSet<String>();
        Set<String> usernames = new HashSet<String>();
        List<String> lines = Files.readAllLines(dataFile, StandardCharsets.UTF_8);
        for (int i = 0; i < lines.size(); i++) {
            String[] fields = lines.get(i).split("\t", -1);
            if (fields.length != 4 || fields[0].trim().isEmpty() || fields[1].trim().isEmpty()
                    || fields[2].trim().isEmpty() || fields[3].isEmpty()) {
                throw new IOException("Invalid student data on line " + (i + 1) + " of " + dataFile);
            }

            String normalizedId = fields[0].trim().toLowerCase(Locale.ROOT);
            String normalizedUsername = fields[2].trim().toLowerCase(Locale.ROOT);
            if (!ids.add(normalizedId) || !usernames.add(normalizedUsername)) {
                throw new IOException("Duplicate student ID or username on line " + (i + 1) + " of " + dataFile);
            }
            students.add(new Student(fields[0].trim(), fields[1].trim(),
                    fields[2].trim(), fields[3]));
        }
    }
}
