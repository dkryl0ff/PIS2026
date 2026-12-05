import java.io.IOException;
import java.io.UncheckedIOException;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

public class Teacher_rep_file implements TeacherRepository {

    private final TeacherSerializer serializer;
    private final Mapper mapper = new Mapper();
    private List<Teacher> teachers = new ArrayList<>();
    private int lastId;

    public Teacher_rep_file(TeacherSerializer serializer) throws IOException {
        this.serializer = Objects.requireNonNull(serializer);
        readAll();
    }

    public final void readAll() throws IOException {
        List<Teacher> loadedTeachers = new ArrayList<>(serializer.readAll());

        Set<Integer> ids = new HashSet<>();
        int maxId = lastId;
        for (Teacher teacher : loadedTeachers) {
            int id = teacher.getId();
            if (id <= 0 || !ids.add(id)) {
                throw new IllegalArgumentException("Некорректный или повторяющийся ID: " + id);
            }
            maxId = Math.max(maxId, id);
        }

        teachers = loadedTeachers;
        lastId = maxId;
    }

    public final void writeAll() throws IOException {
        serializer.writeAll(teachers);
    }

    private void save(List<Teacher> updated) {
        try {
            serializer.writeAll(updated);
        } catch (IOException exception) {
            throw new UncheckedIOException("Не удалось сохранить преподавателей", exception);
        }
        teachers = updated;
    }

    @Override
    public Teacher getById(int id) {
        int index = findIndex(id);
        return index == -1 ? null : teachers.get(index);
    }

    @Override
    public List<ShortTeacher> get_k_n_short_list(int k, int n) {
        if (k < 1 || n < 1) {
            throw new IllegalArgumentException(
                    "Номер страницы и её размер должны быть положительными");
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
        teachers.sort(Comparator.comparing(Teacher::getLastName, russianCollator()));
    }

    private static Collator russianCollator() {
        return Collator.getInstance(Locale.forLanguageTag("ru"));
    }

    @Override
    public int add(Teacher teacher) {
        int id = Math.incrementExact(lastId);
        List<Teacher> updated = new ArrayList<>(teachers);
        updated.add(new Teacher(id, teacher));
        save(updated);
        lastId = id;
        return id;
    }

    @Override
    public boolean replaceById(int id, Teacher teacher) {
        int index = findIndex(id);
        if (index == -1) {
            return false;
        }
        List<Teacher> updated = new ArrayList<>(teachers);
        updated.set(index, new Teacher(id, teacher));
        save(updated);
        return true;
    }

    @Override
    public boolean deleteById(int id) {
        int index = findIndex(id);
        if (index == -1) {
            return false;
        }
        List<Teacher> updated = new ArrayList<>(teachers);
        updated.remove(index);
        save(updated);
        return true;
    }

    @Override
    public int get_count() {
        return teachers.size();
    }

    @Override
    public List<Teacher> getAll() {
        return List.copyOf(teachers);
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
