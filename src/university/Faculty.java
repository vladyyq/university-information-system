package university;

import java.util.ArrayList;
import java.util.List;

/** Факультет: композиция кафедр (1..*), руководитель — декан (Employee). */
public class Faculty {
    private String name;
    private Employee dean;
    private final List<Institute> institutes = new ArrayList<>();

    public Faculty(String name, Employee dean) {
        if (dean == null) throw new IllegalArgumentException("У факультета должен быть декан");
        this.name = name;
        this.dean = dean;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Employee getDean() { return dean; }
    public void setDean(Employee dean) { this.dean = dean; }
    public List<Institute> getInstitutes() { return institutes; }

    /** Создаёт кафедру внутри факультета (композиция: кафедра не существует без факультета). */
    public Institute addInstitute(String name, String address) {
        Institute i = new Institute(name, address);
        institutes.add(i);
        return i;
    }

    public Institute findInstitute(String name) {
        for (Institute i : institutes) if (i.getName().equalsIgnoreCase(name)) return i;
        return null;
    }

    @Override
    public String toString() { return "Faculty[name=" + name + ", dean=" + dean.getName() + "]"; }
}
