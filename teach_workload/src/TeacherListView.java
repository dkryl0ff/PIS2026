import java.util.List;

public class TeacherListView {
    public String render(
            List<ShortTeacher> teachers, int page, int pages, Integer minYears, String sort) {
        String filter = minYears == null ? "" : minYears.toString();
        String pageFilter =
                (filter.isEmpty() ? "" : "&amp;minYears=" + filter)
                        + (sort.isEmpty() ? "" : "&amp;sort=" + sort);
        StringBuilder html =
                new StringBuilder(
                        """
                        <h1>Преподаватели</h1>
                        <a target="teacherWindow" rel="opener" href="/add">Добавить преподавателя</a>
                        <form method="get" action="/">
                        <label>Стаж от (лет)<input type="number" min="0" name="minYears" value="%s"></label>
                        <label>Сортировка по фамилии
                        <select name="sort">
                        <option value=""%s>Порядок записей</option>
                        <option value="asc"%s>А–Я</option>
                        <option value="desc"%s>Я–А</option>
                        </select></label>
                        <button type="submit">Применить</button><a href="/">Сбросить</a>
                        </form>
                        <table><thead><tr><th>ID</th><th>ФИО</th><th>Телефон</th><th>Действия</th></tr></thead><tbody>
                        """
                                .formatted(
                                        filter,
                                        selected(sort, ""),
                                        selected(sort, "asc"),
                                        selected(sort, "desc")));
        for (ShortTeacher teacher : teachers) {
            html.append("<tr><td>")
                    .append(teacher.getId())
                    .append("</td><td>")
                    .append("<a target=\"teacherWindow\" href=\"/teacher?id=")
                    .append(teacher.getId())
                    .append("\">")
                    .append(Web.escape(teacher.getName()))
                    .append("</a></td><td>")
                    .append(Web.escape(teacher.getPhone()))
                    .append("</td><td><a target=\"teacherWindow\" rel=\"opener\" href=\"/edit?id=")
                    .append(teacher.getId())
                    .append("\">Редактировать</a>")
                    .append(
                            "<form class=\"inline\" method=\"post\" action=\"/delete\""
                                    + " onsubmit=\"return confirm('Удалить преподавателя?')\">")
                    .append("<input type=\"hidden\" name=\"id\" value=\"")
                    .append(teacher.getId())
                    .append("\">")
                    .append("<input type=\"hidden\" name=\"page\" value=\"")
                    .append(page)
                    .append("\">")
                    .append("<input type=\"hidden\" name=\"minYears\" value=\"")
                    .append(filter)
                    .append("\">")
                    .append("<input type=\"hidden\" name=\"sort\" value=\"")
                    .append(Web.escape(sort))
                    .append("\">")
                    .append("<button type=\"submit\">Удалить</button></form></td></tr>");
        }
        html.append("</tbody></table><nav>");
        if (page > 1) {
            html.append("<a href=\"/?page=")
                    .append(page - 1)
                    .append(pageFilter)
                    .append("\">Назад</a>");
        }
        html.append("Страница ").append(page).append(" из ").append(pages).append(" ");
        if (page < pages) {
            html.append("<a href=\"/?page=")
                    .append(page + 1)
                    .append(pageFilter)
                    .append("\">Далее</a>");
        }
        html.append("</nav>");
        return Web.page("Преподаватели", html.toString());
    }

    private String selected(String sort, String option) {
        return sort.equals(option) ? " selected" : "";
    }
}
