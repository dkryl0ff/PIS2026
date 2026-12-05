import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

public interface TeacherSerializer {
    List<Teacher> readAll() throws IOException;

    void writeAll(List<Teacher> teachers) throws IOException;

    static void writeText(Path file, String text) throws IOException {
        Path temporaryFile = Files.createTempFile(file.getParent(), "teachers-", ".tmp");
        try {
            Files.writeString(temporaryFile, text);
            Files.move(
                    temporaryFile,
                    file,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }
}
