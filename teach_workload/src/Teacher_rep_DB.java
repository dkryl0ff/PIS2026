import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Teacher_rep_DB {

    private final String url;
    private final String user;
    private final String password;
    private final PostgresDatabase database = PostgresDatabase.getInstance();
    private final Mapper mapper = new Mapper();

    public Teacher_rep_DB(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public Teacher getById(int id) throws SQLException {
        String sql = "SELECT * FROM teacher WHERE id = ?";
        try (ResultSet rows = database.query(url, user, password, sql, id)) {
            return rows.next() ? readTeacher(rows) : null;
        }
    }

    public List<ShortTeacher> get_k_n_short_list(int k, int n) throws SQLException {
        return get_k_n_short_list(k, n, 0, TeacherRepository.SORT_BY_ID);
    }

    public List<ShortTeacher> get_k_n_short_list(
            int k, int n, int minExperienceYears, String sortBy) throws SQLException {
        if (k < 1 || n < 1) {
            throw new IllegalArgumentException(
                    "Номер страницы и её размер должны быть положительными");
        }
        TeacherRepository.validateSelection(minExperienceYears, sortBy);

        String orderBy =
                switch (sortBy) {
                    case TeacherRepository.SORT_BY_ID -> "id";
                    case TeacherRepository.SORT_BY_LAST_NAME -> "last_name, id";
                    case TeacherRepository.SORT_BY_EXPERIENCE_DESC -> "experience_years DESC, id";
                    default ->
                            throw new IllegalArgumentException(
                                    "Неизвестный способ сортировки: " + sortBy);
                };
        String sql =
                "SELECT * FROM teacher WHERE experience_years >= ? ORDER BY "
                        + orderBy
                        + " LIMIT ? OFFSET ?";
        long offset = (long) (k - 1) * n;
        List<ShortTeacher> teachers = new ArrayList<>();
        try (ResultSet rows =
                database.query(url, user, password, sql, minExperienceYears, n, offset)) {
            while (rows.next()) {
                teachers.add(mapper.toShortTeacher(readTeacher(rows)));
            }
        }
        return teachers;
    }

    public int add(Teacher teacher) throws SQLException {
        String sql =
                """
                INSERT INTO teacher (
                    last_name, first_name, patronymic, birth_date, academic_degree,
                    administrative_position, experience_years, phone, email
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;
        try (ResultSet rows = database.query(url, user, password, sql, teacherValues(teacher))) {
            if (rows.next()) {
                return rows.getInt("id");
            }
            throw new SQLException("База данных не вернула ID преподавателя");
        }
    }

    public boolean replaceById(int id, Teacher teacher) throws SQLException {
        String sql =
                """
                UPDATE teacher
                SET last_name = ?, first_name = ?, patronymic = ?, birth_date = ?,
                    academic_degree = ?, administrative_position = ?, experience_years = ?,
                    phone = ?, email = ?
                WHERE id = ?
                """;
        Object[] fields = teacherValues(teacher);
        Object[] values = Arrays.copyOf(fields, fields.length + 1);
        values[fields.length] = id;
        return database.update(url, user, password, sql, values) > 0;
    }

    public boolean deleteById(int id) throws SQLException {
        String sql = "DELETE FROM teacher WHERE id = ?";
        return database.update(url, user, password, sql, id) > 0;
    }

    public int get_count() throws SQLException {
        return get_count(0, TeacherRepository.SORT_BY_ID);
    }

    public int get_count(int minExperienceYears, String sortBy) throws SQLException {
        TeacherRepository.validateSelection(minExperienceYears, sortBy);
        String sql = "SELECT COUNT(*) FROM teacher WHERE experience_years >= ?";
        try (ResultSet rows = database.query(url, user, password, sql, minExperienceYears)) {
            rows.next();
            return rows.getInt(1);
        }
    }

    private Teacher readTeacher(ResultSet row) throws SQLException {
        Teacher teacher =
                new Teacher(
                        row.getString("last_name"),
                        row.getString("first_name"),
                        row.getString("patronymic"),
                        row.getDate("birth_date").toLocalDate(),
                        row.getString("academic_degree"),
                        row.getString("administrative_position"),
                        row.getInt("experience_years"),
                        row.getString("phone"),
                        row.getString("email"));
        return new Teacher(row.getInt("id"), teacher);
    }

    private Object[] teacherValues(Teacher teacher) {
        return new Object[] {
            teacher.getLastName(),
            teacher.getFirstName(),
            teacher.getPatronymic(),
            teacher.getBirthDate(),
            teacher.getAcademicDegree(),
            teacher.getAdministrativePosition(),
            teacher.getExperienceYears(),
            teacher.getPhone(),
            teacher.getEmail()
        };
    }
}
