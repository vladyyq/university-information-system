package university;

/** Абстрактный сотрудник университета. */
public abstract class Employee {
    private static int counter = 0;          // общее число сотрудников (number of employers)

    private final int ssNo;                  // социальный код
    private String name;
    private String email;

    protected Employee(int ssNo, String name, String email) {
        this.ssNo = ssNo;
        this.name = name;
        this.email = email;
        counter++;
    }

    public static int getCounter() { return counter; }
    public int getSsNo() { return ssNo; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[ssNo=" + ssNo + ", name=" + name + ", email=" + email + "]";
    }
}
