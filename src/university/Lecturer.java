package university;

import java.util.ArrayList;
import java.util.List;

/** Преподаватель — научный сотрудник, ведущий учебные курсы. */
public class Lecturer extends ResearchAssociate {
    private final List<Course> courses = new ArrayList<>();

    public Lecturer(int ssNo, String name, String email, String fieldOfStudy) {
        super(ssNo, name, email, fieldOfStudy);
    }

    public List<Course> getCourses() { return courses; }

    public void teach(Course course) {
        if (!courses.contains(course)) {
            courses.add(course);
            course.addLecturer(this);
        }
    }

    public float weeklyHours() {
        float sum = 0;
        for (Course c : courses) sum += c.getHours();
        return sum;
    }
}
