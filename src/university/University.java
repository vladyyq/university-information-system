package university;

import java.util.ArrayList;
import java.util.List;

/** Университет — корневой объект системы. */
public class University {
    private final String name;
    private final List<Faculty> faculties = new ArrayList<>();
    private final List<Employee> employees = new ArrayList<>();
    private final List<Project> projects = new ArrayList<>();
    private final List<Course> courses = new ArrayList<>();

    public University(String name) { this.name = name; }

    public String getName() { return name; }
    public List<Faculty> getFaculties() { return faculties; }
    public List<Employee> getEmployees() { return employees; }
    public List<Project> getProjects() { return projects; }
    public List<Course> getCourses() { return courses; }

    public Employee hire(Employee e) { employees.add(e); return e; }
    public Faculty addFaculty(String name, Employee dean) {
        Faculty f = new Faculty(name, dean);
        faculties.add(f);
        return f;
    }
    public Project addProject(Project p) { projects.add(p); return p; }
    public Course addCourse(Course c) { courses.add(c); return c; }

    public Faculty findFaculty(String name) {
        for (Faculty f : faculties) if (f.getName().equalsIgnoreCase(name)) return f;
        return null;
    }
    public Institute findInstitute(String name) {
        for (Faculty f : faculties) { Institute i = f.findInstitute(name); if (i != null) return i; }
        return null;
    }
    public Employee findEmployee(int ssNo) {
        for (Employee e : employees) if (e.getSsNo() == ssNo) return e;
        return null;
    }
    public Project findProject(String name) {
        for (Project p : projects) if (p.getName().equalsIgnoreCase(name)) return p;
        return null;
    }
    public Course findCourse(int id) {
        for (Course c : courses) if (c.getId() == id) return c;
        return null;
    }

    public int employeeCount() { return Employee.getCounter(); }

    /** Печать структуры университета. */
    public String report() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ").append(name).append(" ===\n");
        sb.append("Всего сотрудников: ").append(employeeCount()).append('\n');
        for (Faculty f : faculties) {
            sb.append("Факультет: ").append(f.getName()).append(" (декан: ").append(f.getDean().getName()).append(")\n");
            for (Institute i : f.getInstitutes()) {
                sb.append("  Кафедра: ").append(i.getName()).append(", адрес: ").append(i.getAddress()).append('\n');
                for (ResearchAssociate r : i.getResearchers()) {
                    sb.append("    ").append(r instanceof Lecturer ? "Преподаватель" : "Научный сотрудник")
                      .append(": ").append(r.getName()).append(" [").append(r.getFieldOfStudy()).append("]\n");
                    if (r instanceof Lecturer l)
                        for (Course c : l.getCourses()) sb.append("      курс: ").append(c).append('\n');
                    for (Participation p : r.getParticipations())
                        sb.append("      проект: ").append(p.getProject().getName()).append(", ").append(p.getHours()).append(" ч.\n");
                }
            }
        }
        sb.append("Проекты:\n");
        for (Project p : projects) sb.append("  ").append(p).append(", всего часов: ").append(p.totalHours()).append('\n');
        return sb.toString();
    }
}
