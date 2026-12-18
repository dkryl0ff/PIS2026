import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;
import java.util.Map;

public class MainController implements HttpHandler {
    private static final int PAGE_SIZE = 5;
    private final ObservableTeacherRepository repository;
    private final TeacherListView view = new TeacherListView();

    public MainController(ObservableTeacherRepository repository) {
        this.repository = repository;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            Map<String, String> query = Web.parameters(exchange.getRequestURI().getRawQuery());
            if ("/add".equals(exchange.getRequestURI().getPath())) {
                AddTeacherController controller = new AddTeacherController(repository);
                if ("GET".equals(exchange.getRequestMethod())) {
                    controller.show(exchange);
                } else if ("POST".equals(exchange.getRequestMethod())) {
                    controller.save(exchange);
                } else {
                    Web.send(exchange, 405, Web.page("Ошибка", "<p>Метод не поддерживается</p>"));
                }
                return;
            }
            if ("/edit".equals(exchange.getRequestURI().getPath())) {
                EditTeacherController controller = new EditTeacherController(repository);
                int id = Integer.parseInt(query.getOrDefault("id", "0"));
                if ("GET".equals(exchange.getRequestMethod())) {
                    controller.show(exchange, id);
                } else if ("POST".equals(exchange.getRequestMethod())) {
                    controller.save(exchange, id);
                } else {
                    Web.send(exchange, 405, Web.page("Ошибка", "<p>Метод не поддерживается</p>"));
                }
                return;
            }
            if (!"GET".equals(exchange.getRequestMethod())) {
                if ("POST".equals(exchange.getRequestMethod())
                        && "/delete".equals(exchange.getRequestURI().getPath())) {
                    delete(exchange);
                    return;
                }
                Web.send(exchange, 405, Web.page("Ошибка", "<p>Метод не поддерживается</p>"));
                return;
            }
            switch (exchange.getRequestURI().getPath()) {
                case "/" -> showList(exchange, query);
                case "/teacher" ->
                        new TeacherDetailsController(repository)
                                .show(exchange, Integer.parseInt(query.getOrDefault("id", "0")));
                default ->
                        Web.send(exchange, 404, Web.page("Ошибка", "<p>Страница не найдена</p>"));
            }
        } catch (IllegalArgumentException exception) {
            Web.send(
                    exchange,
                    400,
                    Web.page("Ошибка", "<p>" + Web.escape(exception.getMessage()) + "</p>"));
        } catch (RuntimeException exception) {
            Web.send(exchange, 500, Web.page("Ошибка", "<p>Ошибка работы с репозиторием</p>"));
        } finally {
            exchange.close();
        }
    }

    private void showList(HttpExchange exchange, Map<String, String> query) throws IOException {
        Integer minYears = minYears(query);
        String sort = sortOrder(query);
        TeacherRepositoryDecorator decorator = new TeacherRepositoryDecorator(repository);
        if (minYears != null) {
            decorator.setFilter(teacher -> teacher.getExperienceYears() >= minYears);
        }
        if (!sort.isEmpty()) {
            Comparator<Teacher> comparator =
                    Comparator.comparing(
                            Teacher::getLastName,
                            Collator.getInstance(Locale.forLanguageTag("ru")));
            decorator.setComparator("desc".equals(sort) ? comparator.reversed() : comparator);
        }
        int pages = Math.max(1, (int) Math.ceil(decorator.get_count() / (double) PAGE_SIZE));
        int page = Math.max(1, Math.min(pages, Integer.parseInt(query.getOrDefault("page", "1"))));
        Web.send(
                exchange,
                200,
                view.render(
                        decorator.get_k_n_short_list(page, PAGE_SIZE),
                        page,
                        pages,
                        minYears,
                        sort));
    }

    private void delete(HttpExchange exchange) throws IOException {
        Map<String, String> values = Web.form(exchange);
        int id = Integer.parseInt(values.getOrDefault("id", "0"));
        int page = Math.max(1, Integer.parseInt(values.getOrDefault("page", "1")));
        Integer minYears = minYears(values);
        String sort = sortOrder(values);
        if (!repository.deleteById(id)) {
            Web.send(exchange, 404, Web.page("Ошибка", "<p>Преподаватель не найден</p>"));
            return;
        }
        Web.redirect(
                exchange,
                "/?page="
                        + page
                        + (minYears == null ? "" : "&minYears=" + minYears)
                        + (sort.isEmpty() ? "" : "&sort=" + sort));
    }

    private Integer minYears(Map<String, String> values) {
        String text = values.getOrDefault("minYears", "");
        if (text.isBlank()) {
            return null;
        }
        int years = Integer.parseInt(text);
        if (years < 0) {
            throw new IllegalArgumentException("Стаж должен быть неотрицательным");
        }
        return years;
    }

    private String sortOrder(Map<String, String> values) {
        String sort = values.getOrDefault("sort", "");
        if (!sort.isEmpty() && !"asc".equals(sort) && !"desc".equals(sort)) {
            throw new IllegalArgumentException("Некорректная сортировка");
        }
        return sort;
    }
}
