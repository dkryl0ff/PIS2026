import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import org.snakeyaml.engine.v2.api.Dump;
import org.snakeyaml.engine.v2.api.DumpSettings;
import org.snakeyaml.engine.v2.api.Load;
import org.snakeyaml.engine.v2.api.LoadSettings;
import org.snakeyaml.engine.v2.common.FlowStyle;
import org.snakeyaml.engine.v2.schema.JsonSchema;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TeacherYamlSerializer implements TeacherSerializer {

    private static final LoadSettings LOAD_SETTINGS =
            LoadSettings.builder().setSchema(new JsonSchema()).build();
    private static final DumpSettings DUMP_SETTINGS =
            DumpSettings.builder().setDefaultFlowStyle(FlowStyle.BLOCK).build();

    private final Path file;

    public TeacherYamlSerializer(Path file) {
        this.file = file.toAbsolutePath();
    }

    @Override
    public List<Teacher> readAll() throws IOException {
        List<Teacher> teachers = new ArrayList<>();
        if (Files.notExists(file)) {
            return teachers;
        }
        Object data;
        try (Reader reader = Files.newBufferedReader(file)) {
            data = new Load(LOAD_SETTINGS).loadFromReader(reader);
        }
        if (data == null) {
            return teachers;
        }
        if (!(data instanceof List<?> records)) {
            throw new IllegalArgumentException("Ожидался список преподавателей");
        }
        for (Object record : records) {
            teachers.add(readTeacher(record));
        }
        return teachers;
    }

    private Teacher readTeacher(Object record) {
        if (!(record instanceof Map<?, ?> fields)) {
            throw new IllegalArgumentException("Ожидалась запись с полями преподавателя");
        }

        JsonObject json = new JsonObject();
        for (Map.Entry<?, ?> field : fields.entrySet()) {
            if (!(field.getKey() instanceof String name)) {
                throw new IllegalArgumentException("Ожидалось строковое имя поля");
            }
            Object value = field.getValue();
            if (value instanceof Map<?, ?> || value instanceof List<?>) {
                throw new IllegalArgumentException("Ожидалось простое значение поля: " + name);
            }
            json.addProperty(name, value == null ? "" : value.toString());
        }
        return new Teacher(json);
    }

    @Override
    public void writeAll(List<Teacher> teachers) throws IOException {
        List<Map<String, Object>> records = new ArrayList<>();
        for (Teacher teacher : teachers) {
            Map<String, Object> fields = new LinkedHashMap<>();
            for (Map.Entry<String, JsonElement> field : teacher.toJson().entrySet()) {
                JsonElement value = field.getValue();
                if (value.getAsJsonPrimitive().isNumber()) {
                    fields.put(field.getKey(), value.getAsInt());
                } else {
                    fields.put(field.getKey(), value.getAsString());
                }
            }
            records.add(fields);
        }
        TeacherSerializer.writeText(file, new Dump(DUMP_SETTINGS).dumpToString(records));
    }
}
