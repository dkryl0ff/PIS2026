import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.concurrent.Executors;

public class WebApp {
    public static void main(String[] args) throws IOException {
        String storage = args.length > 0 ? args[0] : "json";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 8080;
        TeacherRepository repository = createRepository(storage);
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/", new MainController(new ObservableTeacherRepository(repository)));
        server.setExecutor(Executors.newSingleThreadExecutor());
        server.start();
        System.out.println("http://127.0.0.1:" + server.getAddress().getPort());
    }

    private static TeacherRepository createRepository(String storage) throws IOException {
        if ("db".equals(storage)) {
            String url =
                    System.getenv()
                            .getOrDefault(
                                    "PIS_DB_URL",
                                    "jdbc:postgresql://127.0.0.1:5432/teach_workload");
            String user = System.getenv().getOrDefault("PIS_DB_USER", "postgres");
            String password = System.getenv("PIS_DB_PASSWORD");
            if (password == null) {
                throw new IllegalStateException("Задай PIS_DB_PASSWORD");
            }
            return new TeacherDbAdapter(new Teacher_rep_DB(url, user, password));
        }
        Files.createDirectories(Path.of("data"));
        Path file = Path.of("data", "teachers." + storage);
        TeacherSerializer serializer =
                switch (storage) {
                    case "json" -> new TeacherJsonSerializer(file);
                    case "yaml" -> new TeacherYamlSerializer(file);
                    default -> throw new IllegalArgumentException("Выбери json, yaml или db");
                };
        boolean newFile = Files.notExists(file);
        TeacherRepository repository = new Teacher_rep_file(serializer);
        if (newFile) {
            repository.add(
                    new Teacher(
                            "Морозова",
                            "Елена",
                            "Викторовна",
                            LocalDate.of(1987, 11, 21),
                            "Кандидат технических наук",
                            "Доцент",
                            14,
                            "+79161234567",
                            "morozova@example.com"));
            repository.add(
                    new Teacher(
                            "Соколов",
                            "Иван",
                            "Иванович",
                            LocalDate.of(1995, 3, 10),
                            "",
                            "Преподаватель",
                            5,
                            "+79161234568",
                            "sokolov@example.com"));
            repository.add(
                    new Teacher(
                            "Антонова",
                            "Анна",
                            "Сергеевна",
                            LocalDate.of(1980, 5, 15),
                            "Доктор наук",
                            "Профессор",
                            18,
                            "+79161234569",
                            "antonova@example.com"));
        }
        return repository;
    }
}
