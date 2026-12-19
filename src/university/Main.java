package university;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Scanner;

/** Консольное приложение «Университетская информационная система». */
public class Main {
    private static final University uni = new University("Университет");
    private static Scanner in;

    public static void main(String[] args) {
        in = new Scanner(System.in, "UTF-8");
        java.util.List<String> a = java.util.Arrays.asList(args);
        if (a.contains("--demo")) {
            loadDemoData();
            System.out.println(uni.report());
            if (a.contains("--export")) exportAndRender();
            return;
        }
        System.out.println("Университетская информационная система (введите 0 для выхода)");
        boolean run = true;
        while (run) {
            printMenu();
            String cmd = in.nextLine().trim();
            try {
                switch (cmd) {
                    case "1" -> hireEmployee();
                    case "2" -> createFaculty();
                    case "3" -> createInstitute();
                    case "4" -> attachResearcher();
                    case "5" -> createProject();
                    case "6" -> changeProjectState();
                    case "7" -> assignToProject();
                    case "8" -> createCourseAndAssign();
                    case "9" -> System.out.println(uni.report());
                    case "10" -> { loadDemoData(); System.out.println("Демо-данные загружены."); }
                    case "11" -> exportPuml();
                    case "12" -> renderPuml();
                    case "0" -> run = false;
                    default -> System.out.println("Неизвестная команда");
                }
            } catch (RuntimeException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
            if (!in.hasNextLine()) break;
        }
        System.out.println("До свидания!");
    }

    private static void printMenu() {
        System.out.println("""
                \n--- МЕНЮ ---
                1  Принять сотрудника          6  Изменить состояние проекта
                2  Создать факультет           7  Вовлечь сотрудника в проект
                3  Создать кафедру             8  Создать курс и назначить преподавателя
                4  Прикрепить научного         9  Отчёт по университету
                   сотрудника к кафедре        10 Загрузить демо-данные
                5  Создать проект              11 Экспорт структуры в PlantUML (.puml)
                                               12 Построить PNG из .puml
                0  Выход""");
        System.out.print("> ");
    }

    private static String ask(String prompt) { System.out.print(prompt + ": "); return in.nextLine().trim(); }

    private static void hireEmployee() {
        String type = ask("Тип (1 - административный, 2 - научный, 3 - преподаватель)");
        int ssNo = Integer.parseInt(ask("Социальный код (число)"));
        if (uni.findEmployee(ssNo) != null) throw new IllegalArgumentException("Сотрудник с таким кодом уже есть");
        String name = ask("Имя"), email = ask("E-mail");
        Employee e = switch (type) {
            case "1" -> new AdministrativeEmployee(ssNo, name, email);
            case "2" -> new ResearchAssociate(ssNo, name, email, ask("Область исследований"));
            case "3" -> new Lecturer(ssNo, name, email, ask("Область исследований"));
            default -> throw new IllegalArgumentException("Неверный тип");
        };
        uni.hire(e);
        System.out.println("Принят: " + e + ". Всего сотрудников: " + Employee.getCounter());
    }

    private static void createFaculty() {
        String name = ask("Название факультета");
        Employee dean = uni.findEmployee(Integer.parseInt(ask("Социальный код декана")));
        if (dean == null) throw new IllegalArgumentException("Декан не найден");
        System.out.println("Создан " + uni.addFaculty(name, dean));
    }

    private static void createInstitute() {
        Faculty f = uni.findFaculty(ask("Факультет"));
        if (f == null) throw new IllegalArgumentException("Факультет не найден");
        System.out.println("Создана " + f.addInstitute(ask("Название кафедры"), ask("Адрес")));
    }

    private static ResearchAssociate researcher() {
        Employee e = uni.findEmployee(Integer.parseInt(ask("Социальный код научного сотрудника")));
        if (!(e instanceof ResearchAssociate r)) throw new IllegalArgumentException("Научный сотрудник не найден");
        return r;
    }

    private static void attachResearcher() {
        ResearchAssociate r = researcher();
        Institute i = uni.findInstitute(ask("Название кафедры"));
        if (i == null) throw new IllegalArgumentException("Кафедра не найдена");
        r.attachToInstitute(i);
        System.out.println(r.getName() + " прикреплён к кафедре " + i.getName());
    }

    private static void createProject() {
        String name = ask("Название проекта");
        LocalDate s = LocalDate.parse(ask("Дата начала (ГГГГ-ММ-ДД)"));
        LocalDate e = LocalDate.parse(ask("Дата окончания (ГГГГ-ММ-ДД)"));
        System.out.println("Создан " + uni.addProject(new Project(name, s, e)));
    }

    private static void changeProjectState() {
        Project p = uni.findProject(ask("Название проекта"));
        if (p == null) throw new IllegalArgumentException("Проект не найден");
        switch (ask("Действие (activate / complete / cancel)")) {
            case "activate" -> p.activate();
            case "complete" -> p.complete();
            case "cancel" -> p.cancel();
            default -> throw new IllegalArgumentException("Неизвестное действие");
        }
        System.out.println(p);
    }

    private static void assignToProject() {
        ResearchAssociate r = researcher();
        Project p = uni.findProject(ask("Название проекта"));
        if (p == null) throw new IllegalArgumentException("Проект не найден");
        System.out.println("Создано участие: " + r.participateIn(p, Integer.parseInt(ask("Часов"))));
    }

    private static void createCourseAndAssign() {
        Employee e = uni.findEmployee(Integer.parseInt(ask("Социальный код преподавателя")));
        if (!(e instanceof Lecturer l)) throw new IllegalArgumentException("Преподаватель не найден");
        int id = Integer.parseInt(ask("Номер курса"));
        Course c = uni.findCourse(id);
        if (c == null) c = uni.addCourse(new Course(id, ask("Название курса"), Float.parseFloat(ask("Часов в неделю"))));
        l.teach(c);
        System.out.println(l.getName() + " ведёт " + c);
    }

    private static final Path EXPORT_FILE = Path.of("diagrams", "generated", "university-structure.puml");

    private static void exportPuml() {
        try {
            System.out.println("Диаграмма сохранена: " + new PumlExporter().save(uni, EXPORT_FILE));
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    private static void renderPuml() {
        String in = ask("Путь к .puml (Enter — " + EXPORT_FILE + ")");
        Path puml = in.isEmpty() ? EXPORT_FILE : Path.of(in);
        try {
            System.out.println("PNG построен: " + new DiagramRenderer().render(puml));
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    private static void exportAndRender() {
        exportPuml();
        renderPuml0();
    }

    private static void renderPuml0() {
        try {
            System.out.println("PNG построен: " + new DiagramRenderer().render(EXPORT_FILE));
        } catch (IOException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private static void loadDemoData() {
        Employee ivanov = uni.hire(new ResearchAssociate(1001, "Иванов И.И.", "ivanov@uni.ru", "Информатика"));
        Employee petrova = uni.hire(new AdministrativeEmployee(1002, "Петрова А.А.", "petrova@uni.ru"));
        Lecturer sidorov = (Lecturer) uni.hire(new Lecturer(1003, "Сидоров П.П.", "sidorov@uni.ru", "Базы данных"));
        ResearchAssociate smirnova = (ResearchAssociate) uni.hire(new ResearchAssociate(1004, "Смирнова Е.В.", "smirnova@uni.ru", "Искусственный интеллект"));

        Faculty fcs = uni.addFaculty("Факультет компьютерных наук", ivanov);
        Institute sp = fcs.addInstitute("Кафедра программирования", "ул. Университетская, 1");
        Institute is = fcs.addInstitute("Кафедра информационных систем", "ул. Университетская, 2");

        ((ResearchAssociate) ivanov).attachToInstitute(sp);
        sidorov.attachToInstitute(is);
        sidorov.attachToInstitute(sp);
        smirnova.attachToInstitute(is);

        Course c1 = uni.addCourse(new Course(101, "Проектирование информационных систем", 4));
        Course c2 = uni.addCourse(new Course(102, "Базы данных", 2));
        sidorov.teach(c1);
        sidorov.teach(c2);

        Project pr = uni.addProject(new Project("Цифровой университет", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31)));
        pr.activate();
        ((ResearchAssociate) ivanov).participateIn(pr, 120);
        sidorov.participateIn(pr, 80);
        smirnova.participateIn(pr, 60);
    }
}
