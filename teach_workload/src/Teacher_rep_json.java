import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.text.Collator;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class Teacher_rep_json {

    private final Path file;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final Mapper mapper = new Mapper();
    private List<Teacher> teachers = new ArrayList<>();
    private int lastId;

    public Teacher_rep_json(Path file) throws IOException {
        this.file = file.toAbsolutePath();
        readAll();
    }

    public void readAll() throws IOException {
        List<Teacher> loadedTeachers = new ArrayList<>();
        Set<Integer> ids = new HashSet<>();
        int maxId = 0;

        if (!Files.notExists(file)) {
            try (Reader reader = Files.newBufferedReader(file)) {
                JsonArray array = JsonParser.parseReader(reader).getAsJsonArray();
                for (JsonElement element : array) {
                    Teacher teacher = new Teacher(element.getAsJsonObject());
                    int id = teacher.getId();
                    if (id <= 0 || !ids.add(id)) {
                        throw new IllegalArgumentException("Некорректный или повторяющийся ID: " + id);
                    }
                    loadedTeachers.add(teacher);
                    maxId = Math.max(maxId, id);
                }
            }
        }

        teachers = loadedTeachers;
        lastId = Math.max(lastId, maxId);
    }

    public void writeAll() throws IOException {
        JsonArray array = new JsonArray();
        for (Teacher teacher : teachers) {
            array.add(teacher.toJson());
        }

        Path temporaryFile = Files.createTempFile(file.getParent(), "teachers-", ".tmp");
        try {
            Files.writeString(temporaryFile, gson.toJson(array));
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
