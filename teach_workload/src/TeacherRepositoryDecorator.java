import java.util.List;

public class TeacherRepositoryDecorator implements TeacherRepository {
    private final TeacherRepository repository;
    private final int minExperienceYears;
    private final String sortBy;

    public TeacherRepositoryDecorator(
            TeacherRepository repository, int minExperienceYears, String sortBy) {
        TeacherRepository.validateSelection(minExperienceYears, sortBy);
        this.repository = repository;
        this.minExperienceYears = minExperienceYears;
        this.sortBy = sortBy;
    }

    @Override
    public Teacher getById(int id) {
        return repository.getById(id);
    }

    @Override
    public List<ShortTeacher> get_k_n_short_list(int k, int n) {
        return repository.get_k_n_short_list(k, n, minExperienceYears, sortBy);
    }

    @Override
    public List<ShortTeacher> get_k_n_short_list(
            int k, int n, int minExperienceYears, String sortBy) {
        return repository.get_k_n_short_list(k, n, minExperienceYears, sortBy);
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
        return repository.get_count(minExperienceYears, sortBy);
    }

    @Override
    public int get_count(int minExperienceYears, String sortBy) {
        return repository.get_count(minExperienceYears, sortBy);
    }
}
