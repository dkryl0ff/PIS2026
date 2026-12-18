import java.util.Map;

public class TeacherFormView {
    public String render(String title, String action, Map<String, String> values, String error) {
        StringBuilder html = new StringBuilder("<h1>" + Web.escape(title) + "</h1>");
        if (error != null) {
            html.append("<p class=\"error\">").append(Web.escape(error)).append("</p>");
        }
        html.append("<form method=\"post\" action=\"").append(Web.escape(action)).append("\">");
        html.append(field(values, "last_name", "Фамилия", "text", true));
        html.append(field(values, "first_name", "Имя", "text", true));
        html.append(field(values, "patronymic", "Отчество", "text", true));
        html.append(field(values, "birth_date", "Дата рождения", "date", true));
        html.append(field(values, "academic_degree", "Учёная степень", "text", false));
        html.append(field(values, "administrative_position", "Должность", "text", false));
        html.append(field(values, "experience_years", "Стаж (лет)", "number", true));
        html.append(field(values, "phone", "Телефон", "tel", true));
        html.append(field(values, "email", "Email", "email", true));
        html.append("<button type=\"submit\">Сохранить</button>")
                .append("<button type=\"button\" onclick=\"window.close()\">Отмена</button></form>")
                .append(Web.refreshParent());
        return Web.page(title, html.toString());
    }

    private String field(
            Map<String, String> values, String name, String label, String type, boolean required) {
        return "<label>"
                + label
                + "<input name=\""
                + name
                + "\" type=\""
                + type
                + "\" value=\""
                + Web.escape(values.getOrDefault(name, ""))
                + "\""
                + (required ? " required" : "")
                + "></label>";
    }
}
