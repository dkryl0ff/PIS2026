import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public abstract class Teacher_rep_file implements TeacherRepository {

    private final Path file;
    private final Mapper mapper = new Mapper();
    private List<Teacher> teachers = new ArrayList<>();
    private int lastId;

    protected Teacher_rep_file(Path file) {
        this.file = file.toAbsolutePath();
    }

    public final void readAll() throws IOException {
        List<Teacher> loadedTeachers = new ArrayList<>();
        if (!Files.notExists(file)) {
            try (Reader reader = Files.newBufferedReader(file)) {
                loadedTeachers = readTeachers(reader);
            }
        }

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
        String content = serializeTeachers(teachers);
        Path temporaryFile = Files.createTempFile(file.getParent(), "teachers-", ".tmp");
        try {
            Files.writeString(temporaryFile, content);
            Files.move(
                    temporaryFile,
                    file,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }

    protected abstract List<Teacher> readTeachers(Reader reader);

    protected abstract String serializeTeachers(List<Teacher> teachers);

    @Override
    public Teacher getById(int id) {
        int index = findIndex(id);
        return index == -1 ? null : teachers.get(index);
    }

    @Override
    public List<ShortTeacher> get_k_n_short_list(int k, int n) {
        return toShortPage(teachers, k, n);
    }

    @Override
    public List<ShortTeacher> get_k_n_short_list(
            int k, int n, int minExperienceYears, String sortBy) {
        TeacherRepository.validateSelection(minExperienceYears, sortBy);
        List<Teacher> selected = new ArrayList<>();
        for (Teacher teacher : teachers) {
            if (teacher.getExperienceYears() >= minExperienceYears) {
                selected.add(teacher);
            }
        }

        Comparator<Teacher> order =
                switch (sortBy) {
                    case SORT_BY_ID -> Comparator.comparingInt(Teacher::getId);
                    case SORT_BY_LAST_NAME ->
                            Comparator.comparing(Teacher::getLastName, russianCollator())
                                    .thenComparingInt(Teacher::getId);
                    case SORT_BY_EXPERIENCE_DESC ->
                            Comparator.comparingInt(Teacher::getExperienceYears)
                                    .reversed()
                                    .thenComparingInt(Teacher::getId);
                    default ->
                            throw new IllegalArgumentException(
                                    "Неизвестный способ сортировки: " + sortBy);
                };
        selected.sort(order);
        return toShortPage(selected, k, n);
    }

    private List<ShortTeacher> toShortPage(List<Teacher> source, int k, int n) {
        if (k < 1 || n < 1) {
            throw new IllegalArgumentException(
                    "Номер страницы и её размер должны быть положительными");
        }

        List<ShortTeacher> result = new ArrayList<>();
        long start = (long) (k - 1) * n;
        if (start >= source.size()) {
            return result;
        }

        int end = (int) Math.min(start + n, source.size());
        for (int i = (int) start; i < end; i++) {
            result.add(mapper.toShortTeacher(source.get(i)));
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
        teachers.add(new Teacher(id, teacher));
        lastId = id;
        return id;
    }

    @Override
    public boolean replaceById(int id, Teacher teacher) {
        int index = findIndex(id);
        if (index == -1) {
            return false;
        }
        teachers.set(index, new Teacher(id, teacher));
        return true;
    }

    @Override
    public boolean deleteById(int id) {
        int index = findIndex(id);
        if (index == -1) {
            return false;
        }
        teachers.remove(index);
        return true;
    }

    @Override
    public int get_count() {
        return teachers.size();
    }

    @Override
    public int get_count(int minExperienceYears, String sortBy) {
        TeacherRepository.validateSelection(minExperienceYears, sortBy);
        int count = 0;
        for (Teacher teacher : teachers) {
            if (teacher.getExperienceYears() >= minExperienceYears) {
                count++;
            }
        }
        return count;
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
