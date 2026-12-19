package university;

import java.util.ArrayList;
import java.util.List;

/** Учебный курс. */
public class Course {
    private final int id;          // уникальный номер
    private String name;
    private float hours;           // часов в неделю
    private final List<Lecturer> lecturers = new ArrayList<>();

    public Course(int id, String name, float hours) {
        this.id = id;
        this.name = name;
        this.hours = hours;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public float getHours() { return hours; }
    public void setHours(float hours) { this.hours = hours; }
    public List<Lecturer> getLecturers() { return lecturers; }

    void addLecturer(Lecturer l) {
        if (!lecturers.contains(l)) lecturers.add(l);
    }

    @Override
    public String toString() { return "Course[id=" + id + ", name=" + name + ", hours/week=" + hours + "]"; }
}
