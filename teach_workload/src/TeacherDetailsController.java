import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;

public class TeacherDetailsController implements TeacherObserver {
    private final ObservableTeacherRepository repository;
    private final TeacherDetailsView view = new TeacherDetailsView();
    private Teacher teacher;

    public TeacherDetailsController(ObservableTeacherRepository repository) {
        this.repository = repository;
    }

    public void show(HttpExchange exchange, int id) throws IOException {
        repository.addObserver(this);
        try {
            repository.getById(id);
        } finally {
            repository.removeObserver(this);
        }
        if (teacher == null) {
            Web.send(exchange, 404, Web.page("Ошибка", "<p>Преподаватель не найден</p>"));
        } else {
            Web.send(exchange, 200, view.render(teacher));
        }
    }

    @Override
    public void onTeacherLoaded(Teacher teacher) {
        this.teacher = teacher;
    }
}
