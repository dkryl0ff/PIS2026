import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;

public class TeacherInput {
    public static Map<String, String> fromTeacher(Teacher teacher) {
        Map<String, String> values = new HashMap<>();
        for (var entry : teacher.toJson().entrySet()) {
            values.put(entry.getKey(), entry.getValue().getAsString());
        }
        return values;
    }

    public static Teacher toTeacher(Map<String, String> values) {
        LocalDate birthDate;
        int experience;
        try {
            birthDate = LocalDate.parse(values.getOrDefault("birth_date", ""));
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("Укажите дату рождения");
        }
        try {
            experience = Integer.parseInt(values.getOrDefault("experience_years", ""));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Стаж должен быть целым числом");
        }
        return new Teacher(
                values.get("last_name"),
                values.get("first_name"),
                values.get("patronymic"),
                birthDate,
                values.getOrDefault("academic_degree", ""),
                values.getOrDefault("administrative_position", ""),
                experience,
                values.get("phone"),
                values.get("email"));
    }
}
