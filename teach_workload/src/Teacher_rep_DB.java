import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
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
        try (Connection connection = database.openConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? readTeacher(rows) : null;
            }
        }
    }

    public List<ShortTeacher> get_k_n_short_list(int k, int n) throws SQLException {
        if (k < 1 || n < 1) {
            throw new IllegalArgumentException("Номер страницы и её размер должны быть положительными");
        }

        String sql = "SELECT * FROM teacher ORDER BY id LIMIT ? OFFSET ?";
        List<ShortTeacher> teachers = new ArrayList<>();
        try (Connection connection = database.openConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, n);
            statement.setLong(2, (long) (k - 1) * n);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    teachers.add(mapper.toShortTeacher(readTeacher(rows)));
                }
            }
        }
        return teachers;
    }

    public int add(Teacher teacher) throws SQLException {
        String sql = """
                INSERT INTO teacher (
                    last_name, first_name, patronymic, birth_date, academic_degree,
                    administrative_position, experience_years, phone, email
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;
        try (Connection connection = database.openConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setTeacherFields(statement, teacher);
            try (ResultSet rows = statement.executeQuery()) {
                if (rows.next()) {
                    return rows.getInt("id");
                }
                throw new SQLException("База данных не вернула ID преподавателя");
            }
        }
    }

    public boolean replaceById(int id, Teacher teacher) throws SQLException {
        String sql = """
                UPDATE teacher
                SET last_name = ?, first_name = ?, patronymic = ?, birth_date = ?,
                    academic_degree = ?, administrative_position = ?, experience_years = ?,
                    phone = ?, email = ?
                WHERE id = ?
                """;
        try (Connection connection = database.openConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setTeacherFields(statement, teacher);
            statement.setInt(10, id);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteById(int id) throws SQLException {
        String sql = "DELETE FROM teacher WHERE id = ?";
        try (Connection connection = database.openConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    public int get_count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM teacher";
        try (Connection connection = database.openConnection(url, user, password);
             Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery(sql)) {
            rows.next();
            return rows.getInt(1);
        }
    }

    private Teacher readTeacher(ResultSet row) throws SQLException {
        Teacher teacher = new Teacher(
                row.getString("last_name"),
                row.getString("first_name"),
                row.getString("patronymic"),
                row.getObject("birth_date", LocalDate.class),
                row.getString("academic_degree"),
                row.getString("administrative_position"),
                row.getInt("experience_years"),
                row.getString("phone"),
                row.getString("email")
        );
        return new Teacher(row.getInt("id"), teacher);
    }

    private void setTeacherFields(PreparedStatement statement, Teacher teacher) throws SQLException {
        statement.setString(1, teacher.getLastName());
        statement.setString(2, teacher.getFirstName());
        statement.setString(3, teacher.getPatronymic());
        statement.setObject(4, teacher.getBirthDate());
        statement.setString(5, teacher.getAcademicDegree());
        statement.setString(6, teacher.getAdministrativePosition());
        statement.setInt(7, teacher.getExperienceYears());
        statement.setString(8, teacher.getPhone());
        statement.setString(9, teacher.getEmail());
    }
}
