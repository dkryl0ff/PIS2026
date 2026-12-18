public class TeacherDetailsView {
    public String render(Teacher teacher) {
        return Web.page(
                "Преподаватель",
                """
                <h1>Преподаватель</h1>
                <table>
                <tr><th>ID</th><td>%d</td></tr>
                <tr><th>Фамилия</th><td>%s</td></tr>
                <tr><th>Имя</th><td>%s</td></tr>
                <tr><th>Отчество</th><td>%s</td></tr>
                <tr><th>Дата рождения</th><td>%s</td></tr>
                <tr><th>Учёная степень</th><td>%s</td></tr>
                <tr><th>Должность</th><td>%s</td></tr>
                <tr><th>Стаж</th><td>%d</td></tr>
                <tr><th>Телефон</th><td>%s</td></tr>
                <tr><th>Email</th><td>%s</td></tr></table>
                <button type="button" onclick="window.close()">Закрыть</button>
                """
                        .formatted(
                                teacher.getId(),
                                Web.escape(teacher.getLastName()),
                                Web.escape(teacher.getFirstName()),
                                Web.escape(teacher.getPatronymic()),
                                teacher.getBirthDate(),
                                Web.escape(teacher.getAcademicDegree()),
                                Web.escape(teacher.getAdministrativePosition()),
                                teacher.getExperienceYears(),
                                Web.escape(teacher.getPhone()),
                                Web.escape(teacher.getEmail())));
    }
}
