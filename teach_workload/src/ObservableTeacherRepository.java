import java.util.ArrayList;
import java.util.List;

public class ObservableTeacherRepository implements TeacherRepository {
    private final TeacherRepository repository;
    private final List<TeacherObserver> observers = new ArrayList<>();

    public ObservableTeacherRepository(TeacherRepository repository) {
        this.repository = repository;
    }

    public void addObserver(TeacherObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(TeacherObserver observer) {
        observers.remove(observer);
    }

    @Override
    public Teacher getById(int id) {
        Teacher teacher = repository.getById(id);
        for (TeacherObserver observer : List.copyOf(observers)) {
            observer.onTeacherLoaded(teacher);
        }
        return teacher;
    }

    @Override
    public List<Teacher> getAll() {
        return repository.getAll();
    }

    @Override
    public List<ShortTeacher> get_k_n_short_list(int k, int n) {
        return repository.get_k_n_short_list(k, n);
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
        return repository.get_count();
    }
}
