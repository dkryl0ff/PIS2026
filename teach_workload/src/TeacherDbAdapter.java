import java.sql.SQLException;
import java.util.List;

public class TeacherDbAdapter implements TeacherRepository {
    private final Teacher_rep_DB repository;

    public TeacherDbAdapter(Teacher_rep_DB repository) {
        this.repository = repository;
    }

    @Override
    public Teacher getById(int id) {
        return execute(() -> repository.getById(id));
    }

    @Override
    public List<ShortTeacher> get_k_n_short_list(int k, int n) {
        return execute(() -> repository.get_k_n_short_list(k, n));
    }

    @Override
    public List<ShortTeacher> get_k_n_short_list(
            int k, int n, int minExperienceYears, String sortBy) {
        return execute(() -> repository.get_k_n_short_list(k, n, minExperienceYears, sortBy));
    }

    @Override
    public int add(Teacher teacher) {
        return execute(() -> repository.add(teacher));
    }

    @Override
    public boolean replaceById(int id, Teacher teacher) {
        return execute(() -> repository.replaceById(id, teacher));
    }

    @Override
    public boolean deleteById(int id) {
        return execute(() -> repository.deleteById(id));
    }

    @Override
    public int get_count() {
        return execute(repository::get_count);
    }

    @Override
    public int get_count(int minExperienceYears, String sortBy) {
        return execute(() -> repository.get_count(minExperienceYears, sortBy));
    }

    private static <T> T execute(DatabaseOperation<T> operation) {
        try {
            return operation.run();
        } catch (SQLException exception) {
            throw new IllegalStateException("Ошибка при работе с PostgreSQL", exception);
        }
    }

    @FunctionalInterface
    private interface DatabaseOperation<T> {
        T run() throws SQLException;
    }
}
