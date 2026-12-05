import java.util.List;

public interface TeacherRepository {
    Teacher getById(int id);

    List<Teacher> getAll();

    List<ShortTeacher> get_k_n_short_list(int k, int n);

    int add(Teacher teacher);

    boolean replaceById(int id, Teacher teacher);

    boolean deleteById(int id);

    int get_count();
}
