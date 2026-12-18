import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Map;

public class AddTeacherController {
    private final TeacherRepository repository;
    private final AddTeacherView view = new AddTeacherView();

    public AddTeacherController(TeacherRepository repository) {
        this.repository = repository;
    }

    public void show(HttpExchange exchange) throws IOException {
        Web.send(exchange, 200, view.render(Map.of(), null));
    }

    public void save(HttpExchange exchange) throws IOException {
        Map<String, String> values = Web.form(exchange);
        Teacher teacher;
        try {
            teacher = TeacherInput.toTeacher(values);
        } catch (IllegalArgumentException exception) {
            Web.send(exchange, 400, view.render(values, exception.getMessage()));
            return;
        }
        try {
            repository.add(teacher);
        } catch (RuntimeException exception) {
            Web.send(exchange, 500, view.render(values, "Не удалось сохранить запись"));
            return;
        }
        Web.send(exchange, 200, Web.saved());
    }
}
