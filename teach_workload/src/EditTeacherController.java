import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Map;

public class EditTeacherController {
    private final TeacherRepository repository;
    private final EditTeacherView view = new EditTeacherView();

    public EditTeacherController(TeacherRepository repository) {
        this.repository = repository;
    }

    public void show(HttpExchange exchange, int id) throws IOException {
        Teacher teacher = repository.getById(id);
        if (teacher == null) {
            Web.send(exchange, 404, Web.page("Ошибка", "<p>Преподаватель не найден</p>"));
            return;
        }
        Web.send(exchange, 200, view.render(id, TeacherInput.fromTeacher(teacher), null));
    }

    public void save(HttpExchange exchange, int id) throws IOException {
        Map<String, String> values = Web.form(exchange);
        Teacher teacher;
        try {
            teacher = TeacherInput.toTeacher(values);
        } catch (IllegalArgumentException exception) {
            Web.send(exchange, 400, view.render(id, values, exception.getMessage()));
            return;
        }
        boolean updated;
        try {
            updated = repository.replaceById(id, teacher);
        } catch (RuntimeException exception) {
            Web.send(exchange, 500, view.render(id, values, "Не удалось сохранить запись"));
            return;
        }
        if (!updated) {
            Web.send(exchange, 404, Web.page("Ошибка", "<p>Преподаватель не найден</p>"));
            return;
        }
        Web.send(exchange, 200, Web.saved());
    }
}
