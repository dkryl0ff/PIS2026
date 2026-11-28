import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Teacher_rep_json extends Teacher_rep_file {

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    @SuppressWarnings("this-escape")
    public Teacher_rep_json(Path file) throws IOException {
        super(file);
        readAll();
    }

    @Override
    protected List<Teacher> readTeachers(Reader reader) {
        List<Teacher> teachers = new ArrayList<>();
        JsonArray array = JsonParser.parseReader(reader).getAsJsonArray();
        for (JsonElement element : array) {
            teachers.add(new Teacher(element.getAsJsonObject()));
        }
        return teachers;
    }

    @Override
    protected String serializeTeachers(List<Teacher> teachers) {
        JsonArray array = new JsonArray();
        for (Teacher teacher : teachers) {
            array.add(teacher.toJson());
        }
        return gson.toJson(array);
    }
}
