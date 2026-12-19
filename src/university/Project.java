package university;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Научный проект. */
public class Project {
    private String name;
    private final LocalDate start;
    private final LocalDate end;
    private ProjectState state = ProjectState.PLANNED;
    private final List<Participation> participations = new ArrayList<>();

    public Project(String name, LocalDate start, LocalDate end) {
        if (end.isBefore(start)) throw new IllegalArgumentException("Дата окончания раньше даты начала");
        this.name = name;
        this.start = start;
        this.end = end;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public LocalDate getStart() { return start; }
    public LocalDate getEnd() { return end; }
    public ProjectState getState() { return state; }
    public List<Participation> getParticipations() { return participations; }

    /** Участвовать можно, пока проект не завершён и не отменён. */
    public boolean isOpen() { return state == ProjectState.PLANNED || state == ProjectState.ACTIVE; }

    public void activate() {
        if (state != ProjectState.PLANNED) throw new IllegalStateException("Запустить можно только запланированный проект");
        state = ProjectState.ACTIVE;
    }

    public void complete() {
        if (state != ProjectState.ACTIVE) throw new IllegalStateException("Завершить можно только активный проект");
        state = ProjectState.COMPLETED;
    }

    public void cancel() {
        if (!isOpen()) throw new IllegalStateException("Проект уже закрыт");
        state = ProjectState.CANCELLED;
    }

    void addParticipation(Participation p) { participations.add(p); }

    public int totalHours() {
        int sum = 0;
        for (Participation p : participations) sum += p.getHours();
        return sum;
    }

    @Override
    public String toString() {
        return "Project[name=" + name + ", " + start + " .. " + end + ", state=" + state + "]";
    }
}
