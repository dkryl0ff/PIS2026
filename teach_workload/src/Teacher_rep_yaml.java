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
import java.nio.file.StandardCopyOption;
import java.text.Collator;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class Teacher_rep_yaml {

    
    private static final LoadSettings LOAD_SETTINGS = LoadSettings.builder()
            .setSchema(new JsonSchema())
            .build();
    private static final DumpSettings DUMP_SETTINGS = DumpSettings.builder()
            .setDefaultFlowStyle(FlowStyle.BLOCK)
            .build();

    private final Path file;
    private final Mapper mapper = new Mapper();
    private List<Teacher> teachers = new ArrayList<>();
    private int lastId;

    public Teacher_rep_yaml(Path file) throws IOException {
        this.file = file.toAbsolutePath();
        readAll();
    }

    public void readAll() throws IOException {
        List<Teacher> loadedTeachers = new ArrayList<>();
        Set<Integer> ids = new HashSet<>();
        int maxId = 0;

        if (!Files.notExists(file)) {
            try (Reader reader = Files.newBufferedReader(file)) {
                Object data = new Load(LOAD_SETTINGS).loadFromReader(reader);
                if (data != null) {
                    if (!(data instanceof List<?> records)) {
                        throw new IllegalArgumentException("Ожидался список преподавателей");
                    }
                    for (Object record : records) {
                        Teacher teacher = readTeacher(record);
                        int id = teacher.getId();
                        if (id <= 0 || !ids.add(id)) {
                            throw new IllegalArgumentException("Некорректный или повторяющийся ID: " + id);
                        }
                        loadedTeachers.add(teacher);
                        maxId = Math.max(maxId, id);
                    }
                }
            }
        }

        teachers = loadedTeachers;
        lastId = Math.max(lastId, maxId);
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

    public void writeAll() throws IOException {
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

        Path temporaryFile = Files.createTempFile(file.getParent(), "teachers-", ".tmp");
        try {
            Files.writeString(temporaryFile, new Dump(DUMP_SETTINGS).dumpToString(records));
            Files.move(temporaryFile, file, StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }


    public Teacher getById(int id) {
        int index = findIndex(id);
        return index == -1 ? null : teachers.get(index);
    }

    public List<ShortTeacher> get_k_n_short_list(int k, int n) {
        if (k < 1 || n < 1) {
            throw new IllegalArgumentException("Номер страницы и её размер должны быть положительными");
        }

        List<ShortTeacher> result = new ArrayList<>();
        long start = (long) (k - 1) * n;
        if (start >= teachers.size()) {
            return result;
        }

        int end = (int) Math.min(start + n, teachers.size());
        for (int i = (int) start; i < end; i++) {
            result.add(mapper.toShortTeacher(teachers.get(i)));
        }
        return result;
    }

    public void sortByLastName() {
        Collator collator = Collator.getInstance(Locale.forLanguageTag("ru"));
        teachers.sort((first, second) -> collator.compare(first.getLastName(), second.getLastName()));
    }

    public int add(Teacher teacher) {
        int id = Math.incrementExact(lastId);
        teachers.add(new Teacher(id, teacher));
        lastId = id;
        return id;
    }

    public boolean replaceById(int id, Teacher teacher) {
        int index = findIndex(id);
        if (index == -1) {
            return false;
        }
        teachers.set(index, new Teacher(id, teacher));
        return true;
    }

    public boolean deleteById(int id) {
        int index = findIndex(id);
        if (index == -1) {
            return false;
        }
        teachers.remove(index);
        return true;
    }

    public int get_count() {
        return teachers.size();
    }

    private int findIndex(int id) {
        for (int i = 0; i < teachers.size(); i++) {
            if (teachers.get(i).getId() == id) {
                return i;
            }
        }
        return -1;
    }
}
