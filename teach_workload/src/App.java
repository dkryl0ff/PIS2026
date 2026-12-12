import com.google.gson.JsonObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Scanner;
import java.util.concurrent.ThreadLocalRandom;

public class App {

    public static void main(String[] args) throws IOException {
        if (args.length > 0 && "db".equals(args[0])) {
            runDatabaseDemo(args.length > 1 && "--pause".equals(args[1]));
            return;
        }

        Teacher teacher =
                new Teacher(
                        "Морозова",
                        "Елена",
                        "Викторовна",
                        LocalDate.of(1987, 11, 21),
                        "Кандидат технических наук",
                        "Доцент",
                        14,
                        "+79161234567",
                        "morozova@example.com");

        if (args.length > 0 && "files".equals(args[0])) {
            runFilesDemo(teacher);
            return;
        }

        System.out.println("Основной преподаватель:");
        System.out.println(teacher.toFullString());

        // Те же данные получаем из строки
        String line =
                "Морозова;Елена;Викторовна;1987-11-21;"
                        + "Кандидат технических наук;Доцент;14;"
                        + "+79161234567;morozova@example.com";

        Teacher teacherFromLine = new Teacher(line);

        System.out.println();
        System.out.println("Запись из строки совпадает: " + teacher.equals(teacherFromLine));

        JsonObject json = new JsonObject();
        json.addProperty("last_name", "Орлов");
        json.addProperty("first_name", "Сергей");
        json.addProperty("patronymic", "Олегович");
        json.addProperty("birth_date", "1992-04-17");
        json.addProperty("academic_degree", "");
        json.addProperty("administrative_position", "");
        json.addProperty("experience_years", 8);
        json.addProperty("phone", "+79161234567");
        json.addProperty("email", "orlov@example.com");

        Teacher anotherTeacher = new Teacher(json);

        System.out.println();
        System.out.println("Преподаватель из JSON:");
        System.out.println(anotherTeacher.toFullString());

        System.out.println(
                "Совпадает с основным преподавателем: " + teacher.equals(anotherTeacher));

        System.out.println();
        System.out.println("Текущие контакты: " + teacher.getPhone() + ", " + teacher.getEmail());

        teacher.setEmail("e.morozova@example.com");
        teacher.setAdministrativePosition("Заведующий кафедрой");

        System.out.println("После изменений:");
        System.out.println(teacher.toFullString());

        System.out.println();
        System.out.println("Проверка телефона: " + Teacher.isValidPhone(teacher.getPhone()));

        Mapper mapper = new Mapper();
        ShortTeacher shortTeacher = mapper.toShortTeacher(teacher);

        System.out.println();
        System.out.println("Краткая версия:");
        System.out.println(shortTeacher.toShortString());

        System.out.println(
                "Контакт для связи с " + shortTeacher.getName() + ": " + shortTeacher.getPhone());
    }

    private static void runFilesDemo(Teacher teacher) throws IOException {
        Path folder =
                Files.createTempDirectory(Path.of("."), "demo-teachers-")
                        .toAbsolutePath()
                        .normalize();
        Path jsonFile = folder.resolve("teachers.json");
        Path yamlFile = folder.resolve("teachers.yaml");

        runFileDemo(jsonFile, new TeacherJsonSerializer(jsonFile), teacher);
        runFileDemo(yamlFile, new TeacherYamlSerializer(yamlFile), teacher);
    }

    private static void runFileDemo(Path file, TeacherSerializer serializer, Teacher teacher)
            throws IOException {
        Teacher_rep_file repository = new Teacher_rep_file(serializer);
        int id = repository.add(teacher);
        repository.readAll();

        System.out.println("Файл: " + file);
        System.out.println("Добавлен преподаватель с ID " + id);
        System.out.println("Записей после чтения файла: " + repository.get_count());
        System.out.println(repository.getById(id).toFullString());
        System.out.println();
    }

    private static void runDatabaseDemo(boolean pause) {
        String password = System.getenv("PIS_DB_PASSWORD");
        if (password == null) {
            throw new IllegalStateException("Задай PIS_DB_PASSWORD перед запуском");
        }
        String url =
                System.getenv()
                        .getOrDefault(
                                "PIS_DB_URL", "jdbc:postgresql://127.0.0.1:5432/teach_workload");
        String user = System.getenv().getOrDefault("PIS_DB_USER", "postgres");
        TeacherRepository repository =
                new TeacherDbAdapter(new Teacher_rep_DB(url, user, password));

        String phone = "+7916" + ThreadLocalRandom.current().nextInt(1_000_000, 10_000_000);
        Teacher teacher =
                new Teacher(
                        "Смирнов",
                        "Иван",
                        "Иванович",
                        LocalDate.of(1980, 1, 1),
                        "",
                        "Доцент",
                        14,
                        phone,
                        "db-demo@example.com");

        System.out.println("Записей до проверки: " + repository.get_count());
        int id = repository.add(teacher);
        try {
            System.out.println("Добавлен преподаватель с ID " + id);
            System.out.println("Поиск по ID: " + repository.getById(id).toFullString());
            System.out.println("Записей после добавления: " + repository.get_count());

            System.out.println("Первая страница:");
            for (ShortTeacher item : repository.get_k_n_short_list(1, 5)) {
                System.out.println(item.getId() + " " + item.toShortString());
            }

            teacher.setLastName("Соколов");
            System.out.println("Замена: " + repository.replaceById(id, teacher));
            System.out.println("Фамилия после замены: " + repository.getById(id).getLastName());

            if (pause) {
                System.out.println("Проверь в pgAdmin запись с ID " + id + " и нажми Enter.");
                try (Scanner input = new Scanner(System.in)) {
                    if (input.hasNextLine()) {
                        input.nextLine();
                    }
                }
            }
        } finally {
            System.out.println("Удаление тестовой записи: " + repository.deleteById(id));
        }
        System.out.println("Поиск после удаления: " + repository.getById(id));
    }
}
