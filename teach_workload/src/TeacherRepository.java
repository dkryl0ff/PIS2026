import java.util.List;

public interface TeacherRepository {
    String SORT_BY_ID = "id";
    String SORT_BY_LAST_NAME = "last_name";
    String SORT_BY_EXPERIENCE_DESC = "experience_desc";

    Teacher getById(int id);

    List<ShortTeacher> get_k_n_short_list(int k, int n);

    List<ShortTeacher> get_k_n_short_list(int k, int n, int minExperienceYears, String sortBy);

    int add(Teacher teacher);

    boolean replaceById(int id, Teacher teacher);

    boolean deleteById(int id);

    int get_count();

    int get_count(int minExperienceYears, String sortBy);

    static void validateSelection(int minExperienceYears, String sortBy) {
        if (minExperienceYears < 0) {
            throw new IllegalArgumentException("Минимальный стаж не может быть отрицательным");
        }
        if (!SORT_BY_ID.equals(sortBy)
                && !SORT_BY_LAST_NAME.equals(sortBy)
                && !SORT_BY_EXPERIENCE_DESC.equals(sortBy)) {
            throw new IllegalArgumentException("Неизвестный способ сортировки: " + sortBy);
        }
    }
}
