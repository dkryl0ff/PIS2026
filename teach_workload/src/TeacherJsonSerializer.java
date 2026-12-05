import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class TeacherJsonSerializer implements TeacherSerializer {

    private final Path file;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public TeacherJsonSerializer(Path file) {
        this.file = file.toAbsolutePath();
    }

    @Override
    public List<Teacher> readAll() throws IOException {
        List<Teacher> teachers = new ArrayList<>();
        if (Files.notExists(file) || Files.size(file) == 0) {
            return teachers;
        }
        try (Reader reader = Files.newBufferedReader(file)) {
            JsonArray array = JsonParser.parseReader(reader).getAsJsonArray();
            for (JsonElement element : array) {
                teachers.add(new Teacher(element.getAsJsonObject()));
            }
        }
        return teachers;
    }

    @Override
    public void writeAll(List<Teacher> teachers) throws IOException {
        JsonArray array = new JsonArray();
        for (Teacher teacher : teachers) {
            array.add(teacher.toJson());
        }
        TeacherSerializer.writeText(file, gson.toJson(array));
    }
}
