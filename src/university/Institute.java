package university;

import java.util.ArrayList;
import java.util.List;

/** Кафедра. */
public class Institute {
    private String name;
    private String address;
    private final List<ResearchAssociate> researchers = new ArrayList<>();

    public Institute(String name, String address) {
        this.name = name;
        this.address = address;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public List<ResearchAssociate> getResearchers() { return researchers; }

    void addResearcher(ResearchAssociate r) {
        if (!researchers.contains(r)) researchers.add(r);
    }

    @Override
    public String toString() { return "Institute[name=" + name + ", address=" + address + "]"; }
}
