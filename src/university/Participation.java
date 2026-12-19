package university;

/** Класс ассоциации «участие научного сотрудника в проекте» (hours). */
public class Participation {
    private final ResearchAssociate researcher;
    private final Project project;
    private int hours;

    Participation(ResearchAssociate researcher, Project project, int hours) {
        if (hours <= 0) throw new IllegalArgumentException("Число часов должно быть положительным");
        this.researcher = researcher;
        this.project = project;
        this.hours = hours;
    }

    public ResearchAssociate getResearcher() { return researcher; }
    public Project getProject() { return project; }
    public int getHours() { return hours; }
    public void setHours(int hours) { this.hours = hours; }

    @Override
    public String toString() {
        return researcher.getName() + " -> " + project.getName() + " (" + hours + " ч.)";
    }
}
