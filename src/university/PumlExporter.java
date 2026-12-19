package university;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Строит PlantUML-диаграмму объектов по текущему состоянию University. */
public class PumlExporter {

    /** Возвращает текст диаграммы объектов (сначала объекты, затем связи). */
    public String toPuml(University uni) {
        StringBuilder obj = new StringBuilder();   // объявления объектов
        StringBuilder rel = new StringBuilder();   // связи между ними

        obj.append("object \"").append(esc(uni.getName())).append(" : University\" as u\n");

        for (Employee e : uni.getEmployees()) {
            obj.append("object \"").append(esc(e.getName())).append(" : ").append(e.getClass().getSimpleName())
               .append("\" as e").append(e.getSsNo()).append(" {\n");
            obj.append("  ssNo = ").append(e.getSsNo()).append("\n  email = ").append(esc(e.getEmail())).append("\n");
            if (e instanceof ResearchAssociate r) obj.append("  fieldOfStudy = ").append(esc(r.getFieldOfStudy())).append("\n");
            obj.append("}\n");
            boolean attached = e instanceof ResearchAssociate r && !r.getInstitutes().isEmpty();
            if (!attached) rel.append("u o-- e").append(e.getSsNo()).append("\n");
        }

        List<Faculty> faculties = uni.getFaculties();
        for (int fi = 0; fi < faculties.size(); fi++) {
            Faculty f = faculties.get(fi);
            obj.append("object \"").append(esc(f.getName())).append(" : Faculty\" as f").append(fi).append("\n");
            rel.append("u *-- f").append(fi).append("\n");
            rel.append("f").append(fi).append(" --> e").append(f.getDean().getSsNo()).append(" : dean\n");
            List<Institute> inst = f.getInstitutes();
            for (int ii = 0; ii < inst.size(); ii++) {
                Institute i = inst.get(ii);
                String id = "i" + fi + "_" + ii;
                obj.append("object \"").append(esc(i.getName())).append(" : Institute\" as ").append(id).append(" {\n");
                obj.append("  address = ").append(esc(i.getAddress())).append("\n}\n");
                rel.append("f").append(fi).append(" *-- ").append(id).append("\n");
                for (ResearchAssociate r : i.getResearchers())
                    rel.append(id).append(" o-- e").append(r.getSsNo()).append("\n");
            }
        }

        for (Course c : uni.getCourses()) {
            obj.append("object \"").append(esc(c.getName())).append(" : Course\" as c").append(c.getId()).append(" {\n");
            obj.append("  id = ").append(c.getId()).append("\n  hours = ").append(c.getHours()).append("\n}\n");
            for (Lecturer l : c.getLecturers())
                rel.append("e").append(l.getSsNo()).append(" --> c").append(c.getId()).append(" : teaches\n");
        }

        List<Project> projects = uni.getProjects();
        for (int pi = 0; pi < projects.size(); pi++) {
            Project p = projects.get(pi);
            obj.append("object \"").append(esc(p.getName())).append(" : Project\" as p").append(pi).append(" {\n");
            obj.append("  start = ").append(p.getStart()).append("\n  end = ").append(p.getEnd())
               .append("\n  state = ").append(p.getState()).append("\n}\n");
            for (Participation pa : p.getParticipations())
                rel.append("e").append(pa.getResearcher().getSsNo()).append(" --> p").append(pi)
                   .append(" : ").append(pa.getHours()).append(" ч.\n");
        }

        return "@startuml\ntitle Структура: " + esc(uni.getName()) + "\nskinparam shadowing false\n"
                + obj + rel + "@enduml\n";
    }

    /** Сохраняет диаграмму в файл (UTF-8) и возвращает путь. */
    public Path save(University uni, Path file) throws IOException {
        if (file.getParent() != null) Files.createDirectories(file.getParent());
        Files.writeString(file, toPuml(uni), StandardCharsets.UTF_8);
        return file;
    }

    private static String esc(String s) { return s == null ? "" : s.replace("\"", "'").replace("\n", " "); }
}
