package university;

import java.util.ArrayList;
import java.util.List;

/** Научный сотрудник: прикреплён минимум к одной кафедре, участвует в проектах. */
public class ResearchAssociate extends Employee {
    private String fieldOfStudy;
    private final List<Institute> institutes = new ArrayList<>();
    private final List<Participation> participations = new ArrayList<>();

    public ResearchAssociate(int ssNo, String name, String email, String fieldOfStudy) {
        super(ssNo, name, email);
        this.fieldOfStudy = fieldOfStudy;
    }

    public String getFieldOfStudy() { return fieldOfStudy; }
    public void setFieldOfStudy(String fieldOfStudy) { this.fieldOfStudy = fieldOfStudy; }
    public List<Institute> getInstitutes() { return institutes; }
    public List<Participation> getParticipations() { return participations; }

    /** Прикрепить сотрудника к кафедре (агрегация, связь в обе стороны). */
    public void attachToInstitute(Institute institute) {
        if (!institutes.contains(institute)) {
            institutes.add(institute);
            institute.addResearcher(this);
        }
    }

    /** Вовлечь сотрудника в проект на заданное число часов. */
    public Participation participateIn(Project project, int hours) {
        if (!project.isOpen()) {
            throw new IllegalStateException("Проект '" + project.getName() + "' закрыт для участия (" + project.getState() + ")");
        }
        Participation p = new Participation(this, project, hours);
        participations.add(p);
        project.addParticipation(p);
        return p;
    }

    public int totalProjectHours() {
        int sum = 0;
        for (Participation p : participations) sum += p.getHours();
        return sum;
    }
}
