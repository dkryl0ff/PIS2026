import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

public class TeacherRepositoryDecorator implements TeacherRepository {
    private final TeacherRepository repository;
    private final Mapper mapper = new Mapper();
    private Predicate<Teacher> filter;
    private Comparator<Teacher> comparator;

    public TeacherRepositoryDecorator(TeacherRepository repository) {
        this(repository, null, null);
    }

    public TeacherRepositoryDecorator(
            TeacherRepository repository,
            Predicate<Teacher> filter,
            Comparator<Teacher> comparator) {
        this.repository = repository;
        this.filter = filter;
        this.comparator = comparator;
    }

    public void setFilter(Predicate<Teacher> filter) {
        this.filter = filter;
    }

    public void setComparator(Comparator<Teacher> comparator) {
        this.comparator = comparator;
    }

    @Override
    public Teacher getById(int id) {
        return repository.getById(id);
    }

    @Override
    public List<Teacher> getAll() {
        return repository.getAll();
    }

    @Override
    public List<ShortTeacher> get_k_n_short_list(int k, int n) {
        return get_k_n_short_list(k, n, filter, comparator);
    }

    public List<ShortTeacher> get_k_n_short_list(
            int k, int n, Predicate<Teacher> filter, Comparator<Teacher> comparator) {
        if (k < 1 || n < 1) {
            throw new IllegalArgumentException(
                    "Номер страницы и её размер должны быть положительными");
        }
        if (filter == null && comparator == null) {
            return repository.get_k_n_short_list(k, n);
        }

        Stream<Teacher> teachers = filteredTeachers(filter);
        if (comparator != null) {
            teachers = teachers.sorted(comparator);
        }
        long offset = (long) (k - 1) * n;
        return teachers.skip(offset).limit(n).map(mapper::toShortTeacher).toList();
    }

    @Override
    public int add(Teacher teacher) {
        return repository.add(teacher);
    }

    @Override
    public boolean replaceById(int id, Teacher teacher) {
        return repository.replaceById(id, teacher);
    }

    @Override
    public boolean deleteById(int id) {
        return repository.deleteById(id);
    }

    @Override
    public int get_count() {
        return get_count(filter);
    }

    public int get_count(Predicate<Teacher> filter) {
        if (filter == null) {
            return repository.get_count();
        }
        return (int) filteredTeachers(filter).count();
    }

    private Stream<Teacher> filteredTeachers(Predicate<Teacher> filter) {
        Stream<Teacher> teachers = repository.getAll().stream();
        return filter == null ? teachers : teachers.filter(filter);
    }
}
